/*
 * PVUL MULTI SOURCE
 * Version: 0.2.0
 * Loads and validates the hosted PVUL provider manifest.
 * This catalog bootstrap does not scrape websites or extract streams.
 */
(function () {
    'use strict';

    var ID = 'pvul_multi_source';
    var VERSION = '0.2.0';
    var GUARD = 'pvul_multi_source_loaded';
    var DEFAULT_MANIFEST = 'https://smart222tech.github.io/LAMPAbyPVUL/pvul-providers.json';
    var CACHE_KEY = 'pvul_ms_manifest_cache';

    if (window[GUARD]) return;
    window[GUARD] = true;

    function log(message, error) {
        try { console.log('[PVUL Multi Source] ' + message, error || ''); } catch (e) {}
    }

    function notify(message) {
        try {
            if (window.Lampa && Lampa.Noty && typeof Lampa.Noty.show === 'function') {
                Lampa.Noty.show(message);
            }
        } catch (e) { log('notification failed', e); }
    }

    function addParam(name, type, title, description, defaultValue, values, placeholder) {
        var param = {
            component: ID,
            param: { name: name, type: type, default: defaultValue },
            field: { name: title, description: description || '' }
        };
        if (type === 'select') param.param.values = values || {};
        if (type === 'input') param.param.values = '';
        if (type === 'input' && placeholder) param.param.placeholder = placeholder;
        Lampa.SettingsApi.addParam(param);
    }

    function getManifestUrl() {
        var value = '';
        try { value = Lampa.Storage.get('pvul_ms_manifest') || ''; } catch (e) {}
        value = String(value).trim();
        return value || DEFAULT_MANIFEST;
    }

    function validateManifest(data) {
        if (!data || typeof data !== 'object' || Array.isArray(data)) {
            throw new Error('Manifest ist kein JSON-Objekt');
        }
        if (data.schema !== 'pvul.providers.v1') {
            throw new Error('Unbekanntes Manifest-Schema (erwartet pvul.providers.v1)');
        }
        if (!Array.isArray(data.providers)) {
            throw new Error('Manifest enthält kein providers-Array');
        }
        var ids = {};
        data.providers.forEach(function (provider, index) {
            if (!provider || typeof provider !== 'object') {
                throw new Error('Ungültiger Provider-Eintrag #' + (index + 1));
            }
            if (!/^[a-z0-9][a-z0-9._-]{1,63}$/.test(String(provider.id || ''))) {
                throw new Error('Ungültige Provider-ID #' + (index + 1));
            }
            if (ids[provider.id]) throw new Error('Doppelte Provider-ID: ' + provider.id);
            ids[provider.id] = true;
            if (!provider.name || typeof provider.name !== 'string') {
                throw new Error('Provider-Name fehlt: ' + provider.id);
            }
            if (provider.enabled !== false && (!provider.type || typeof provider.type !== 'string')) {
                throw new Error('Provider-Typ fehlt: ' + provider.id);
            }
            if (provider.url && !/^https:\/\//i.test(provider.url)) {
                throw new Error('Nur HTTPS-Provider-URLs sind erlaubt: ' + provider.id);
            }
        });
        return data;
    }

    function loadManifest() {
        var url = getManifestUrl();
        if (!/^https:\/\//i.test(url)) {
            notify('PVUL: Manifest muss eine HTTPS-Adresse sein');
            return Promise.reject(new Error('HTTPS required'));
        }
        if (typeof window.fetch !== 'function') {
            notify('PVUL: Dieser WebView unterstützt den Manifest-Loader nicht');
            return Promise.reject(new Error('fetch unavailable'));
        }

        return window.fetch(url, { method: 'GET', cache: 'no-store' })
            .then(function (response) {
                if (!response.ok) throw new Error('HTTP ' + response.status);
                return response.json();
            })
            .then(function (json) {
                var manifest = validateManifest(json);
                try {
                    Lampa.Storage.set(CACHE_KEY, manifest);
                    Lampa.Storage.set('pvul_ms_manifest_last_ok', Date.now());
                } catch (e) { log('cache write failed', e); }
                window.pvul_multi_source_manifest = manifest;
                window.pvul_multi_source_providers = manifest.providers;
                log('manifest loaded; providers=' + manifest.providers.length);
                notify('PVUL Multi Source: Katalog geladen (' + manifest.providers.length + ')');
                return manifest;
            })
            .catch(function (error) {
                log('manifest load failed', error);
                notify('PVUL Multi Source: Manifest konnte nicht geladen werden');
                throw error;
            });
    }

    function init() {
        if (window[ID + '_initialized']) return;
        if (!window.Lampa || !Lampa.SettingsApi || !Lampa.Storage) {
            log('required Lampa APIs are unavailable');
            return;
        }

        try {
            Lampa.SettingsApi.addComponent({
                component: ID,
                name: 'PVUL Multi Source',
                icon: '<svg width="44" height="44" viewBox="0 0 44 44" xmlns="http://www.w3.org/2000/svg"><rect x="3" y="3" width="38" height="38" rx="9" fill="#153d42"/><path d="M12 13h8c6 0 9 3 9 8s-3 8-9 8h-8V13zm7 11c2 0 3-1 3-3s-1-3-3-3h-2v6h2z" fill="#62d6c7"/><path d="M29 14h4v16h-4z" fill="#fff"/></svg>'
            });

            addParam('pvul_ms_language', 'select', 'Sprache / Язык',
                'Sprache der PVUL-Erweiterung.', 'de', {
                    de: 'Deutsch', en: 'English', ru: 'Русский', uk: 'Українська'
                });

            addParam('pvul_ms_quality', 'select', 'Bevorzugte Qualität',
                'Wird von kompatiblen Anbietern verwendet.', 'auto', {
                    auto: 'Automatisch', '1080': '1080p', '720': '720p', '480': '480p'
                });

            addParam('pvul_ms_manifest', 'input', 'Provider-Manifest URL (JSON)',
                'PVUL-Manifest im Format pvul.providers.v1. Standardmäßig wird der PVUL-Katalog geladen.',
                DEFAULT_MANIFEST, null, DEFAULT_MANIFEST);

            addParam('pvul_ms_reload', 'trigger', 'Provider-Katalog neu laden',
                'Lädt das konfigurierte HTTPS-Manifest erneut.', false);

            window[ID + '_initialized'] = true;
            window.pvul_multi_source_ready = true;
            window.pvul_multi_source_reload = loadManifest;
            log('initialized ' + VERSION);
            loadManifest().catch(function () {});
        } catch (error) {
            window[GUARD] = false;
            log('initialization error', error);
            notify('PVUL Multi Source: Initialisierungsfehler');
        }
    }

    function start() {
        var attempts = 0;
        function tryStart() {
            if (window[ID + '_initialized']) return;
            if (!window.Lampa || !Lampa.Listener || !Lampa.SettingsApi || !Lampa.Storage) {
                attempts++;
                if (attempts > 120) {
                    log('Lampa APIs unavailable after retries');
                    window[GUARD] = false;
                    return;
                }
                setTimeout(tryStart, 500);
                return;
            }
            if (window.appready) init();
            else Lampa.Listener.follow('app', function (event) {
                if (event && event.type === 'ready') init();
            });
        }
        tryStart();
    }

    start();
})();
