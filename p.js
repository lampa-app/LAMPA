/*
 * PVUL MULTI SOURCE
 * Version: 0.1.4
 * Settings shell + provider manifest configuration.
 * No website scraping or stream extraction is implemented in this build.
 */
(function () {
    'use strict';

    var ID = 'pvul_multi_source';
    var VERSION = '0.1.4';
    var GLOBAL_GUARD = 'pvul_multi_source_loaded';

    // Lampa may evaluate an installed extension more than once.
    // A window-level guard prevents duplicate SettingsApi registrations.
    if (window[GLOBAL_GUARD]) return;
    window[GLOBAL_GUARD] = true;

    function log(message, error) {
        if (window.console && console.log) console.log('[PVUL Multi Source] ' + message, error || '');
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
                'Wird nur von kompatiblen, angebundenen Anbietern verwendet.', 'auto', {
                    auto: 'Automatisch', '1080': '1080p', '720': '720p', '480': '480p'
                });

            addParam('pvul_ms_manifest', 'input', 'Provider-Manifest URL (JSON)',
                'Nur die HTTPS-Adresse einer PVUL-Manifestdatei im JSON-Format. Keine normale Film-Webseiten-Adresse eintragen. Der Manifest-Loader ist in dieser Version noch nicht aktiviert.',
                '', null, 'https://example.org/providers.json');

            addParam('pvul_ms_external', 'trigger', 'Offizielle Anbieter-Webseiten erlauben',
                'Erlaubt künftig das Öffnen offizieller Anbieter-Webseiten. Aktiviert keine Stream-Extraktion.', false);

            addParam('pvul_ms_notice', 'trigger', 'Kompatibilitätsmodus aktiv',
                'PVUL Multi Source ' + VERSION + ' ist geladen. Provider-Adapter und Videoquellen sind noch nicht verbunden.', true);

            window[ID + '_initialized'] = true;
            window.pvul_multi_source_ready = true;
            log('initialized ' + VERSION);
            notify('PVUL Multi Source ' + VERSION + ' geladen');
        } catch (e) {
            // Permit retry after a genuine initialization failure.
            window[GLOBAL_GUARD] = false;
            log('initialization error', e);
            notify('PVUL Multi Source: Fehler beim Initialisieren');
        }
    }

    function start() {
        var attempts = 0;

        function tryStart() {
            if (window[ID + '_initialized']) return;
            if (!window.Lampa || !Lampa.Listener || !Lampa.SettingsApi || !Lampa.Storage) {
                attempts++;
                if (attempts > 120) {
                    log('Lampa APIs not available after retries');
                    window[GLOBAL_GUARD] = false;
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
