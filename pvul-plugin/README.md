# PVUL MULTI SOURCE

Single-install Lampa companion plugin for the LAMPAbyPVUL Android / Android TV build.

## Current release: 0.1.0 (foundation)

This first release adds a dedicated **PVUL Multi Source** section under Lampa Settings → Extensions. It provides language and preferred-quality settings, an optional provider-manifest field, and a clear integration status.

**Important:** this is a plugin foundation, not a streaming-source bundle. It does not currently scrape Kellerkino, Megakino, Kinokiste, einschalten.in, extract protected streams, or bypass DRM/paywalls. No source is represented as playable until an authorized adapter has been implemented and tested.

## Install

1. Open Lampa.
2. Go to **Einstellungen → Erweiterungen → Plugin hinzufügen**.
3. Add this URL:
   `https://smart222tech.github.io/LAMPAbyPVUL/pvul-plugin/pvul-multi-source.js`
4. Confirm installation and restart Lampa.
5. Open **Einstellungen → Erweiterungen → PVUL Multi Source**.

## APK

The Android app and this JavaScript plugin are separate deliverables:
- Plugin changes are delivered from GitHub Pages; once installed, the plugin can be updated at the same URL without reinstalling the APK.
- Changes to WebView/XWalk networking, native ad/tracker filtering, startup behavior, or Android permissions require a new APK.

## Native privacy filtering

A proper network filter must be implemented in the Android WebView and evaluated separately for Crosswalk. A JavaScript plugin cannot reliably block all subresource requests. The plugin intentionally does not claim that ad blocking is active.

## Development

- Plugin source: `pvul-plugin/pvul-multi-source.js`
- Hosted URL: `https://smart222tech.github.io/LAMPAbyPVUL/pvul-plugin/pvul-multi-source.js`
