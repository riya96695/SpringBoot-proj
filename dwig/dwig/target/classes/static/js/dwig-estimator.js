(function () {
    "use strict";

    const mapEl = document.getElementById("roofMap");
    if (!mapEl || typeof L === "undefined") {
        return;
    }

    const EARTH_RADIUS_M = 6378137.0;
    const vertices = [];
    const vertexMarkers = [];
    let roofPolygon = null;

    const map = L.map("roofMap", {
        center: [12.9716, 77.5946],
        zoom: 18
    });

    const satelliteLayer = L.tileLayer(
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
        {
            maxZoom: 20,
            attribution: "Tiles &copy; Esri"
        }
    );

    const osmLayer = L.tileLayer(
        "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 20,
            attribution: "&copy; OpenStreetMap contributors"
        }
    );

    satelliteLayer.addTo(map);
    L.control.layers(
        { "Satellite View": satelliteLayer, "Street Map": osmLayer },
        null,
        { position: "topright" }
    ).addTo(map);

    const liveAreaLabel = document.getElementById("liveAreaLabel");
    const vertexCountLabel = document.getElementById("vertexCountLabel");
    const manualAreaInput = document.getElementById("manualAreaSqM");
    const shadingSlider = document.getElementById("shadingSlider");
    const shadingValueLabel = document.getElementById("shadingValueLabel");
    const errorBox = document.getElementById("estimatorError");

    function computeGeodesicAreaSqM(pts) {
        if (pts.length < 3) {
            return 0.0;
        }
        let sum = 0.0;
        for (let i = 0; i < pts.length; i++) {
            const c = pts[i];
            const n = pts[(i + 1) % pts.length];
            const lon1 = (c.lng * Math.PI) / 180;
            const lat1 = (c.lat * Math.PI) / 180;
            const lon2 = (n.lng * Math.PI) / 180;
            const lat2 = (n.lat * Math.PI) / 180;
            sum += (lon2 - lon1) * (2.0 + Math.sin(lat1) + Math.sin(lat2));
        }
        return Math.abs((sum * EARTH_RADIUS_M * EARTH_RADIUS_M) / 2.0);
    }

    function redrawPolygon() {
        if (roofPolygon) {
            map.removeLayer(roofPolygon);
            roofPolygon = null;
        }
        if (vertices.length >= 2) {
            roofPolygon = L.polygon(
                vertices.map(v => [v.lat, v.lng]),
                {
                    color: "#f59e0b",
                    weight: 3,
                    fillColor: "#fbbf24",
                    fillOpacity: 0.35
                }
            ).addTo(map);
        }
        vertexCountLabel.textContent = String(vertices.length);
        liveAreaLabel.textContent = computeGeodesicAreaSqM(vertices).toFixed(2);
    }

    function addVertex(lat, lng) {
        const pt = { lat: Number(lat.toFixed(6)), lng: Number(lng.toFixed(6)) };
        vertices.push(pt);

        const marker = L.circleMarker([pt.lat, pt.lng], {
            radius: 6,
            color: "#0f172a",
            weight: 2,
            fillColor: "#f59e0b",
            fillOpacity: 1
        }).addTo(map);
        vertexMarkers.push(marker);
        redrawPolygon();
    }

    function clearPolygon() {
        vertices.length = 0;
        while (vertexMarkers.length > 0) {
            map.removeLayer(vertexMarkers.pop());
        }
        redrawPolygon();
    }

    map.on("click", function (ev) {
        hideError();
        addVertex(ev.latlng.lat, ev.latlng.lng);
    });

    document.getElementById("btnUndoVertex").addEventListener("click", function () {
        if (vertices.length > 0) {
            vertices.pop();
            const m = vertexMarkers.pop();
            if (m) {
                map.removeLayer(m);
            }
            redrawPolygon();
        }
    });

    document.getElementById("btnClearPolygon").addEventListener("click", function () {
        clearPolygon();
        hideError();
    });

    document.getElementById("btnSampleRoof").addEventListener("click", function () {
        hideError();
        clearPolygon();
        const c = map.getCenter();
        const dLat = 0.00010;
        const dLng = 0.00014;
        addVertex(c.lat - dLat, c.lng - dLng);
        addVertex(c.lat - dLat, c.lng + dLng);
        addVertex(c.lat + dLat, c.lng + dLng);
        addVertex(c.lat + dLat, c.lng - dLng);
        if (roofPolygon) {
            map.fitBounds(roofPolygon.getBounds(), { padding: [40, 40], maxZoom: 19 });
        }
    });

    document.getElementById("cityPreset").addEventListener("change", function (ev) {
        const parts = ev.target.value.split(",").map(Number);
        if (parts.length === 2) {
            map.setView([parts[0], parts[1]], 18);
        }
    });

    document.getElementById("btnLocateMe").addEventListener("click", function () {
        if (!navigator.geolocation) {
            showError("Browser geolocation is not available.");
            return;
        }
        navigator.geolocation.getCurrentPosition(
            pos => map.setView([pos.coords.latitude, pos.coords.longitude], 19),
            () => showError("Unable to access GPS location. Use the city dropdown or click the map.")
        );
    });

    shadingSlider.addEventListener("input", function () {
        shadingValueLabel.textContent = Number(shadingSlider.value).toFixed(2);
    });

    function showError(msg) {
        errorBox.textContent = msg;
        errorBox.classList.remove("hidden");
    }

    function hideError() {
        errorBox.textContent = "";
        errorBox.classList.add("hidden");
    }

    function fmtInt(val) {
        return Math.round(Number(val || 0)).toLocaleString("en-IN");
    }

    function renderEstimate(data) {
        document.getElementById("resultsEmptyState").classList.add("hidden");
        document.getElementById("resultsContent").classList.remove("hidden");

        document.getElementById("resEstimateCode").textContent = data.estimateCode;
        document.getElementById("resCapacityKw").textContent = Number(data.systemCapacityKw).toFixed(2);
        document.getElementById("resPanelCount").textContent = data.panelCount;
        document.getElementById("resAnnualSavings").textContent = fmtInt(data.estimatedAnnualSavings);
        document.getElementById("resMonthlySavings").textContent = fmtInt(data.estimatedMonthlySavings);
        document.getElementById("resInstallCost").textContent = fmtInt(data.estimatedInstallationCost);
        document.getElementById("resPaybackYears").textContent = Number(data.paybackYears).toFixed(1);
        document.getElementById("resAnnualKwh").textContent = fmtInt(data.estimatedAnnualKwh);
        document.getElementById("resCo2Offset").textContent = fmtInt(data.co2OffsetKgPerYear);

        document.getElementById("resRoofArea").textContent = data.roofAreaSqM + " m²";
        document.getElementById("resUsableArea").textContent = data.usableAreaSqM + " m²";
        document.getElementById("resMonthlyKwh").textContent = fmtInt(data.estimatedMonthlyKwh) + " kWh";
        document.getElementById("resPricingRule").textContent = data.pricingRuleName;

        document.getElementById("ctaEstimateCode").textContent = data.estimateCode;
        document.getElementById("btnBookSiteSurvey").href =
            "/enquiry?estimateCode=" + encodeURIComponent(data.estimateCode);
    }

    document.getElementById("btnCalculateEstimate").addEventListener("click", async function () {
        hideError();
        const manualArea = manualAreaInput.value ? Number(manualAreaInput.value) : null;
        if (vertices.length < 3 && !manualArea) {
            showError("Click at least 3 rooftop corners on the map, or enter a roof area in m².");
            return;
        }

        const payload = {
            polygonPoints: vertices.length >= 3 ? vertices : null,
            manualAreaSqM: vertices.length >= 3 ? null : manualArea,
            roofType: document.getElementById("roofTypeSelect").value,
            shadingFactor: Number(shadingSlider.value),
            region: document.getElementById("regionSelect").value
        };

        const headers = { "Content-Type": "application/json" };
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
        if (csrfToken && csrfHeader) {
            headers[csrfHeader] = csrfToken;
        }

        try {
            const resp = await fetch("/api/estimates", {
                method: "POST",
                headers: headers,
                body: JSON.stringify(payload)
            });
            const body = await resp.json();
            if (!resp.ok) {
                showError(body.message || "Could not calculate solar estimate.");
                return;
            }
            renderEstimate(body);
        } catch (err) {
            showError("Network error while calculating estimate. Please try again.");
        }
    });

    if (window.__PRELOADED_ESTIMATE__ && window.__PRELOADED_ESTIMATE__.polygonGeoJson) {
        try {
            const parsed = JSON.parse(window.__PRELOADED_ESTIMATE__.polygonGeoJson);
            const ring = parsed?.coordinates?.[0] || [];
            if (ring.length >= 4) {
                for (let i = 0; i < ring.length - 1; i++) {
                    addVertex(ring[i][1], ring[i][0]);
                }
                if (roofPolygon) {
                    map.fitBounds(roofPolygon.getBounds(), { padding: [40, 40], maxZoom: 19 });
                }
            }
        } catch (e) {
            // ignore malformed preloaded GeoJSON
        }
    }
})();
