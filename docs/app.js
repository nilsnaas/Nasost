(() => {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }

  const STORAGE_POSTS = 'nasost_posts_v1';
  const STORAGE_PLACES = 'nasost_places_v1';
  const STORAGE_TEAM = 'nasost_team_v1';
  const STORAGE_CHATS = 'nasost_chats_v1';

  const state = {
    baseLayer: 'topo',
    showNilsTerrain: true,
    showGunnarTerrain: true,
    showLidarTrails: true,
    showForestRoads: true,
    showBoundaries: true,
    showPlaceNamesOnFlyfoto: true,
    showContoursOnFlyfoto: true,
    showCustomPlaces: true,
    showScentCone: true,
    showDistanceRings: false,
    showOwnTrack: true,
    showLiveData: true,
    showPropLine: true,
    showTerrainBanner: true,
    chatNotifications: true,
    twilightMode: false,
    followGps: true,
    isMeasuring: false,
    measurePoints: [],
    gps: null,
    altitudeM: null,
    ownTrack: [],
    ownDistM: 0,
    wind: null,
    sun: null,
    posts: JSON.parse(localStorage.getItem(STORAGE_POSTS) || '[]'),
    team: JSON.parse(localStorage.getItem(STORAGE_TEAM) || '{"enabled":false,"code":"nasost-jakt","name":"","status":"På post"}'),
    teamMembers: [],
    teamChats: JSON.parse(localStorage.getItem(STORAGE_CHATS) || '[]'),
    unreadChatCount: 0,
    lastSeenChatMs: Date.now(),
    chatBaselineInit: false,
    terrainFeatures: [],
    places: [],
  };

  // Map setup centered on Drangedal NåsØst
  const map = L.map('map', { zoomControl: false }).setView([59.155, 9.055], 14);
  L.control.scale({ metric: true, imperial: false, position: 'topleft' }).addTo(map);
  map.on('dragstart zoomstart', () => {
    state.followGps = false;
    document.getElementById('gps-btn')?.classList.remove('primary');
  });

  const baseLayers = {
    topo: L.tileLayer('https://cache.kartverket.no/v1/wmts/1.0.0/topo/default/webmercator/{z}/{y}/{x}.png', {
      maxZoom: 19, attribution: '© Kartverket'
    }),
    graatone: L.tileLayer('https://cache.kartverket.no/v1/wmts/1.0.0/topograatone/default/webmercator/{z}/{y}/{x}.png', {
      maxZoom: 19, attribution: '© Kartverket'
    }),
    turkart: L.tileLayer('https://cache.kartverket.no/v1/wmts/1.0.0/toporaster/default/webmercator/{z}/{y}/{x}.png', {
      maxZoom: 19, attribution: '© Kartverket'
    }),
    dtm: L.tileLayer.wms('https://wms.geonorge.no/skwms1/wms.hoyde-dtm', {
      layers: 'DTM:multiskyggerelieff', format: 'image/png', maxZoom: 19, attribution: '© Kartverket'
    }),
    flyfoto: L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', {
      maxZoom: 19, attribution: '© Esri'
    }),
  };

  const overlays = {
    matrikkel: L.tileLayer.wms('https://wms.geonorge.no/skwms1/wms.matrikkel', {
      layers: 'eiendomsgrense,eiendoms_id', format: 'image/png', transparent: true, maxZoom: 20
    }),
    forestRoads: L.tileLayer.wms('https://wms.geonorge.no/skwms1/wms.traktorveg_skogsbilveger', {
      layers: 'skogsbilveg,traktorveg_sti', format: 'image/png', transparent: true, maxZoom: 19
    }),
    stedsnavn: L.tileLayer.wms('https://wms.geonorge.no/skwms1/wms.stedsnavnenkel', {
      layers: 'stedsnavnenkel', format: 'image/png', transparent: true, maxZoom: 19
    }),
    contours: L.tileLayer.wms('https://wms.geonorge.no/skwms1/wms.topo', {
      layers: 'kd_hoydekurver,kd_hoydepunkt', format: 'image/png', transparent: true, maxZoom: 19
    }),
  };

  let activeBase = baseLayers.topo.addTo(map);
  const nilsLayer = L.layerGroup().addTo(map);
  const gunnarLayer = L.layerGroup().addTo(map);
  const lidarLayer = L.layerGroup().addTo(map);
  const postsLayer = L.layerGroup().addTo(map);
  const teamLayer = L.layerGroup().addTo(map);
  const gpsLayer = L.layerGroup().addTo(map);
  const ownTrackLayer = L.layerGroup().addTo(map);
  const measureLayer = L.layerGroup().addTo(map);
  const placesLayer = L.layerGroup().addTo(map);

  function savePlaces() {
    localStorage.setItem(STORAGE_PLACES, JSON.stringify(state.places));
  }

  function renderPlaces() {
    placesLayer.clearLayers();
    if (!state.showCustomPlaces) return;
    state.places.forEach((pl) => {
      const icon = L.divIcon({
        className: 'custom-place-label',
        html: `<div style="color:#142018;font-size:11px;font-weight:700;text-shadow:-1px -1px 0 #fff,1px -1px 0 #fff,-1px 1px 0 #fff,1px 1px 0 #fff;white-space:nowrap;">${pl.name}</div>`,
        iconSize: [0, 0]
      });
      const m = L.marker([pl.lat, pl.lon], { icon, draggable: true }).addTo(placesLayer);
      m.on('dragend', () => {
        const ll = m.getLatLng();
        pl.lat = Number(ll.lat.toFixed(6));
        pl.lon = Number(ll.lng.toFixed(6));
        savePlaces();
      });
      m.bindPopup(`<strong>${pl.name}</strong><br><small>Dra etiketten på kartet for å flytte</small><br><button type="button" onclick="window.__openPlacesEditor('${pl.name.replace(/'/g, "\\'")}')" style="margin-top:4px;padding:4px 8px;border:0;border-radius:6px;background:#1B3B2B;color:#fff;font-size:11px;cursor:pointer;">Rediger / slett</button>`);
    });
  }

  (async function loadPlaces() {
    const lsRaw = localStorage.getItem(STORAGE_PLACES);
    if (lsRaw) {
      try { state.places = JSON.parse(lsRaw); } catch (_) {}
    }
    if (!state.places.length) {
      try {
        const res = await fetch('./data/nasost_stedsnavn.json');
        if (res.ok) state.places = await res.json();
      } catch (_) {}
    }
    renderPlaces();
  })();

  function syncMapLayers() {
    if (activeBase) map.removeLayer(activeBase);
    activeBase = baseLayers[state.baseLayer].addTo(map);

    const toggleOverlay = (layer, on) => {
      if (on && !map.hasLayer(layer)) layer.addTo(map);
      if (!on && map.hasLayer(layer)) map.removeLayer(layer);
    };
    toggleOverlay(overlays.matrikkel, state.showBoundaries);
    toggleOverlay(overlays.forestRoads, state.showForestRoads);
    toggleOverlay(overlays.stedsnavn, state.baseLayer === 'flyfoto' && state.showPlaceNamesOnFlyfoto);
    toggleOverlay(overlays.contours, state.baseLayer === 'flyfoto' && state.showContoursOnFlyfoto);

    toggleOverlay(nilsLayer, state.showNilsTerrain);
    toggleOverlay(gunnarLayer, state.showGunnarTerrain);
    toggleOverlay(lidarLayer, state.showLidarTrails);
    toggleOverlay(ownTrackLayer, state.showOwnTrack);
    toggleOverlay(teamLayer, state.showLiveData);
  }

  // Load offline GeoJSONs
  fetch('./data/nasost_jaktterreng.json')
    .then((r) => r.json())
    .then((geo) => {
      state.terrainFeatures = geo.features || [];
      state.terrainFeatures.forEach((f) => {
        const isGunnar = f.properties && f.properties.matrikkelnummertekst === '7/6';
        const target = isGunnar ? gunnarLayer : nilsLayer;
        L.geoJSON(f, {
          style: {
            color: isGunnar ? '#0f766e' : '#15803d',
            weight: 2.5,
            fillColor: isGunnar ? '#14b8a6' : '#22c55e',
            fillOpacity: 0.22,
          },
        }).addTo(target);
      });
    });

  fetch('./data/nasost_traktorveier_lidar.geojson')
    .then((r) => r.json())
    .then((geo) => {
      L.geoJSON(geo, {
        style: (f) => {
          const high = f.properties && f.properties.confidence === 'høy';
          return {
            color: high ? '#facc15' : '#f59e0b',
            weight: high ? 3 : 2,
            opacity: high ? 0.95 : 0.75,
          };
        },
        onEachFeature: (f, layer) => {
          const p = f.properties || {};
          layer.bindPopup(`<b>LiDAR-traktorvei (${p.confidence || ''})</b><br>${Math.round(p.length_m || 0)} m • ${p.signature || ''}`);
        },
      }).addTo(lidarLayer);
    });

  syncMapLayers();

  // Geometry helpers
  function pointInRing(lat, lon, ring) {
    let inside = false;
    for (let i = 0, j = ring.length - 1; i < ring.length; j = i++) {
      const xi = ring[i][0], yi = ring[i][1];
      const xj = ring[j][0], yj = ring[j][1];
      const intersect = ((yi > lat) !== (yj > lat)) && (lon < (xj - xi) * (lat - yi) / ((yj - yi) || 1e-12) + xi);
      if (intersect) inside = !inside;
    }
    return inside;
  }

  function evaluateTerrain(lat, lon) {
    if (!state.terrainFeatures.length) return null;
    let insideParcel = null;
    let minMeters = Infinity;
    const mPerLat = 111320;
    const mPerLon = 111320 * Math.cos(lat * Math.PI / 180);

    for (const f of state.terrainFeatures) {
      const geom = f.geometry;
      if (!geom) continue;
      const polys = geom.type === 'Polygon' ? [geom.coordinates] : geom.coordinates;
      for (const poly of polys) {
        const outer = poly[0];
        if (pointInRing(lat, lon, outer)) {
          insideParcel = f.properties?.matrikkelnummertekst || 'Terreng';
        }
        for (let i = 0; i < outer.length - 1; i++) {
          const ax = (outer[i][0] - lon) * mPerLon;
          const ay = (outer[i][1] - lat) * mPerLat;
          const bx = (outer[i + 1][0] - lon) * mPerLon;
          const by = (outer[i + 1][1] - lat) * mPerLat;
          const dx = bx - ax, dy = by - ay;
          const lenSq = dx * dx + dy * dy;
          const t = lenSq > 0 ? Math.max(0, Math.min(1, (-ax * dx - ay * dy) / lenSq)) : 0;
          const d = Math.hypot(ax + t * dx, ay + t * dy);
          if (d < minMeters) minMeters = d;
        }
      }
    }
    return { inside: !!insideParcel, parcel: insideParcel, meters: Math.round(minMeters) };
  }

  function offsetLatLon(lat, lon, bearingDeg, distM) {
    const R = 6371000;
    const d = distM / R;
    const br = bearingDeg * Math.PI / 180;
    const lat1 = lat * Math.PI / 180;
    const lon1 = lon * Math.PI / 180;
    const lat2 = Math.asin(Math.sin(lat1) * Math.cos(d) + Math.cos(lat1) * Math.sin(d) * Math.cos(br));
    const lon2 = lon1 + Math.atan2(Math.sin(br) * Math.sin(d) * Math.cos(lat1), Math.cos(d) - Math.sin(lat1) * Math.sin(lat2));
    return [lat2 * 180 / Math.PI, lon2 * 180 / Math.PI];
  }

  function renderGpsOverlays() {
    gpsLayer.clearLayers();
    if (!state.gps) return;
    const { lat, lon } = state.gps;

    if (state.showDistanceRings) {
      [75, 150, 300, 400].forEach((r) => {
        L.circle([lat, lon], { radius: r, color: '#ffffff', weight: 1.5, fill: false, opacity: 0.85 }).addTo(gpsLayer);
      });
    }

    if (state.showLiveData && state.showScentCone && state.wind) {
      const blowDeg = (state.wind.fromDeg + 180) % 360;
      const pts = [[lat, lon]];
      for (let a = blowDeg - 19; a <= blowDeg + 19; a += 4) {
        pts.push(offsetLatLon(lat, lon, (a + 360) % 360, 350));
      }
      pts.push([lat, lon]);
      L.polygon(pts, { color: '#65a30d', weight: 1.5, fillColor: '#a3e635', fillOpacity: 0.32 }).addTo(gpsLayer);
    }

    L.circleMarker([lat, lon], {
      radius: 8, color: '#ffffff', weight: 3, fillColor: '#2563eb', fillOpacity: 1
    }).addTo(gpsLayer);
  }

  function updateTerrainBanner() {
    const el = document.getElementById('terrain-banner');
    if (!state.showTerrainBanner || !state.gps) {
      el.classList.add('hidden');
      return;
    }
    const res = evaluateTerrain(state.gps.lat, state.gps.lon);
    if (!res) return;
    el.classList.remove('hidden', 'inside', 'outside');
    if (res.inside) {
      el.classList.add('inside');
      el.textContent = `Innenfor jaktterreng (${res.parcel}) • ${res.meters} m til grense`;
    } else {
      el.classList.add('outside');
      el.textContent = `ADVARSEL: Utenfor jaktterrenget! (${res.meters} m fra grense)`;
    }
  }

  function updatePropLine() {
    const el = document.getElementById('current-prop-text');
    if (!state.showLiveData || !state.showPropLine) {
      el.classList.add('hidden');
      return;
    }
    el.classList.remove('hidden');
  }

  // GPS tracking
  let lastPropLookup = 0;
  if ('geolocation' in navigator) {
    navigator.geolocation.watchPosition(
      (pos) => {
        const lat = pos.coords.latitude;
        const lon = pos.coords.longitude;
        state.gps = { lat, lon };
        if (pos.coords.altitude !== null && !isNaN(pos.coords.altitude)) {
          state.altitudeM = Math.round(pos.coords.altitude);
        }
        if (state.followGps) map.setView([lat, lon], Math.max(map.getZoom(), 14));

        const last = state.ownTrack[state.ownTrack.length - 1];
        if (!last || map.distance([last[0], last[1]], [lat, lon]) >= 12) {
          if (last) state.ownDistM += Math.round(map.distance([last[0], last[1]], [lat, lon]));
          state.ownTrack.push([lat, lon]);
          ownTrackLayer.clearLayers();
          if (state.ownTrack.length >= 2) {
            L.polyline(state.ownTrack, { color: '#0ea5e9', weight: 3 }).addTo(ownTrackLayer);
          }
        }

        renderGpsOverlays();
        updateTerrainBanner();

        const terr = evaluateTerrain(lat, lon);
        if (terr && terr.inside && state.showLiveData && state.showPropLine) {
          const cur = document.getElementById('current-prop-text').textContent;
          if (cur.startsWith('Søker') || cur.startsWith('GPS:')) {
            const altStr = state.altitudeM !== null ? ` • ${state.altitudeM} moh` : '';
            document.getElementById('current-prop-text').textContent = `Du står på: Drangedal ${terr.parcel}${altStr}`;
          }
        }

        const now = Date.now();
        if (state.showLiveData && now - lastPropLookup > 15000) {
          lastPropLookup = now;
          lookupProperty(lat, lon, true);
          fetchWeather(lat, lon);
        }
      },
      () => {
        document.getElementById('current-prop-text').textContent = 'Gi GPS-tilgang for å se posisjon';
      },
      { enableHighAccuracy: true, maximumAge: 5000, timeout: 15000 }
    );
  }

  async function lookupProperty(lat, lon, isCurrent = false) {
    try {
      const res = await fetch(`https://api.kartverket.no/eiendom/v1/punkt?nord=${lat.toFixed(6)}&ost=${lon.toFixed(6)}&koordsys=4326`);
      const data = await res.json();
      const first = Array.isArray(data) ? data[0] : (data.eiendom?.[0] || data.features?.[0]?.properties || data);
      const gnr = first?.gaardsnummer ?? first?.gardsnummer;
      const bnr = first?.bruksnummer;
      if (!first || (!gnr && !bnr)) return null;
      const label = `${first.kommunenavn || ''} gnr ${gnr} / bnr ${bnr}`.trim();
      if (isCurrent && state.showLiveData) {
        document.getElementById('current-prop-text').textContent = `Du står på: ${label}`;
      }
      return { label, lat, lon, raw: first };
    } catch {
      return null;
    }
  }

  // Weather from Yr / MET
  async function fetchWeather(lat = 59.155, lon = 9.055) {
    if (!state.showLiveData) return;
    try {
      const r = await fetch(`https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=${lat.toFixed(4)}&lon=${lon.toFixed(4)}`);
      const d = await r.json();
      const ts = d.properties?.timeseries || [];
      if (!ts.length) return;
      const first = ts[0].data.instant.details;
      state.wind = {
        speedMs: first.wind_speed || 0,
        fromDeg: first.wind_from_direction || 0,
        tempC: first.air_temperature || 0,
        hourly: ts.slice(0, 16),
      };
      document.getElementById('yr-summary').textContent = `${state.wind.speedMs.toFixed(1)} m/s • ${Math.round(state.wind.tempC)}°`;
      renderGpsOverlays();
    } catch {}
    try {
      const today = new Date().toISOString().slice(0, 10);
      const sr = await fetch(`https://api.met.no/weatherapi/sunrise/3.0/sun?lat=${lat.toFixed(4)}&lon=${lon.toFixed(4)}&date=${today}&offset=%2B01:00`);
      const sd = await sr.json();
      const props = sd.properties || {};
      state.sun = {
        rise: (props.sunrise?.time || '').slice(11, 16) || '--:--',
        set: (props.sunset?.time || '').slice(11, 16) || '--:--',
      };
    } catch {}
  }
  fetchWeather();

  // Posts rendering (with 150m safety circles, 90-deg safe sector, and Skuddplass flight arrow)
  function renderPosts() {
    postsLayer.clearLayers();
    state.posts.forEach((p) => {
      if (p.category === 'Sikkerhetssone') {
        L.circle([p.lat, p.lon], {
          radius: p.safetyRadiusMeters || 150,
          color: '#b91c1c', weight: 2, fillColor: '#dc2626', fillOpacity: 0.22
        }).addTo(postsLayer);
      }
      if (p.category === 'Jaktpost' && p.safeSectorCenterDeg !== undefined && p.safeSectorCenterDeg !== null) {
        const pts = [[p.lat, p.lon]];
        for (let a = p.safeSectorCenterDeg - 45; a <= p.safeSectorCenterDeg + 45; a += 10) {
          pts.push(offsetLatLon(p.lat, p.lon, (a + 360) % 360, 180));
        }
        pts.push([p.lat, p.lon]);
        L.polygon(pts, { color: '#15803d', weight: 1.5, fillColor: '#16a34a', fillOpacity: 0.22 }).addTo(postsLayer);
      }
      if (p.category === 'Skuddplass' && p.flightBearingDeg !== undefined && p.flightBearingDeg !== null) {
        const tip = offsetLatLon(p.lat, p.lon, p.flightBearingDeg, 160);
        const lw = offsetLatLon(tip[0], tip[1], (p.flightBearingDeg + 150) % 360, 28);
        const rw = offsetLatLon(tip[0], tip[1], (p.flightBearingDeg + 210) % 360, 28);
        L.polyline([[p.lat, p.lon], tip, lw, tip, rw], { color: '#dc2626', weight: 3.5 }).addTo(postsLayer);
      }
      const m = L.circleMarker([p.lat, p.lon], {
        radius: 8, color: '#ffffff', weight: 2, fillColor: '#D97724', fillOpacity: 0.95
      }).addTo(postsLayer);
      m.bindPopup(`<b>${p.category}: ${p.name}</b><br>${p.note || ''}`);
    });
  }
  renderPosts();

  let lastPosPublishMs = 0;
  let lastPubLat = null;
  let lastPubLon = null;

  // Team sync (Cloudflare KV relay)
  async function syncTeam() {
    if (!state.showLiveData || !state.team.enabled || !state.team.code) return;
    const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '');
    if (state.gps && state.team.name) {
      const now = Date.now();
      const elapsed = now - lastPosPublishMs;
      const moved = lastPubLat === null || map.distance([lastPubLat, lastPubLon], [state.gps.lat, state.gps.lon]) >= 15;
      if (elapsed >= 180000 || (elapsed >= 60000 && moved)) {
        lastPosPublishMs = now;
        lastPubLat = state.gps.lat;
        lastPubLon = state.gps.lon;
        fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}`, {
          method: 'POST',
          headers: { 'Title': 'NasOstPos' },
          body: JSON.stringify({ name: state.team.name, lat: state.gps.lat, lon: state.gps.lon, updatedAtMillis: now, status: state.team.status || 'På post' }),
        }).catch(() => {});
      }
    }
    try {
      const r = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}/json?poll=1&since=6h`);
      const text = await r.text();
      const members = {};
      const chats = [];
      let latestClearMs = 0;
      const cutoff = Date.now() - 30 * 60000;
      text.split('\n').forEach((line) => {
        if (!line.trim()) return;
        try {
          const ev = JSON.parse(line);
          if (ev.title === 'NasOstChatClear') {
            const ts = Number(ev.message) || 0;
            if (ts > latestClearMs) latestClearMs = ts;
            return;
          }
          const msg = JSON.parse(ev.message);
          if (ev.title === 'NasOstChat') {
            chats.push(msg);
          } else if (msg.updatedAtMillis >= cutoff && msg.name.toLowerCase() !== (state.team.name || '').toLowerCase()) {
            if (!members[msg.name] || msg.updatedAtMillis > members[msg.name].updatedAtMillis) {
              members[msg.name] = msg;
            }
          }
        } catch {}
      });
      state.teamMembers = Object.values(members);
      state.teamChats = chats.filter((c) => (c.sentAtMillis || 0) > latestClearMs).slice(-30);
      localStorage.setItem(STORAGE_CHATS, JSON.stringify(state.teamChats));

      if (state.teamChats.length) {
        const maxMs = Math.max(...state.teamChats.map((c) => c.sentAtMillis || 0));
        if (!state.chatBaselineInit) {
          state.chatBaselineInit = true;
          state.lastSeenChatMs = maxMs;
        } else {
          const own = (state.team.name || '').trim().toLowerCase();
          const incoming = state.teamChats.filter((c) => (c.sentAtMillis || 0) > state.lastSeenChatMs && (!own || (c.sender || '').toLowerCase() !== own));
          if (maxMs > state.lastSeenChatMs) state.lastSeenChatMs = maxMs;
          if (incoming.length) {
            state.unreadChatCount += incoming.length;
            updateChatBadge();
            if (state.chatNotifications) {
              const lastMsg = incoming[incoming.length - 1];
              showInfoCard(`<b>Melding fra ${lastMsg.sender}</b><br>${lastMsg.text}`);
              if ('Notification' in window && Notification.permission === 'granted') {
                new Notification(`NåsØst – ${lastMsg.sender}`, { body: lastMsg.text });
              }
            }
          }
        }
      }
      teamLayer.clearLayers();
      state.teamMembers.forEach((m) => {
        L.circleMarker([m.lat, m.lon], {
          radius: 9, color: '#ffffff', weight: 2, fillColor: '#1e293b', fillOpacity: 1
        }).bindTooltip(m.name, { permanent: true, direction: 'bottom' }).addTo(teamLayer);
      });
    } catch {}
  }
  syncTeam();
  setInterval(syncTeam, 25000);

  async function renderMeasureCard(customLabel = null) {
    measureLayer.clearLayers();
    if (state.measurePoints.length >= 2) {
      L.polyline(state.measurePoints, { color: '#D97724', weight: 4 }).addTo(measureLayer);
    }
    state.measurePoints.forEach((pt) => L.circleMarker(pt, { radius: 5, color: '#D97724', fillOpacity: 1 }).addTo(measureLayer));
    let total = 0;
    for (let i = 0; i < state.measurePoints.length - 1; i++) {
      total += map.distance(state.measurePoints[i], state.measurePoints[i + 1]);
    }
    const distStr = total >= 1000 ? (total / 1000).toFixed(2) + ' km' : Math.round(total) + ' m';
    const title = customLabel || `Avstandsmåler (${state.measurePoints.length} punkt)`;
    const baseHtml = state.measurePoints.length < 2
      ? `<b>${title}</b><br><small>Trykk på kartet eller velg to stedsnavn</small>`
      : `<b>${title}</b><br>Avstand: <b>${distStr}</b> <span id="elev-txt"><small>(henter høyde…)</small></span>`;
    showInfoCard(`${baseHtml}<div style="margin-top:6px;display:flex;gap:6px;"><button class="btn" style="padding:5px 9px;font-size:12px;" onclick="window.__pickMeasurePlaces()">Stedsnavn</button><button class="btn secondary" style="padding:5px 9px;font-size:12px;" onclick="window.__clearMeasure()">Tøm</button></div>`);

    if (state.measurePoints.length >= 2) {
      try {
        const sampled = [];
        for (let i = 0; i < state.measurePoints.length - 1; i++) {
          const a = state.measurePoints[i];
          const b = state.measurePoints[i + 1];
          const steps = state.measurePoints.length === 2 ? 14 : 4;
          for (let s = 0; s < steps; s++) {
            const t = s / steps;
            sampled.push([Number((a[1] + (b[1] - a[1]) * t).toFixed(6)), Number((a[0] + (b[0] - a[0]) * t).toFixed(6))]);
          }
        }
        const last = state.measurePoints[state.measurePoints.length - 1];
        sampled.push([Number(last[1].toFixed(6)), Number(last[0].toFixed(6))]);
        const res = await fetch(`https://ws.geonorge.no/hoydedata/v1/punkt?punkter=${encodeURIComponent(JSON.stringify(sampled))}&koordsys=4326`);
        const data = await res.json();
        const hs = (data.punkter || []).map((p) => p.z).filter((z) => typeof z === 'number');
        if (hs.length >= 2) {
          let gain = 0, loss = 0;
          for (let i = 1; i < hs.length; i++) {
            const d = hs[i] - hs[i - 1];
            if (d > 0) gain += d; else loss += -d;
          }
          const sM = Math.round(hs[0]);
          const eM = Math.round(hs[hs.length - 1]);
          const net = eM - sM;
          const el = document.getElementById('elev-txt');
          if (el) el.innerHTML = `<br><small>Høyde: <b>${sM} → ${eM} moh.</b> (${net >= 0 ? '+' : ''}${net} m) • ↗ +${Math.round(gain)} m / ↘ -${Math.round(loss)} m</small>`;
        }
      } catch {}
    }
  }

  window.__pickMeasurePlaces = () => {
    const items = [];
    if (state.gps) items.push({ name: 'Min GPS', lat: state.gps.lat, lon: state.gps.lon });
    [...state.places].sort((a, b) => a.name.localeCompare(b.name, 'nb')).forEach((p) => items.push({ name: p.name, lat: p.lat, lon: p.lon }));
    state.posts.forEach((p) => items.push({ name: `${p.category}: ${p.name}`, lat: p.lat, lon: p.lon }));
    let pickFrom = true;
    let fromItem = items[0] || null;
    let toItem = null;
    let q = '';

    const drawList = (b) => {
      b.querySelector('#pm-from').textContent = 'Fra: ' + (fromItem ? fromItem.name : 'Velg');
      b.querySelector('#pm-to').textContent = 'Til: ' + (toItem ? toItem.name : 'Velg');
      b.querySelector('#pm-from').className = pickFrom ? 'btn' : 'btn-secondary';
      b.querySelector('#pm-to').className = !pickFrom ? 'btn' : 'btn-secondary';
      const list = items.filter((x) => !q || x.name.toLowerCase().includes(q.toLowerCase())).slice(0, 60);
      b.querySelector('#pm-list').innerHTML = list.map((x, idx) =>
        `<div class="list-item" style="cursor:pointer;padding:8px;" data-idx="${items.indexOf(x)}"><strong>${x.name}</strong></div>`
      ).join('') || '<p>Ingen treff</p>';
    };

    openSheet('Mål avstand & høyde', `
      <div style="display:flex;gap:6px;margin-bottom:6px;">
        <button id="pm-from" class="btn" type="button" style="flex:1;font-size:12px;">Fra: Velg</button>
        <button id="pm-to" class="btn-secondary" type="button" style="flex:1;font-size:12px;">Til: Velg</button>
      </div>
      <input id="pm-q" class="input" placeholder="Søk f.eks. Dassen eller Sveinsmyrane" style="margin-bottom:6px;">
      <div id="pm-list" style="display:flex;flex-direction:column;gap:4px;max-height:42vh;overflow:auto;"></div>
      <button id="pm-go" class="btn" type="button" style="margin-top:8px;">Beregn avstand &amp; høyde</button>
    `, (b) => {
      drawList(b);
      b.querySelector('#pm-from').onclick = () => { pickFrom = true; drawList(b); };
      b.querySelector('#pm-to').onclick = () => { pickFrom = false; drawList(b); };
      b.querySelector('#pm-q').oninput = (e) => { q = e.target.value; drawList(b); };
      b.querySelector('#pm-list').onclick = (e) => {
        const row = e.target.closest('[data-idx]');
        if (!row) return;
        const chosen = items[Number(row.dataset.idx)];
        if (pickFrom) { fromItem = chosen; pickFrom = false; } else { toItem = chosen; }
        q = '';
        b.querySelector('#pm-q').value = '';
        drawList(b);
      };
      b.querySelector('#pm-go').onclick = () => {
        if (!fromItem || !toItem) { alert('Velg både Fra og Til'); return; }
        state.isMeasuring = true;
        state.followGps = false;
        document.getElementById('measure-btn').classList.add('active');
        state.measurePoints = [[fromItem.lat, fromItem.lon], [toItem.lat, toItem.lon]];
        closeSheet();
        map.setView([(fromItem.lat + toItem.lat) / 2, (fromItem.lon + toItem.lon) / 2], 13);
        renderMeasureCard(`${fromItem.name} → ${toItem.name}`);
      };
    });
  };

  // Map click: measure or property lookup
  map.on('click', async (e) => {
    if (state.isMeasuring) {
      state.measurePoints.push([e.latlng.lat, e.latlng.lng]);
      renderMeasureCard();
      return;
    }

    if (state.showLiveData) {
      const prop = await lookupProperty(e.latlng.lat, e.latlng.lng, false);
      if (prop) {
        showInfoCard(`<b>${prop.label}</b><br><small>${prop.lat.toFixed(5)}, ${prop.lon.toFixed(5)}</small> <button class="btn" onclick="window.__savePostAt(${prop.lat},${prop.lon})">Lagre post</button>`);
      }
    }
  });

  function showInfoCard(html) {
    const c = document.getElementById('info-card');
    c.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;gap:8px;"><div>${html}</div><button class="icon-btn" onclick="document.getElementById('info-card').classList.add('hidden')">✕</button></div>`;
    c.classList.remove('hidden');
  }

  window.__clearMeasure = () => {
    state.measurePoints = [];
    measureLayer.clearLayers();
    document.getElementById('info-card').classList.add('hidden');
  };

  window.__savePostAt = (lat, lon) => openAddPostModal(lat, lon);

  // Sheet helpers
  function openSheet(title, html, onMount) {
    document.getElementById('sheet-title').textContent = title;
    const body = document.getElementById('sheet-body');
    body.innerHTML = html;
    document.getElementById('sheet-backdrop').classList.remove('hidden');
    if (onMount) onMount(body);
  }
  function closeSheet() {
    document.getElementById('sheet-backdrop').classList.add('hidden');
  }
  document.getElementById('sheet-close').onclick = closeSheet;
  document.getElementById('sheet-backdrop').onclick = (e) => {
    if (e.target.id === 'sheet-backdrop') closeSheet();
  };

  // Buttons
  document.getElementById('gps-btn').onclick = () => {
    state.followGps = true;
    document.getElementById('gps-btn')?.classList.add('primary');
    if (state.gps) map.setView([state.gps.lat, state.gps.lon], 15);
  };

  document.getElementById('measure-btn').onclick = () => {
    state.isMeasuring = !state.isMeasuring;
    document.getElementById('measure-btn').classList.toggle('active', state.isMeasuring);
    if (!state.isMeasuring) {
      window.__clearMeasure();
    } else {
      renderMeasureCard();
    }
  };

  document.getElementById('nav-layers').onclick = () => {
    openSheet('Kartlag', `
      <label class="row-toggle"><span>Marker 7/5, 7/33, 7/34 (Nils)</span><input type="checkbox" id="t-nils" ${state.showNilsTerrain ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Marker 7/6 (Gunnar)</span><input type="checkbox" id="t-gunnar" ${state.showGunnarTerrain ? 'checked' : ''}></label>
      <label class="row-toggle"><span>LiDAR-traktorveier (offline)</span><input type="checkbox" id="t-lidar" ${state.showLidarTrails ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Detaljerte stedsnavn (dra for å flytte)</span><input type="checkbox" id="t-places" ${state.showCustomPlaces ? 'checked' : ''}></label>
      <button class="btn-secondary" id="btn-open-places" type="button" style="width:100%;margin-bottom:8px;">Gå gjennom, slett duplikater &amp; eksporter stedsnavn (${state.places.length})</button>
      <label class="row-toggle"><span>Skogsbilveier og traktorveier</span><input type="checkbox" id="t-roads" ${state.showForestRoads ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Eiendomsgrenser (Matrikkel)</span><input type="checkbox" id="t-bounds" ${state.showBoundaries ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Vitringskjegle (vind/lukt)</span><input type="checkbox" id="t-scent" ${state.showScentCone ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Avstandsringer (75–400 m)</span><input type="checkbox" id="t-rings" ${state.showDistanceRings ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Vis mitt spor</span><input type="checkbox" id="t-track" ${state.showOwnTrack ? 'checked' : ''}></label>
      <hr>
      <strong>Bakgrunnskart</strong>
      <label class="row-toggle"><span>Topokart (Kartverket)</span><input type="radio" name="bm" value="topo" ${state.baseLayer === 'topo' ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Gråtone</span><input type="radio" name="bm" value="graatone" ${state.baseLayer === 'graatone' ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Turkart</span><input type="radio" name="bm" value="turkart" ${state.baseLayer === 'turkart' ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Terrengskygge (LiDAR DTM)</span><input type="radio" name="bm" value="dtm" ${state.baseLayer === 'dtm' ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Flyfoto / Satellitt</span><input type="radio" name="bm" value="flyfoto" ${state.baseLayer === 'flyfoto' ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Stedsnavn på flyfoto</span><input type="checkbox" id="t-sn" ${state.showPlaceNamesOnFlyfoto ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Høydekoter på flyfoto</span><input type="checkbox" id="t-hk" ${state.showContoursOnFlyfoto ? 'checked' : ''}></label>
    `, (b) => {
      b.querySelector('#t-nils').onchange = (e) => { state.showNilsTerrain = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-gunnar').onchange = (e) => { state.showGunnarTerrain = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-lidar').onchange = (e) => { state.showLidarTrails = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-places').onchange = (e) => { state.showCustomPlaces = e.target.checked; renderPlaces(); };
      b.querySelector('#btn-open-places').onclick = () => openPlacesEditor();
      b.querySelector('#t-roads').onchange = (e) => { state.showForestRoads = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-bounds').onchange = (e) => { state.showBoundaries = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-scent').onchange = (e) => { state.showScentCone = e.target.checked; renderGpsOverlays(); };
      b.querySelector('#t-rings').onchange = (e) => { state.showDistanceRings = e.target.checked; renderGpsOverlays(); };
      b.querySelector('#t-track').onchange = (e) => { state.showOwnTrack = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-sn').onchange = (e) => { state.showPlaceNamesOnFlyfoto = e.target.checked; syncMapLayers(); };
      b.querySelector('#t-hk').onchange = (e) => { state.showContoursOnFlyfoto = e.target.checked; syncMapLayers(); };
      b.querySelectorAll('input[name="bm"]').forEach((r) => {
        r.onchange = (e) => { state.baseLayer = e.target.value; syncMapLayers(); };
      });
    });
  };

  document.getElementById('nav-settings').onclick = () => {
    openSheet('Innstillinger', `
      <label class="row-toggle"><span>Vis live-data (vær, jaktlag, oppslag)</span><input type="checkbox" id="s-live" ${state.showLiveData ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Vis posisjonslinje (Du står på…)</span><input type="checkbox" id="s-prop" ${state.showPropLine ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Vis terrengstatus (innenfor/utenfor)</span><input type="checkbox" id="s-terr" ${state.showTerrainBanner ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Varsle ved ny lag-melding</span><input type="checkbox" id="s-chat" ${state.chatNotifications ? 'checked' : ''}></label>
      <label class="row-toggle"><span>Skumringsmodus (rødt nattfilter)</span><input type="checkbox" id="s-twi" ${state.twilightMode ? 'checked' : ''}></label>
      <hr>
      <div style="font-size:13px;color:#6b7280;">Laget av Nils Naas 2026 • NåsØst Web v3.0 (PWA)</div>
    `, (b) => {
      b.querySelector('#s-live').onchange = (e) => {
        state.showLiveData = e.target.checked;
        document.getElementById('yr-btn').classList.toggle('hidden', !state.showLiveData);
        updatePropLine();
        syncMapLayers();
        renderGpsOverlays();
      };
      b.querySelector('#s-prop').onchange = (e) => {
        state.showPropLine = e.target.checked;
        updatePropLine();
      };
      b.querySelector('#s-terr').onchange = (e) => { state.showTerrainBanner = e.target.checked; updateTerrainBanner(); };
      b.querySelector('#s-chat').onchange = (e) => {
        state.chatNotifications = e.target.checked;
        if (state.chatNotifications && 'Notification' in window && Notification.permission === 'default') {
          Notification.requestPermission().catch(() => {});
        }
      };
      b.querySelector('#s-twi').onchange = (e) => {
        state.twilightMode = e.target.checked;
        document.getElementById('twilight-overlay').classList.toggle('hidden', !state.twilightMode);
      };
    });
  };

  document.getElementById('yr-btn').onclick = () => {
    const sunHtml = state.sun ? `<div class="list-item"><strong>Sol opp: ${state.sun.rise}</strong><strong>Sol ned: ${state.sun.set}</strong></div>` : '';
    const rows = (state.wind?.hourly || []).map((h) => {
      const time = (h.time || '').slice(11, 16);
      const det = h.data.instant.details;
      return `<div class="list-item"><strong>${time}</strong><span>${det.wind_speed} m/s</span><strong>${Math.round(det.air_temperature)}°</strong></div>`;
    }).join('') || '<p>Ingen værdata tilgjengelig ennå.</p>';
    openSheet('Værmelding (Yr / MET)', sunHtml + rows);
  };

  function updateChatBadge() {
    const fab = document.getElementById('chat-fab');
    const badge = document.getElementById('chat-badge');
    const showFab = state.showLiveData && (state.team.enabled || state.unreadChatCount > 0);
    fab.classList.toggle('hidden', !showFab);
    badge.classList.toggle('hidden', state.unreadChatCount <= 0);
    badge.textContent = String(Math.min(state.unreadChatCount, 99));
  }
  updateChatBadge();

  document.getElementById('chat-fab').onclick = () => {
    state.unreadChatCount = 0;
    updateChatBadge();
    document.getElementById('nav-team').click();
  };

  let lightboxDeg = 0;
  window.__openLightbox = (src) => {
    lightboxDeg = 0;
    const img = document.getElementById('img-lightbox-img');
    img.src = src;
    img.style.transform = 'rotate(0deg)';
    document.getElementById('img-lightbox').classList.remove('hidden');
  };
  document.getElementById('img-lightbox-rotate').onclick = (e) => {
    e.stopPropagation();
    lightboxDeg = (lightboxDeg + 90) % 360;
    document.getElementById('img-lightbox-img').style.transform = `rotate(${lightboxDeg}deg)`;
  };
  document.getElementById('img-lightbox').onclick = () => {
    document.getElementById('img-lightbox').classList.add('hidden');
  };

  document.getElementById('nav-team').onclick = () => {
    state.unreadChatCount = 0;
    updateChatBadge();
    const chatsHtml = state.teamChats.slice(-8).map((c) => {
      const dataUrl = c.imageBase64 ? `data:image/jpeg;base64,${c.imageBase64.replace(/^data:image\/\w+;base64,/, '')}` : '';
      const imgHtml = dataUrl
        ? `<img src="${dataUrl}" onclick="window.__openLightbox(this.src)" style="width:100%;max-height:200px;object-fit:cover;border-radius:8px;margin-top:6px;cursor:pointer;" alt="Bilde">`
        : '';
      return `<div class="list-item"><div style="width:100%;"><strong>${c.sender}</strong><br>${c.text}${imgHtml}</div></div>`;
    }).join('');
    openSheet('Jaktlag – Live posisjon & chat', `
      <input id="tm-name" class="input" placeholder="Ditt navn (f.eks. Nils)" value="${state.team.name || ''}">
      <input id="tm-code" class="input" placeholder="Lagkode (f.eks. nasost-jakt)" value="${state.team.code || ''}">
      <label class="row-toggle"><span>Koble til jaktlag</span><input type="checkbox" id="tm-en" ${state.team.enabled ? 'checked' : ''}></label>
      <select id="tm-status" class="input">
        <option value="På post" ${(state.team.status || 'På post') === 'På post' ? 'selected' : ''}>Status: På post</option>
        <option value="Går på los" ${state.team.status === 'Går på los' ? 'selected' : ''}>Status: Går på los</option>
        <option value="Pause / ferdig" ${state.team.status === 'Pause / ferdig' ? 'selected' : ''}>Status: Pause / ferdig</option>
      </select>
      <button id="tm-save" class="btn">Lagre og synkroniser</button>
      <div style="display:flex;gap:8px;">
        <button id="tm-sos-shot" class="btn secondary" style="flex:1;" type="button">Skutt / Hjelp</button>
        <button id="tm-sos-track" class="btn secondary" style="flex:1;" type="button">Ettersøk</button>
      </div>
      <hr>
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <strong>Lag-chat</strong>
        <button id="tm-clear" class="btn secondary" type="button">Ny chat / Tøm</button>
      </div>
      ${chatsHtml}
      <div style="display:flex;gap:8px;align-items:center;">
        <label class="btn secondary" style="padding:10px 12px;cursor:pointer;" title="Ta bilde">
          📷<input id="tm-photo" type="file" accept="image/*" capture="environment" style="display:none;">
        </label>
        <input id="tm-chat" class="input" placeholder="Skriv melding til laget…">
        <button id="tm-send" class="btn">Send</button>
      </div>
    `, (b) => {
      b.querySelector('#tm-save').onclick = () => {
        state.team = {
          name: b.querySelector('#tm-name').value.trim(),
          code: b.querySelector('#tm-code').value.trim(),
          enabled: b.querySelector('#tm-en').checked,
          status: b.querySelector('#tm-status').value,
        };
        localStorage.setItem(STORAGE_TEAM, JSON.stringify(state.team));
        if (state.team.enabled && state.chatNotifications && 'Notification' in window && Notification.permission === 'default') {
          Notification.requestPermission().catch(() => {});
        }
        lastPosPublishMs = 0;
        syncTeam();
        closeSheet();
      };
      b.querySelector('#tm-sos-shot').onclick = () => {
        const pt = state.gps || { lat: 59.155, lon: 9.055 };
        sendChatPayload(`Skutt vilt – trenger hjelp! Posisjon: ${pt.lat.toFixed(5)}, ${pt.lon.toFixed(5)}`, null);
      };
      b.querySelector('#tm-sos-track').onclick = () => {
        const pt = state.gps || { lat: 59.155, lon: 9.055 };
        sendChatPayload(`Ettersøk pågår! Posisjon: ${pt.lat.toFixed(5)}, ${pt.lon.toFixed(5)}`, null);
      };
      b.querySelector('#tm-clear').onclick = async () => {
        if (!state.team.code) return;
        const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '');
        const resp = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}`, {
          method: 'POST',
          headers: { 'Title': 'NasOstChatClear' },
          body: String(Date.now()),
        });
        state.teamChats = [];
        document.getElementById('nav-team').click();
      };
      async function sendChatPayload(txt, imageBase64) {
        const nameVal = b.querySelector('#tm-name').value.trim();
        const codeVal = b.querySelector('#tm-code').value.trim();
        if (!txt && !imageBase64) return;
        if (!codeVal) {
          alert('Skriv inn en lagkode først.');
          return;
        }
        state.team = {
          name: nameVal || state.team.name || 'iPhone',
          code: codeVal,
          enabled: true,
        };
        localStorage.setItem(STORAGE_TEAM, JSON.stringify(state.team));

        const topic = 'nasost_jakt_' + codeVal.toLowerCase().replace(/[^a-z0-9_-]/g, '');
        const msgObj = {
          sender: state.team.name,
          text: txt || 'Bilde',
          sentAtMillis: Date.now(),
          imageBase64: imageBase64 || null,
        };
        try {
          const resp = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}`, {
            method: 'POST',
            headers: { 'Title': 'NasOstChat' },
            body: JSON.stringify(msgObj),
          });
          if (!resp.ok) throw new Error('HTTP ' + resp.status);
          state.teamChats.push(msgObj);
          state.lastSeenChatMs = msgObj.sentAtMillis;
          b.querySelector('#tm-chat').value = '';
          document.getElementById('nav-team').click();
        } catch (err) {
          alert('Kunne ikke sende melding: ' + err.message);
        }
      }

      b.querySelector('#tm-send').onclick = () => sendChatPayload(b.querySelector('#tm-chat').value.trim(), null);

      b.querySelector('#tm-photo').onchange = (e) => {
        const file = e.target.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          const img = new Image();
          img.onload = () => {
            const maxDim = 800;
            const scale = Math.min(1, maxDim / Math.max(img.width, img.height));
            const canvas = document.createElement('canvas');
            canvas.width = Math.max(1, Math.round(img.width * scale));
            canvas.height = Math.max(1, Math.round(img.height * scale));
            canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height);
            const dataUrl = canvas.toDataURL('image/jpeg', 0.65);
            const base64 = dataUrl.split(',')[1];
            sendChatPayload(b.querySelector('#tm-chat').value.trim(), base64);
          };
          img.src = reader.result;
        };
        reader.readAsDataURL(file);
      };
    });
  };

  function openAddPostModal(lat, lon) {
    openSheet('Lag post/Stedsnavn', `
      <select id="p-cat" class="input">
        <option>Jaktpost</option>
        <option>Skuddplass</option>
        <option>Observert vilt</option>
        <option>Skutt vilt</option>
        <option>Rovdyr / ulv</option>
        <option>Sikkerhetssone</option>
        <option>Parkering</option>
        <option value="__PLACENAME__">Stedsnavn</option>
      </select>
      <input id="p-name" class="input" placeholder="Navn (f.eks. Post 4 eller Svartmyra)">
      <input id="p-note" class="input" placeholder="Notat (valgfritt)">
      <button id="p-save" class="btn">Lagre</button>
    `, (b) => {
      const catSel = b.querySelector('#p-cat');
      const noteEl = b.querySelector('#p-note');
      const nameEl = b.querySelector('#p-name');
      catSel.onchange = () => {
        const isPlace = catSel.value === '__PLACENAME__';
        noteEl.style.display = isPlace ? 'none' : 'block';
        nameEl.placeholder = isPlace ? 'Stedsnavn (f.eks. Svartmyra)' : 'Navn (f.eks. Post 4)';
      };
      b.querySelector('#p-save').onclick = () => {
        const cat = catSel.value;
        const nameVal = nameEl.value.trim();
        if (cat === '__PLACENAME__') {
          if (!nameVal) { alert('Skriv inn stedsnavn'); return; }
          state.places.unshift({
            id: 'usr_' + Date.now(),
            name: nameVal,
            lat: Number(lat.toFixed(6)),
            lon: Number(lon.toFixed(6)),
            source: 'egendefinert'
          });
          state.showCustomPlaces = true;
          savePlaces();
          renderPlaces();
          closeSheet();
          return;
        }
        state.posts.unshift({
          id: Date.now().toString(),
          category: cat,
          name: nameVal || cat,
          note: noteEl.value.trim(),
          lat, lon
        });
        localStorage.setItem(STORAGE_POSTS, JSON.stringify(state.posts));
        renderPosts();
        closeSheet();
      };
    });
  }

  document.getElementById('nav-add').onclick = () => {
    const c = map.getCenter();
    openAddPostModal(c.lat, c.lng);
  };

  document.getElementById('nav-posts').onclick = () => {
    const list = state.posts.map((p, idx) => `
      <div class="list-item">
        <div onclick="window.__goPost(${p.lat},${p.lon})" style="flex:1;cursor:pointer;">
          <strong>${p.category}: ${p.name}</strong><br><small>${p.note || ''}</small>
        </div>
        <button class="btn secondary" onclick="window.__delPost(${idx})">Slett</button>
      </div>
    `).join('') || '<p>Ingen lagrede poster ennå.</p>';
    openSheet(`Poster (${state.posts.length})`, `
      <div style="display:flex;gap:8px;">
        <button id="p-cloud-up" class="btn" style="flex:1;" type="button">Del poster i sky</button>
        <button id="p-cloud-down" class="btn secondary" style="flex:1;" type="button">Hent fra laget</button>
      </div>
      ${list}
    `, (b) => {
      b.querySelector('#p-cloud-up').onclick = async () => {
        if (!state.team.code) { alert('Sett lagkode under Jaktlag først.'); return; }
        const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '') + '_sharedposts';
        await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}`, {
          method: 'POST', headers: { 'Title': 'NasOstChat' }, body: JSON.stringify(state.posts)
        });
        alert(`Lastet opp ${state.posts.length} poster til laget!`);
      };
      b.querySelector('#p-cloud-down').onclick = async () => {
        if (!state.team.code) { alert('Sett lagkode under Jaktlag først.'); return; }
        const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '') + '_sharedposts';
        const r = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}/json?poll=1`);
        const text = await r.text();
        let cloud = [];
        text.split('\n').forEach((line) => {
          if (!line.trim()) return;
          try { cloud = JSON.parse(JSON.parse(line).message); } catch {}
        });
        if (!cloud.length) { alert('Ingen delte poster funnet.'); return; }
        const ids = new Set(state.posts.map((x) => x.id));
        const added = cloud.filter((x) => !ids.has(x.id));
        state.posts = [...added, ...state.posts];
        localStorage.setItem(STORAGE_POSTS, JSON.stringify(state.posts));
        renderPosts();
        document.getElementById('nav-posts').click();
      };
    });
  };
  window.__goPost = (lat, lon) => { state.followGps = false; map.setView([lat, lon], 16); closeSheet(); };
  window.__delPost = (idx) => { state.posts.splice(idx, 1); localStorage.setItem(STORAGE_POSTS, JSON.stringify(state.posts)); renderPosts(); document.getElementById('nav-posts').click(); };

  function openPlacesEditor(initialQuery = '') {
    let filterMode = 'all'; // 'all' | 'kartbilde' | 'dups'
    let query = initialQuery;

    function getDuplicateIds() {
      const counts = {};
      state.places.forEach((p) => {
        const k = (p.name || '').trim().toLowerCase();
        counts[k] = (counts[k] || 0) + 1;
      });
      return new Set(Object.keys(counts).filter((k) => counts[k] > 1));
    }

    function downloadFile(filename, content, mime) {
      const blob = new Blob([content], { type: mime });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = filename;
      a.click();
    }

    function renderEditor(bodyEl) {
      const dupNames = getDuplicateIds();
      const filtered = state.places.filter((p) => {
        if (filterMode === 'kartbilde' && p.source !== 'kartbilde') return false;
        if (filterMode === 'dups' && !dupNames.has((p.name || '').trim().toLowerCase())) return false;
        if (query.trim() && !(p.name || '').toLowerCase().includes(query.trim().toLowerCase())) return false;
        return true;
      });

      const listHtml = filtered.slice(0, 120).map((p) => `
        <div class="list-item" style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
          <div style="flex:1;min-width:0;">
            <strong style="display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">${p.name}</strong>
            <small>${p.lat.toFixed(5)}, ${p.lon.toFixed(5)} • ${p.source || ''}</small>
          </div>
          <div style="display:flex;gap:4px;">
            <button type="button" class="btn-secondary" style="padding:5px 7px;font-size:11px;" data-act="go" data-id="${p.id}">Gå til</button>
            <button type="button" class="btn-secondary" style="padding:5px 7px;font-size:11px;" data-act="ren" data-id="${p.id}">Navn</button>
            <button type="button" class="btn-secondary" style="padding:5px 7px;font-size:11px;color:#b91c1c;" data-act="del" data-id="${p.id}">Slett</button>
          </div>
        </div>
      `).join('') || '<p>Ingen treff.</p>';

      bodyEl.querySelector('#pl-count').textContent = `Viser ${Math.min(filtered.length, 120)} av ${filtered.length} (totalt ${state.places.length})`;
      bodyEl.querySelector('#pl-list').innerHTML = listHtml;
    }

    openSheet(`Stedsnavn (${state.places.length})`, `
      <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">
        <button id="pl-cloud-up" class="btn" type="button" style="flex:1;padding:7px 8px;font-size:12px;">Del til laget (sky)</button>
        <button id="pl-cloud-down" class="btn-secondary" type="button" style="flex:1;padding:7px 8px;font-size:12px;">Hent fra laget (sky)</button>
        <button id="pl-refresh-app" class="btn-secondary" type="button" style="padding:7px 10px;font-size:12px;">Oppdater</button>
      </div>
      <div id="pl-status" style="display:none;background:#d0e8d9;color:#0a2116;padding:6px 10px;border-radius:8px;font-size:12px;font-weight:600;margin-bottom:6px;"></div>
      <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">
        <button id="pl-exp-json" class="btn-secondary" type="button" style="flex:1;padding:7px 8px;font-size:11px;">Eksporter JSON</button>
        <button id="pl-exp-gpx" class="btn-secondary" type="button" style="flex:1;padding:7px 8px;font-size:11px;">Eksporter GPX</button>
        <button id="pl-imp-btn" class="btn-secondary" type="button" style="flex:1;padding:7px 8px;font-size:11px;">Importer fil</button>
        <input id="pl-imp-file" type="file" accept=".json,.gpx,application/json,text/plain" style="display:none;">
      </div>
      <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">
        <button id="pl-dedup" class="btn-secondary" type="button" style="flex:1;padding:6px 8px;font-size:11px;">Fjern duplikater</button>
        <button id="pl-add" class="btn-secondary" type="button" style="flex:1;padding:6px 8px;font-size:11px;">+ Nytt i sentrum</button>
        <button id="pl-reload" class="btn-secondary" type="button" style="flex:1;padding:6px 8px;font-size:11px;">Last 350 på nytt</button>
      </div>
      <input id="pl-search" class="input" placeholder="Søk stedsnavn…" value="${query.replace(/"/g, '&quot;')}" style="margin-bottom:6px;">
      <div style="display:flex;gap:6px;margin-bottom:6px;">
        <button id="pl-f-all" class="btn-secondary" type="button" style="flex:1;padding:5px;font-size:11px;">Alle</button>
        <button id="pl-f-kb" class="btn-secondary" type="button" style="flex:1;padding:5px;font-size:11px;">Kartbilde</button>
        <button id="pl-f-dup" class="btn-secondary" type="button" style="flex:1;padding:5px;font-size:11px;">Duplikater</button>
      </div>
      <small id="pl-count" style="display:block;margin-bottom:6px;color:#4b5563;"></small>
      <div id="pl-list" style="display:flex;flex-direction:column;gap:6px;max-height:46vh;overflow:auto;"></div>
    `, (b) => {
      renderEditor(b);
      b.querySelector('#pl-search').oninput = (e) => { query = e.target.value; renderEditor(b); };
      b.querySelector('#pl-f-all').onclick = () => { filterMode = 'all'; renderEditor(b); };
      b.querySelector('#pl-f-kb').onclick = () => { filterMode = 'kartbilde'; renderEditor(b); };
      b.querySelector('#pl-f-dup').onclick = () => { filterMode = 'dups'; renderEditor(b); };
      const setStatus = (txt) => {
        const el = b.querySelector('#pl-status');
        el.textContent = txt;
        el.style.display = 'block';
      };
      b.querySelector('#pl-cloud-up').onclick = async () => {
        if (!state.team.code) { alert('Sett lagkode under Jaktlag først.'); return; }
        setStatus('Sender stedsnavn til laget…');
        const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '') + '_places';
        const r = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}`, {
          method: 'POST', headers: { 'Title': 'NasOstChat' }, body: JSON.stringify(state.places)
        });
        if (!r.ok) { setStatus(`Feil ved sending (HTTP ${r.status})`); return; }
        const msg = `Sendt ${state.places.length} stedsnavn til laget (${new Date().toLocaleTimeString('nb-NO')}).`;
        setStatus(msg);
      };
      b.querySelector('#pl-cloud-down').onclick = async () => {
        if (!state.team.code) { alert('Sett lagkode under Jaktlag først.'); return; }
        setStatus('Henter stedsnavn fra laget…');
        const topic = 'nasost_jakt_' + state.team.code.trim().toLowerCase().replace(/[^a-z0-9_-]/g, '') + '_places';
        const res = await fetch(`https://nasost-relay.nilsnaas.workers.dev/${encodeURIComponent(topic)}/json?poll=1`);
        const text = await res.text();
        let cloud = [];
        text.split('\n').filter(Boolean).forEach((line) => {
          try { const ev = JSON.parse(line); if (ev.message) cloud = JSON.parse(ev.message); } catch {}
        });
        if (!cloud.length) { setStatus('Ingen delte stedsnavn funnet for laget.'); return; }
        const byKey = new Map(state.places.map((p) => [(p.name || '').trim().toLowerCase(), p]));
        let changed = 0;
        cloud.forEach((c) => {
          const k = (c.name || '').trim().toLowerCase();
          if (!k) return;
          const ex = byKey.get(k);
          if (!ex || ex.lat !== c.lat || ex.lon !== c.lon) { byKey.set(k, c); changed++; }
        });
        state.places = Array.from(byKey.values());
        savePlaces();
        renderPlaces();
        renderEditor(b);
        setStatus(`Mottatt ${changed} nye/oppdaterte stedsnavn (${state.places.length} totalt).`);
      };
      b.querySelector('#pl-refresh-app').onclick = async () => {
        setStatus('Oppdaterer kart og stedsnavn…');
        renderPlaces();
        renderPosts();
        syncMapLayers();
        if ('serviceWorker' in navigator) {
          const regs = await navigator.serviceWorker.getRegistrations();
          regs.forEach((r) => r.update());
        }
        setStatus(`Oppdatert (${state.places.length} stedsnavn) kl. ${new Date().toLocaleTimeString('nb-NO')}.`);
      };
      b.querySelector('#pl-imp-btn').onclick = () => b.querySelector('#pl-imp-file').click();
      b.querySelector('#pl-imp-file').onchange = async (ev) => {
        const file = ev.target.files?.[0];
        if (!file) return;
        const txt = await file.text();
        let imported = [];
        if (txt.trim().startsWith('<')) {
          const doc = new DOMParser().parseFromString(txt, 'text/xml');
          doc.querySelectorAll('wpt').forEach((w, idx) => {
            const lat = parseFloat(w.getAttribute('lat'));
            const lon = parseFloat(w.getAttribute('lon'));
            const nm = w.querySelector('name')?.textContent?.trim();
            if (!isNaN(lat) && !isNaN(lon) && nm) {
              imported.push({ id: 'imp_' + Date.now() + '_' + idx, name: nm, lat, lon, source: 'importert' });
            }
          });
        } else {
          try { imported = JSON.parse(txt); } catch {}
        }
        if (!Array.isArray(imported) || !imported.length) { alert('Fant ingen gyldige stedsnavn i filen.'); return; }
        const byKey = new Map(state.places.map((p) => [(p.name || '').trim().toLowerCase(), p]));
        let changed = 0;
        imported.forEach((c) => {
          const k = (c.name || '').trim().toLowerCase();
          if (!k) return;
          const ex = byKey.get(k);
          if (!ex || ex.lat !== c.lat || ex.lon !== c.lon) { byKey.set(k, c); changed++; }
        });
        state.places = Array.from(byKey.values());
        savePlaces();
        renderPlaces();
        renderEditor(b);
        alert(`Importerte ${changed} nye/oppdaterte stedsnavn.`);
      };
      b.querySelector('#pl-exp-json').onclick = () => {
        downloadFile('nasost_stedsnavn.json', JSON.stringify(state.places, null, 2), 'application/json');
      };
      b.querySelector('#pl-exp-gpx').onclick = () => {
        const wpts = state.places.map((p) =>
          `  <wpt lat="${p.lat}" lon="${p.lon}"><name>${String(p.name).replace(/[<>&]/g, '')}</name></wpt>`
        ).join('\n');
        const gpx = `<?xml version="1.0" encoding="UTF-8"?>\n<gpx version="1.1" creator="NasOst">\n${wpts}\n</gpx>`;
        downloadFile('nasost_stedsnavn.gpx', gpx, 'application/gpx+xml');
      };
      b.querySelector('#pl-dedup').onclick = () => {
        const seen = new Set();
        const before = state.places.length;
        state.places = state.places.filter((p) => {
          const key = (p.name || '').trim().toLowerCase();
          if (seen.has(key)) return false;
          seen.add(key);
          return true;
        });
        savePlaces();
        renderPlaces();
        renderEditor(b);
        alert(`Fjernet ${before - state.places.length} duplikater (${state.places.length} gjenstår).`);
      };
      b.querySelector('#pl-add').onclick = () => {
        const name = prompt('Navn på nytt stedsnavn i kartsenter:');
        if (!name || !name.trim()) return;
        const c = map.getCenter();
        state.places.unshift({
          id: 'usr_' + Date.now(),
          name: name.trim(),
          lat: Number(c.lat.toFixed(6)),
          lon: Number(c.lng.toFixed(6)),
          source: 'egendefinert'
        });
        savePlaces();
        renderPlaces();
        renderEditor(b);
      };
      b.querySelector('#pl-reload').onclick = async () => {
        const res = await fetch('./data/nasost_stedsnavn.json?t=' + Date.now());
        if (res.ok) {
          state.places = await res.json();
          savePlaces();
          renderPlaces();
          renderEditor(b);
        }
      };
      b.querySelector('#pl-list').onclick = (e) => {
        const btn = e.target.closest('button[data-act]');
        if (!btn) return;
        const id = btn.dataset.id;
        const act = btn.dataset.act;
        const idx = state.places.findIndex((x) => x.id === id);
        if (idx === -1) return;
        const item = state.places[idx];
        if (act === 'go') {
          state.followGps = false;
          map.setView([item.lat, item.lon], 16);
          closeSheet();
        } else if (act === 'ren') {
          const nn = prompt('Endre navn:', item.name);
          if (nn && nn.trim()) {
            item.name = nn.trim();
            savePlaces();
            renderPlaces();
            renderEditor(b);
          }
        } else if (act === 'del') {
          state.places.splice(idx, 1);
          savePlaces();
          renderPlaces();
          renderEditor(b);
        }
      };
    });
  }
  window.__openPlacesEditor = (q) => openPlacesEditor(q || '');

  document.getElementById('search-btn').onclick = () => {
    openSheet('Søk sted', `
      <div style="display:flex;gap:8px;">
        <input id="q-in" class="input" placeholder="F.eks. Drangedal eller Nås">
        <button id="q-go" class="btn">Søk</button>
      </div>
      <div id="q-res" style="display:flex;flex-direction:column;gap:6px;"></div>
    `, (b) => {
      b.querySelector('#q-go').onclick = async () => {
        const q = b.querySelector('#q-in').value.trim();
        if (!q) return;
        const r = await fetch(`https://ws.geonorge.no/stedsnavn/v1/navn?sok=${encodeURIComponent(q)}&treffPerSide=8&utkoordsys=4326`);
        const d = await r.json();
        const resEl = b.querySelector('#q-res');
        resEl.innerHTML = (d.navn || []).map((n) => {
          const pt = n.representasjonspunkt;
          const name = n.stedsnavn?.[0]?.skrivemåte || q;
          return `<div class="list-item" style="cursor:pointer;" onclick="window.__goPost(${pt.nord},${pt.øst || pt.ost})"><strong>${name}</strong><small>${n.navneobjekttype || ''}</small></div>`;
        }).join('') || '<p>Ingen treff.</p>';
      };
    });
  };
})();
