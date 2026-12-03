(function () {
    'use strict';

    // Initialize the map centered on Nairobi, Kenya
    const NAIROBI = [-1.2921, 36.8219];
    const map = L.map('map').setView(NAIROBI, 12);

    // Add OpenStreetMap tile layer to the map
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);

    // Add a scale control to the map
    const layer = L.layerGroup().addTo(map);
    const incidentLayer = L.layerGroup().addTo(map);

    // Object to keep track of markers by their resource ID
    const markersById = {};

    // Variables to store the user's position and marker
    let userPos = null;
    let userMarker = null;

    // Utility functions for DOM manipulation and string escaping
    const el = (id) => document.getElementById(id);

    // Escape HTML special characters to prevent XSS attacks when injecting user-provided content into the DOM
    const esc = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, (c) =>
        ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));

    // Map resource status to Bootstrap badge classes for styling
    const badgeClass = (status) => ({OPEN: 'success', FULL: 'warning', CLOSED: 'secondary'}[status] || 'secondary');

    // Validate phone numbers using a regular expression that allows digits, spaces, parentheses, plus signs, and hyphens, with a length between 7 and 20 characters
    const phoneOk = (p) => /^[0-9+()\s-]{7,20}$/.test(p || '');

    // Function to load resources from the API based on filters and user location
    async function load() {
        const p = new URLSearchParams();

        // Add filter parameters to the request if they are set
        if (el('typeFilter').value) p.set('type', el('typeFilter').value);
        if (el('emergencyFilter').value) p.set('emergency', el('emergencyFilter').value);

        // If the user's position is known, include it in the request parameters
        if (userPos) {
            p.set('lat', userPos.lat);
            p.set('lng', userPos.lng);
            if (el('radiusFilter').value) p.set('radiusKm', el('radiusFilter').value);
        }
        el('status').textContent = 'Loading resources...';
        try {
            const res = await fetch('/api/resources?' + p.toString());
            if (!res.ok) throw new Error('HTTP ' + res.status);
            render(await res.json());
        } catch (e) {
            el('status').textContent = 'Could not load resources. Check your connection and try again.';
        }
    }

    // Function to load alerts from the API and display them in the alert banner
    async function loadAlerts() {
        const box = el('alertBanner');
        if (!box) return;
        box.innerHTML = '';
        try {
            const res = await fetch('/api/alerts');
            if (!res.ok) return;
            const items = await res.json();

            // Map alert severity levels to Bootstrap alert classes for styling
            const cls = {INFO: 'info', WARNING: 'warning', CRITICAL: 'danger'};
            items.forEach((a) => {
                const div = document.createElement('div');
                div.className = 'alert alert-' + (cls[a.severity] || 'info') + ' mb-2';
                div.setAttribute('role', 'alert');
                div.innerHTML = '<strong>' + esc(a.severityLabel) + ': ' + esc(a.title) + '</strong> (' + esc(a.area) + ')' +
                    '<br>' + esc(a.message) +
                    '<br><small>Valid until ' + esc(a.expiresAt) + '</small>';
                box.appendChild(div);
            });
        } catch (e) { /* the map still works without alerts */ }
    }

    // Function to load incidents from the API and display them on the map as circle markers
    async function loadIncidents() {
        incidentLayer.clearLayers();
        if (!el('showIncidents').checked) return;
        try {
            const res = await fetch('/api/incidents');
            if (!res.ok) return;
            const items = await res.json();
            items.forEach((i) => {
                L.circleMarker([i.latitude, i.longitude],
                    {radius: 8, color: '#dc3545', fillColor: '#dc3545', fillOpacity: 0.7})
                    .addTo(incidentLayer)
                    .bindPopup('<strong>' + esc(i.typeLabel) + '</strong><br>' + esc(i.description) +
                        '<br>Area: ' + esc(i.area) +
                        '<br><small class="text-muted">Verified report from ' + esc(i.reportedAt) + '</small>');
            });
        } catch (e) { /* the map still works without incidents */ }
    }

    // Function to generate the HTML content for a resource's popup on the map
    function popupHtml(r) {
        let html = '<strong>' + esc(r.name) + '</strong><br>' +
            esc(r.typeLabel) + ' &middot; <span class="fw-semibold">' + esc(r.statusLabel) + '</span><br>' +
            'Area: ' + esc(r.area) + '<br>';
        if (r.capacity != null) html += 'Capacity: ' + esc(r.capacity) + '<br>';
        if (r.distanceKm != null) html += 'Distance: ' + esc(r.distanceKm) + ' km<br>';
        if (phoneOk(r.phone)) html += 'Call: <a href="tel:' + esc(r.phone.replace(/\s/g, '')) + '">' + esc(r.phone) + '</a><br>';
        if (r.description) html += esc(r.description) + '<br>';
        html += '<small class="text-muted">Updated ' + esc(r.lastUpdated) + ' by ' + esc(r.lastUpdatedBy) + '</small><br>';
        html += '<a href="https://www.google.com/maps/dir/?api=1&destination=' + r.latitude + ',' + r.longitude +
            '" target="_blank" rel="noopener">Directions</a>';
        return html;
    }

    // Function to render the list of resources and their corresponding markers on the map
    function render(items) {
        layer.clearLayers();
        Object.keys(markersById).forEach((k) => delete markersById[k]);
        const list = el('resultList');
        list.innerHTML = '';

        // Update the status message based on the number of resources found and whether the user's location is known
        if (items.length === 0) {
            el('status').textContent = 'No matching resources found. Try a wider distance or fewer filters.';
        } else {
            el('status').textContent = items.length + ' resource(s) found' + (userPos ? ', nearest first.' : '.');
        }

        const bounds = [];
        items.forEach((r) => {

            // Create a marker for each resource and add it to the map layer
            const marker = L.marker([r.latitude, r.longitude]).addTo(layer);
            marker.bindPopup(popupHtml(r));
            markersById[r.id] = marker;
            bounds.push([r.latitude, r.longitude]);

            // Create a clickable list item for each resource in the result list
            const a = document.createElement('a');
            a.href = '#';
            a.className = 'list-group-item list-group-item-action';
            a.innerHTML =
                '<div class="d-flex justify-content-between align-items-start">' +
                '<strong>' + esc(r.name) + '</strong>' +
                '<span class="badge text-bg-' + badgeClass(r.status) + '">' + esc(r.statusLabel) + '</span></div>' +
                '<div class="small text-muted">' + esc(r.typeLabel) + ' &middot; ' + esc(r.area) +
                (r.distanceKm != null ? ' &middot; ' + esc(r.distanceKm) + ' km' : '') + '</div>' +
                '<div class="small text-muted">Updated ' + esc(r.lastUpdated) + '</div>';

            // Add a click event listener to the list item that centers the map on the resource's location and opens its popup
            a.addEventListener('click', (ev) => {
                ev.preventDefault();
                map.setView([r.latitude, r.longitude], 16);
                marker.openPopup();
            });
            list.appendChild(a);
        });

        // If the user's position is known, add it to the bounds and fit the map view to include all markers and the user's location
        if (userPos) bounds.push([userPos.lat, userPos.lng]);
        if (bounds.length > 0) map.fitBounds(bounds, {padding: [40, 40], maxZoom: 16});
    }

    // Function to get the user's current location using the Geolocation API and display it on the map
    function useMyLocation() {
        if (!navigator.geolocation) {
            el('status').textContent = 'Your browser does not support location.';
            return;
        }
        el('status').textContent = 'Getting your location...';
        navigator.geolocation.getCurrentPosition((pos) => {
            userPos = {lat: pos.coords.latitude, lng: pos.coords.longitude};

            // If a user marker already exists, remove it from the map before adding a new one
            if (userMarker) map.removeLayer(userMarker);
            userMarker = L.circleMarker([userPos.lat, userPos.lng],
                {radius: 9, color: '#0d6efd', fillColor: '#0d6efd', fillOpacity: 0.8})
                .addTo(map).bindTooltip('You are here');
            el('clearLocationBtn').classList.remove('d-none');
            load();
        }, () => {
            el('status').textContent = 'Could not get your location. Allow location access, or just use the filters.';
        }, {enableHighAccuracy: true, timeout: 10000});
    }

    // Function to clear the user's location and remove the user marker from the map
    function clearLocation() {
        userPos = null;
        if (userMarker) { map.removeLayer(userMarker); userMarker = null; }
        el('clearLocationBtn').classList.add('d-none');
        load();
    }

    // Attach event listeners to buttons and filters for user interactions
    el('applyBtn').addEventListener('click', load);
    el('locateBtn').addEventListener('click', useMyLocation);
    el('clearLocationBtn').addEventListener('click', clearLocation);
    el('typeFilter').addEventListener('change', load);
    el('emergencyFilter').addEventListener('change', load);
    el('radiusFilter').addEventListener('change', () => { if (userPos) load(); });
    el('showIncidents').addEventListener('change', loadIncidents);

    load();
    loadIncidents();
    loadAlerts();
})();