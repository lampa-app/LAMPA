# PVUL MULTI SOURCE 0.3.1

Single-install Lampa companion plugin for the LAMPAbyPVUL Android / Android TV build.

## Features
- Loads the default HTTPS provider manifest automatically.
- Validates the `pvul.providers.v1` schema and HTTPS destinations.
- Caches the last valid manifest for offline fallback.
- Adds one settings action per enabled provider.
- Opens official provider portals through the AndroidJS browser bridge.
- Provides buttons for the provider directory, PVUL Online Hub and manifest refresh.

## Install
1. Open Lampa → Einstellungen → Erweiterungen → Plugin hinzufügen.
2. Add `https://smart222tech.github.io/LAMPAbyPVUL/pvul-plugin/pvul-multi-source.js`.
3. Confirm and restart Lampa.
4. Open Einstellungen → PVUL Multi Source. The provider list loads automatically.

## Hosted resources
- Manifest: https://smart222tech.github.io/LAMPAbyPVUL/pvul-providers.json
- Directory: https://smart222tech.github.io/LAMPAbyPVUL/providers.html
- Hub: https://smart222tech.github.io/LAMPAbyPVUL/hub.html

## Scope and limitations
This version links to official ARD, ZDF, ARTE, 3sat, KiKA, YouTube and Internet Archive portals. The providers control availability, regional rights, authentication and playback. A portal link is not a claim of native embedded playback in Lampa.

The plugin does not scrape protected streaming websites, extract protected streams, bypass DRM/paywalls, or automatically execute unreviewed third-party JavaScript modules.

The plugin and Android APK are separate deliverables. These changes publish through GitHub Pages; native Android bridge changes require a new APK.
