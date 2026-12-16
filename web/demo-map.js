/* The Pages demo runs the campus extract and graph search in the browser. */
(() => {
  let graphPromise;
  async function loadGraph() {
    const read = async name => {
      const response = await fetch('./data/' + name + '.json');
      if (!response.ok) throw new Error('Map data unavailable');
      return response.json();
    };
    const [buildings, waypoints, roads] = await Promise.all(['buildings', 'waypoints', 'roads'].map(read));
    const nodes = new Map([...waypoints, ...buildings].map(location => [String(location.id), location]));
    const edges = new Map();
    function connect(from, to, weight) {
      if (!edges.has(from)) edges.set(from, []);
      edges.get(from).push([to, weight]);
    }
    for (const road of roads) {
      for (let i = 1; i < road.length; i++) {
        const [from, to] = [String(road[i - 1]), String(road[i])];
        if (!nodes.has(from) || !nodes.has(to)) continue;
        const weight = distance(nodes.get(from), nodes.get(to));
        connect(from, to, weight);
        connect(to, from, weight);
      }
    }
    return { nodes, edges, places: buildings.filter(place => place.name) };
  }

  function distance(a, b) {
    const radians = Math.PI / 180;
    const lat = (a.lat + b.lat) / 2 * radians;
    return 20925722 * radians * Math.hypot(a.lat - b.lat, (a.lon - b.lon) * Math.cos(lat));
  }

  function shortestPath(graph, start, end) {
    const from = String(start.id), to = String(end.id);
    const pending = new Set(graph.nodes.keys());
    const cost = new Map([[from, 0]]);
    const previous = new Map();
    while (pending.size) {
      let next, best = Infinity;
      for (const id of pending) {
        if (cost.get(id) < best) { next = id; best = cost.get(id); }
      }
      if (next === undefined) return [];
      if (next === to) {
        const path = [graph.nodes.get(to)];
        for (let id = to; previous.has(id);) {
          id = previous.get(id);
          path.push(graph.nodes.get(id));
        }
        return path.reverse();
      }
      pending.delete(next);
      for (const [id, weight] of graph.edges.get(next) || []) {
        if (!pending.has(id) || (graph.nodes.get(id).type === 'building' && id !== to)) continue;
        if (best + weight < (cost.get(id) ?? Infinity)) {
          cost.set(id, best + weight);
          previous.set(id, next);
        }
      }
    }
    return [];
  }

  const display = place => place.name + ' (' + (place.address || place.lat + ', ' + place.lon) + ')';
  const list = places => '[' + places.map(place => [place.lat, place.lon,
    (place.name || '').replaceAll(',', ' '), place.id].join('::')).join(',') + ']';

  async function request(endpoint, query) {
    graphPromise ||= loadGraph().catch(error => { graphPromise = undefined; throw error; });
    const graph = await graphPromise;
    const places = graph.places;
    const lookup = (id, name) => graph.nodes.get(id) || places.find(place => place.name === name || display(place) === name);
    const term = (query.get('query') || '').trim().toLowerCase();
    switch (endpoint) {
      case '/autocomplete':
        return term ? places.filter(place => display(place).toLowerCase().includes(term))
          .slice(0, 15).map(place => ({ value: display(place), id: place.id })) : [];
      case '/byname':
        return list(places.filter(place => place.name.toLowerCase() === term));
      case '/nearest': {
        const point = { lat: Number(query.get('lat')), lon: Number(query.get('lon')) };
        return places.reduce((best, place) => distance(point, place) < distance(point, best) ? place : best);
      }
      case '/nearby': {
        const start = lookup(query.get('id'), query.get('name'));
        const radius = Number(query.get('distance') || 200);
        if (!start) return '[]';
        const visited = new Set([String(start.id)]);
        const stack = [String(start.id)];
        while (stack.length) {
          for (const [id] of graph.edges.get(stack.pop()) || []) {
            if (!visited.has(id) && distance(start, graph.nodes.get(id)) < 2 * radius) {
              visited.add(id);
              stack.push(id);
            }
          }
        }
        return list([start, ...places.filter(place => place !== start && visited.has(String(place.id))
          && distance(start, place) < radius)]);
      }
      case '/pathfinder': {
        const start = lookup(query.get('start-id'), query.get('start'));
        const end = lookup(query.get('end-id'), query.get('end'));
        return start && end ? list(shortestPath(graph, start, end)) : '[]';
      }
    }
  }

  const endpoints = new Set(['/autocomplete', '/byname', '/nearest', '/nearby', '/pathfinder']);
  // Reuse the original UI's HTTP response shapes for the static deployment.
  $.ajaxTransport('+*', options => {
    const url = new URL(options.url, window.location.origin);
    if (url.origin !== window.location.origin || !endpoints.has(url.pathname)) return;
    let aborted = false;
    return {
      send(headers, done) {
        request(url.pathname, url.searchParams).then(result => {
          if (!aborted) {
            const json = typeof result !== 'string';
            done(200, 'OK', { text: json ? JSON.stringify(result) : result },
              'Content-Type: ' + (json ? 'application/json' : 'text/plain'));
          }
        }).catch(() => { if (!aborted) done(503, 'Map data unavailable'); });
      },
      abort() { aborted = true; }
    };
  });
})();
