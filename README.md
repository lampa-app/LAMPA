# LAMPAbyPVUL — PVUL CINEMA

PVUL companion plugin and official video-provider directory for the LAMPA Android / Android TV client.

## Current release

**PVUL Multi Source 0.3.1**

- Loads the HTTPS manifest automatically.
- Validates the `pvul.providers.v1` schema and HTTPS destinations.
- Caches the last valid manifest for offline fallback.
- Adds provider buttons to Lampa Settings → PVUL Multi Source.
- Opens official provider portals using the Android bridge.
- Does not execute third-party JavaScript modules or scrape protected streaming sites.

## Install

1. Open Lampa → Einstellungen → Erweiterungen → Plugin hinzufügen.
2. Add:
   `https://smart222tech.github.io/LAMPAbyPVUL/pvul-plugin/pvul-multi-source.js`
3. Restart Lampa.
4. Open Einstellungen → PVUL Multi Source.
5. The provider manifest is loaded automatically.

## Hosted files

- Plugin: https://smart222tech.github.io/LAMPAbyPVUL/pvul-plugin/pvul-multi-source.js
- Manifest: https://smart222tech.github.io/LAMPAbyPVUL/pvul-providers.json
- Schema: https://smart222tech.github.io/LAMPAbyPVUL/pvul-providers.schema.json
- Provider catalog: https://smart222tech.github.io/LAMPAbyPVUL/providers.html
- Online Hub: https://smart222tech.github.io/LAMPAbyPVUL/hub.html

## Provider scope

The directory currently links to official ARD, ZDF, ARTE, 3sat, KiKA, YouTube and Internet Archive pages. Availability and playback are controlled by each provider. A portal link is not a claim that embedded playback inside Lampa is supported.

## Android app vs plugin

The JavaScript plugin and Android APK are separate deliverables. These provider directory changes are published through GitHub Pages; Android bridge changes would require a new APK.
