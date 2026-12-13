/*
 * PVUL MULTI SOURCE — Lampa companion plugin
 * Version: 0.1.0
 * Purpose: a safe, single-entry settings hub for approved provider integrations.
 *
 * This plugin does NOT scrape third-party websites, extract protected streams,
 * bypass DRM/paywalls, or claim that a provider is playable when no authorized
 * playback adapter has been implemented.
 */
(function () {
    'use strict';

    var PLUGIN_ID = 'pvul_multi_source';
    var VERSION = '0.1.0';

    if (window.pvul_multi_source_ready) return;
    window.pvul_multi_source_ready = true;

    function notify(message) {
        if (window.Lampa && Lampa.Noty && typeof Lampa.Noty.show === 'function') {
            Lampa.Noty.show(message);
        }
    }

    function addParam(component, name, type, title, description, defaultValue, values) {
        var param = {
            component: component,
            param: {
                name: name,
                type: type,
                default: defaultValue
            },
            field: {
                name: title,
                description: description || ''
            }
        };
        if (values) param.param.values = values;
        Lampa.SettingsApi.addParam(param);
    }

    function init() {
        if (!window.Lampa || !Lampa.SettingsApi || !Lampa.Storage) return;

        Lampa.SettingsApi.addComponent({
            component: PLUGIN_ID,
            name: 'PVUL Multi Source',
            icon: '<svg width="44" height="44" viewBox="0 0 44 44" xmlns="http://www.w3.org/2000/svg"><rect x="3" y="3" width="38" height="38" rx="9" fill="#153d42"/><path d="M12 13h8c6 0 9 3 9 8s-3 8-9 8h-8V13zm7 11c2 0 3-1 3-3s-1-3-3-3h-2v6h2z" fill="#62d6c7"/><path d="M29 14h4v16h-4z" fill="#fff"/></svg>',
            after: 'plugins'
        });

        addParam(PLUGIN_ID, 'pvul_ms_info', 'static', 'PVUL MULTI SOURCE · ' + VERSION,
            'Zentrale Verwaltung für geprüfte und autorisierte Videoanbieter. Diese Version richtet die Plugin-Basis ein; sie enthält noch keine Film-Streams.', true);

        addParam(PLUGIN_ID, 'pvul_ms_status', 'static', 'Integrationsstatus',
            'Katalog-Metadaten: über Lampa/TMDB. Provider-Adapter: noch nicht verbunden. Wiedergabe: nur über künftig integrierte, autorisierte Anbieter.', true);

        addParam(PLUGIN_ID, 'pvul_ms_language', 'select', 'Sprache',
            'Sprache der PVUL-Erweiterung.', 'de', {
                de: 'Deutsch',
                en: 'English',
                ru: 'Русский',
                uk: 'Українська'
            });

        addParam(PLUGIN_ID, 'pvul_ms_quality', 'select', 'Bevorzugte Qualität',
            'Wird von kompatiblen Anbietern verwendet, sobald ein autorisierter Adapter vorhanden ist.', 'auto', {
                auto: 'Automatisch',
                '1080': '1080p',
                '720': '720p',
                '480': '480p'
            });

        addParam(PLUGIN_ID, 'pvul_ms_manifest', 'input', 'Provider-Manifest (optional)',
            'HTTPS-Adresse eines eigenen Provider-Manifests. Nur Anbieter verwenden, für die eine ausdrückliche Wiedergabeberechtigung besteht.', '');

        addParam(PLUGIN_ID, 'pvul_ms_external', 'trigger', 'Offizielle Anbieter-Webseiten erlauben',
            'Erlaubt künftig das Öffnen offizieller Anbieter-Webseiten aus der Quellenübersicht. Aktiviert keine Extraktion von Streams.', false);

        addParam(PLUGIN_ID, 'pvul_ms_privacy_note', 'static', 'Werbe- und Tracking-Schutz',
            'Ein zuverlässiger netzwerkweiter Filter gehört in die Android-App (WebView/XWalk). Ein Lampa-JavaScript-Plugin allein kann nicht alle Netzwerk-Anfragen blockieren. Der native Schutz wird separat in der APK umgesetzt.', true);

        if (window.console && console.info) {
            console.info('[PVUL Multi Source] initialized v' + VERSION);
        }
        notify('PVUL Multi Source wurde geladen');
    }

    function start() {
        if (!window.Lampa || !Lampa.Listener) return;
        if (window.appready) init();
        else Lampa.Listener.follow('app', function (event) {
            if (event && event.type === 'ready') init();
        });
    }

    start();
})();
