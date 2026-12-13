/* PVUL MULTI SOURCE 0.3.0 — official provider portal directory; no scraping or third-party JS execution. */
(function () {
'use strict';
var ID='pvul_multi_source', GUARD='pvul_multi_source_loaded';
var DEFAULT_MANIFEST='https://smart222tech.github.io/LAMPAbyPVUL/pvul-providers.json';
var CATALOG_PAGE='https://smart222tech.github.io/LAMPAbyPVUL/providers.html';
var HUB_PAGE='https://smart222tech.github.io/LAMPAbyPVUL/hub.html';
var CACHE_KEY='pvul_ms_manifest_cache', registered={};

function log(message,error){try{console.log('[PVUL Multi Source 0.3.0] '+message,error||'');}catch(e){}}
function notify(message){try{if(window.Lampa&&Lampa.Noty&&typeof Lampa.Noty.show==='function')Lampa.Noty.show(message);}catch(e){log('notification failed',e);}}
function openExternal(url){
 if(!/^https:\/\//i.test(String(url||''))){notify('PVUL: Ungültige HTTPS-Adresse');return;}
 try{
  if(typeof AndroidJS!=='undefined'&&AndroidJS&&typeof AndroidJS.openBrowser==='function')AndroidJS.openBrowser(url);
  else if(typeof window.open==='function')window.open(url,'_blank');
  else notify('PVUL: Externer Browser ist nicht verfügbar');
 }catch(error){log('could not open provider',error);notify('PVUL: Anbieter konnte nicht geöffnet werden');}
}
function getManifestUrl(){var value='';try{value=Lampa.Storage.get('pvul_ms_manifest')||'';}catch(e){}return String(value).trim()||DEFAULT_MANIFEST;}
function validateManifest(data){
 if(!data||typeof data!=='object'||Array.isArray(data))throw new Error('Manifest ist kein JSON-Objekt');
 if(data.schema!=='pvul.providers.v1')throw new Error('Unbekanntes Manifest-Schema');
 if(!Array.isArray(data.providers))throw new Error('providers-Array fehlt');
 var ids={};
 data.providers.forEach(function(p,index){
  if(!p||typeof p!=='object')throw new Error('Ungültiger Eintrag #'+(index+1));
  if(!/^[a-z0-9][a-z0-9._-]{1,63}$/.test(String(p.id||'')))throw new Error('Ungültige Provider-ID #'+(index+1));
  if(ids[p.id])throw new Error('Doppelte Provider-ID: '+p.id);ids[p.id]=true;
  if(!p.name||typeof p.name!=='string')throw new Error('Provider-Name fehlt: '+p.id);
  if(p.enabled!==false&&(!p.type||typeof p.type!=='string'))throw new Error('Provider-Typ fehlt: '+p.id);
  if(p.enabled!==false&&(!p.url||!/^https:\/\//i.test(p.url)))throw new Error('Nur HTTPS-Ziele sind erlaubt: '+p.id);
  if(p.type&&p.type!=='web')throw new Error('Nicht unterstützter Provider-Typ: '+p.type);
 });
 return data;
}
function addProviderButton(p){
 if(!p||p.enabled===false||registered[p.id])return;registered[p.id]=true;
 try{
  Lampa.SettingsApi.addParam({
   component:ID,param:{name:'pvul_ms_open_'+p.id,type:'button'},
   field:{name:p.name,description:p.description||'Offizielles Anbieterportal öffnen'},
   onRender:function(item){item.on('hover:enter click',function(){openExternal(p.url);});}
  });
 }catch(error){registered[p.id]=false;log('provider button registration failed: '+p.id,error);}
}
function showManifest(data){
 window.pvul_multi_source_manifest=data;window.pvul_multi_source_providers=data.providers;
 data.providers.forEach(addProviderButton);
 try{if(Lampa.Settings&&typeof Lampa.Settings.update==='function')Lampa.Settings.update();}catch(e){}
 var count=data.providers.filter(function(p){return p.enabled!==false;}).length;
 log('manifest loaded; active providers='+count);notify('PVUL: Katalog geladen ('+count+')');
}
function loadManifest(){
 var url=getManifestUrl();
 if(!/^https:\/\//i.test(url)){notify('PVUL: Manifest muss eine HTTPS-Adresse sein');return Promise.reject(new Error('HTTPS required'));}
 if(typeof window.fetch!=='function'){notify('PVUL: WebView unterstützt den Manifest-Loader nicht');return Promise.reject(new Error('fetch unavailable'));}
 return window.fetch(url,{method:'GET',cache:'no-store'}).then(function(response){if(!response.ok)throw new Error('HTTP '+response.status);return response.json();})
 .then(function(json){var data=validateManifest(json);try{Lampa.Storage.set(CACHE_KEY,data);Lampa.Storage.set('pvul_ms_manifest_last_ok',Date.now());}catch(e){log('cache write failed',e);}showManifest(data);return data;})
 .catch(function(error){
  log('manifest load failed',error);
  try{var cached=Lampa.Storage.get(CACHE_KEY);if(cached&&typeof cached==='object'){showManifest(validateManifest(cached));notify('PVUL: Offline-Katalog geladen');}else notify('PVUL: Manifest konnte nicht geladen werden');}
  catch(cacheError){notify('PVUL: Manifest konnte nicht geladen werden');}
  throw error;
 });
}
function addButton(name,label,description,callback){
 Lampa.SettingsApi.addParam({component:ID,param:{name:name,type:'button'},field:{name:label,description:description},onRender:function(item){item.on('hover:enter click',callback);}});
}
function init(){
 if(window[ID+'_initialized']||!window.Lampa||!Lampa.SettingsApi||!Lampa.Storage)return;
 try{
  Lampa.SettingsApi.addComponent({component:ID,name:'PVUL Multi Source',icon:'<svg width="44" height="44" viewBox="0 0 44 44" xmlns="http://www.w3.org/2000/svg"><rect x="3" y="3" width="38" height="38" rx="9" fill="#153d42"/><path d="M12 13h8c6 0 9 3 9 8s-3 8-9 8h-8V13zm7 11c2 0 3-1 3-3s-1-3-3-3h-2v6h2z" fill="#62d6c7"/><path d="M29 14h4v16h-4z" fill="#fff"/></svg>'});
  Lampa.SettingsApi.addParam({component:ID,param:{name:'pvul_ms_language',type:'select',values:{de:'Deutsch',en:'English',ru:'Русский',uk:'Українська'},default:'de'},field:{name:'Sprache / Язык',description:'Sprache der PVUL-Erweiterung.'}});
  Lampa.SettingsApi.addParam({component:ID,param:{name:'pvul_ms_quality',type:'select',values:{auto:'Automatisch','1080':'1080p','720':'720p','480':'480p'},default:'auto'},field:{name:'Bevorzugte Qualität',description:'Präferenz für kompatible Player.'}});
  Lampa.SettingsApi.addParam({component:ID,param:{name:'pvul_ms_manifest',type:'input',values:'',default:DEFAULT_MANIFEST,placeholder:DEFAULT_MANIFEST},field:{name:'Provider-Manifest URL (JSON)',description:'HTTPS-Manifest im Format pvul.providers.v1.'}});
  addButton('pvul_ms_catalog','Provider-Katalog öffnen','Offizielle Videoportale und frei zugängliche Filmarchive anzeigen.',function(){openExternal(CATALOG_PAGE);});
  addButton('pvul_ms_hub','PVUL Online Hub öffnen','PVUL-Projektseite und Installationsinformationen öffnen.',function(){openExternal(HUB_PAGE);});
  addButton('pvul_ms_reload','Provider-Katalog neu laden','Lädt das konfigurierte HTTPS-Manifest erneut.',function(){loadManifest().catch(function(){});});
  window[ID+'_initialized']=true;window.pvul_multi_source_ready=true;window.pvul_multi_source_reload=loadManifest;
  log('initialized');loadManifest().catch(function(){});
 }catch(error){window[GUARD]=false;log('initialization error',error);notify('PVUL Multi Source: Initialisierungsfehler');}
}
function start(){
 var attempts=0;
 function retry(){
  if(window[ID+'_initialized'])return;
  if(!window.Lampa||!Lampa.Listener||!Lampa.SettingsApi||!Lampa.Storage){if(++attempts>120){log('Lampa APIs unavailable after retries');window[GUARD]=false;return;}setTimeout(retry,500);return;}
  if(window.appready)init();else Lampa.Listener.follow('app',function(event){if(event&&event.type==='ready')init();});
 }
 retry();
}
if(window[GUARD])return;window[GUARD]=true;start();
})();
