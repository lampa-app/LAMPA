/*
 * PVUL MULTI SOURCE — compatibility hotfix
 * Version: 0.1.2
 * Settings API uses only standard Lampa controls: trigger, select, input.
 */
(function () {
    'use strict';

    var ID = 'pvul_multi_source';
    var VERSION = '0.1.2';
    var registered = false;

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

    function addParam(name, type, title, description, defaultValue, values) {
        var param = {
            component: ID,
            param: { name: name, type: type, default: defaultValue },
            field: { name: title, description: description || '' }
        };
        if (type === 'input') param.param.values = '';
        if (values) param.param.values = values;
        Lampa.SettingsApi.addParam(param);
    }

    function init() {
        if (registered) return;
        if (!window.Lampa || !Lampa.SettingsApi || !Lampa.Storage) {
            log('required Lampa APIs are unavailable');
            return;
        }

        try {
            Lampa.SettingsApi.addComponent({
                component: ID,
                name: 'PVUL Multi Source',
                icon: '<svg width="44" height="44" viewBox="0 0 44 44" xmlns="http://www.w3.org/2000/svg"><rect x="3" y="3" width="38" height="38" rx="9" fill="#153d42"/><path d="M12 13h8c6 0 9 3 9 8s-3 8-9 8h-8V13zm7 11c2 0 3-1 3-3s-1-3-3-3h-2v6h2z" fill="#62d6c7"/><path d="M29 14h4v16h-4z" fill="#fff"/></svg>',
                after: 'plugins'
            });

            addParam('pvul_ms_language', 'select', 'Sprache / Язык',
                'Sprache der PVUL-Erweiterung.', 'de', {
                    de: 'Deutsch', en: 'English', ru: 'Русский', uk: 'Українська'
                });

            addParam('pvul_ms_quality', 'select', 'Bevorzugte Qualität',
                'Wird von kompatiblen Anbietern verwendet.', 'auto', {
                    auto: 'Automatisch', '1080': '1080p', '720': '720p', '480': '480p'
                });

            addParam('pvul_ms_manifest', 'input', 'Provider-Manifest (optional)',
                'HTTPS-Adresse eines eigenen, autorisierten Provider-Manifests.', '');

            addParam('pvul_ms_external', 'trigger', 'Offizielle Anbieter-Webseiten erlauben',
                'Erlaubt künftig das Öffnen offizieller Anbieter-Webseiten. Aktiviert keine Stream-Extraktion.', false);

            addParam('pvul_ms_notice', 'trigger', 'Kompatibilitätsmodus aktiv',
                'PVUL Multi Source ' + VERSION + ' verwendet nur Standard-Einstellungen der Lampa-API. Noch keine Videoquellen verbunden.', true);

            registered = true;
            window.pvul_multi_source_ready = true;
            log('initialized ' + VERSION);
            notify('PVUL Multi Source ' + VERSION + ' geladen');
        } catch (e) {
            log('initialization error', e);
            notify('PVUL Multi Source: Fehler beim Initialisieren — siehe Plugin-Update');
        }
    }

    function start() {
        if (!window.Lampa || !Lampa.Listener) {
            log('waiting for Lampa API');
            return;
        }
        if (window.appready) init();
        else Lampa.Listener.follow('app', function (event) {
            if (event && event.type === 'ready') init();
        });
    }

    start();
})();
