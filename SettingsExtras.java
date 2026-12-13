package org.essenziale.runtime;

import android.R;
import android.app.Activity;
import android.app.Application;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /workspace/work/apk-importexport/classes5.dex */
public final class SettingsExtras implements Application.ActivityLifecycleCallbacks {
    static final int CUSTOMIZE_NTP_ID = 2130774138;
    static final int DOWNLOAD_FOLDER_ACTION = -8043;
    static final String DOWNLOAD_FOLDER_LABEL_KEY = "Essenziale.DownloadFolder.label";
    static final String DOWNLOAD_FOLDER_PATH_KEY = "Essenziale.DownloadFolder.path";
    static final String DOWNLOAD_FOLDER_ROW_TAG = "essenziale_download_folder_row";
    static final String DOWNLOAD_FOLDER_URI_KEY = "Essenziale.DownloadFolder.uri";
    static final int EXTENSIONS_MENU_ID = 2130773196;
    static final int REQUEST_DOWNLOAD_FOLDER = 58706;
    static final String TAG_WRAPPED = "essenziale_settings_wrapped";
    static WeakReference<Activity> tabbed = new WeakReference<>(null);
    static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> listeners = new WeakHashMap<>();
    static final Map<String, String> ITALIAN_SETTINGS = createItalianSettings();

    static Map<String, String> createItalianSettings() {
        HashMap map = new HashMap();
        String[][] strArr = {new String[]{"settings", "Impostazioni"}, new String[]{"search engine", "Motore di ricerca"}, new String[]{"adblock plus settings", "Impostazioni Adblock Plus"}, new String[]{"legacy adblock settings", "Impostazioni Adblock classico"}, new String[]{"adblock settings", "Impostazioni Adblock"}, new String[]{"privacy and security", "Privacy e sicurezza"}, new String[]{"google services", "Servizi Google"}, new String[]{"system", "Sistema"}, new String[]{"advanced", "Avanzate"}, new String[]{"reset options", "Opzioni di ripristino"}, new String[]{"manage settings", "Gestisci impostazioni"}, new String[]{"basics", "Impostazioni di base"}, new String[]{"you and google", "Tu e Google"}, new String[]{"password manager", "Gestore delle password"}, new String[]{"passwords", "Password"}, new String[]{"payment methods", "Metodi di pagamento"}, new String[]{"addresses and more", "Indirizzi e altro"}, new String[]{"privacy and security", "Privacy e sicurezza"}, new String[]{"privacy", "Privacy"}, new String[]{"cookies and site data", "Cookie e dati dei siti"}, new String[]{"site permissions", "Autorizzazioni dei siti"}, new String[]{"security", "Sicurezza"}, new String[]{"safety check", "Controllo di sicurezza"}, new String[]{"site settings", "Impostazioni dei siti"}, new String[]{"notifications", "Notifiche"}, new String[]{"permissions", "Autorizzazioni"}, new String[]{"downloads", "Download"}, new String[]{"download", "Download"}, new String[]{"download location", "Percorso di download"}, new String[]{"downloads location", "Percorso di download"}, new String[]{"location", "Posizione"}, new String[]{"change location", "Cambia percorso"}, new String[]{"ask where to save files", "Chiedi dove salvare i file"}, new String[]{"ask where to save each file before downloading", "Chiedi dove salvare ogni file prima di scaricarlo"}, new String[]{"open pdf files", "Apri i file PDF"}, new String[]{"open pdfs", "Apri i PDF"}, new String[]{"automatically open pdf files", "Apri automaticamente i file PDF"}, new String[]{"site settings", "Impostazioni dei siti"}, new String[]{"camera", "Fotocamera"}, new String[]{"microphone", "Microfono"}, new String[]{"sound", "Audio"}, new String[]{"pop-ups and redirects", "Popup e reindirizzamenti"}, new String[]{"javascript", "JavaScript"}, new String[]{"cookies", "Cookie"}, new String[]{"images", "Immagini"}, new String[]{"background sync", "Sincronizzazione in background"}, new String[]{"storage", "Spazio di archiviazione"}, new String[]{"all sites", "Tutti i siti"}, new String[]{"recent activity", "Attività recente"}, new String[]{"accessibility", "Accessibilità"}, new String[]{"appearance", "Aspetto"}, new String[]{"theme", "Tema"}, new String[]{"languages", "Lingue"}, new String[]{"translate", "Traduzione"}, new String[]{"about chrome", "Informazioni sul browser"}, new String[]{"about", "Informazioni"}, new String[]{"home page", "Pagina iniziale"}, new String[]{"set as default browser", "Imposta come browser predefinito"}, new String[]{"open links in apps", "Apri i link nelle app"}, new String[]{"autofill", "Compilazione automatica"}, new String[]{"autofill and passwords", "Compilazione automatica e password"}, new String[]{"payment methods and addresses", "Metodi di pagamento e indirizzi"}, new String[]{"safe browsing", "Navigazione sicura"}, new String[]{"incognito tabs", "Schede in incognito"}, new String[]{"tracking protection", "Protezione dal tracciamento"}, new String[]{"external storage", "Memoria esterna"}, new String[]{"internal storage", "Memoria interna"}, new String[]{"downloads folder", "Cartella Download"}, new String[]{"choose folder", "Scegli cartella"}, new String[]{"select folder", "Seleziona cartella"}, new String[]{"cancel", "Annulla"}, new String[]{"done", "Fine"}, new String[]{"save", "Salva"}, new String[]{"allow", "Consenti"}, new String[]{"block", "Blocca"}, new String[]{"enabled", "Attivato"}, new String[]{"disabled", "Disattivato"}, new String[]{"on", "Attivo"}, new String[]{"off", "Disattivato"}, new String[]{"you and google", "Tu e Google"}, new String[]{"sync and google services", "Sincronizzazione e servizi Google"}, new String[]{"sync", "Sincronizzazione"}, new String[]{"turn on sync", "Attiva la sincronizzazione"}, new String[]{"manage your google account", "Gestisci il tuo Account Google"}, new String[]{"search", "Ricerca"}, new String[]{"search settings", "Impostazioni di ricerca"}, new String[]{"search suggestions", "Suggerimenti di ricerca"}, new String[]{"voice search", "Ricerca vocale"}, new String[]{"passwords and autofill", "Password e compilazione automatica"}, new String[]{"payment methods", "Metodi di pagamento"}, new String[]{"addresses", "Indirizzi"}, new String[]{"addresses and more", "Indirizzi e altro"}, new String[]{"save and fill payment methods", "Salva e compila i metodi di pagamento"}, new String[]{"save and fill addresses", "Salva e compila gli indirizzi"}, new String[]{"password manager", "Gestore delle password"}, new String[]{"check passwords", "Controlla le password"}, new String[]{"offer to save passwords", "Chiedi di salvare le password"}, new String[]{"sign in automatically", "Accedi automaticamente"}, new String[]{"privacy guide", "Guida alla privacy"}, new String[]{"clear browsing data", "Cancella i dati di navigazione"}, new String[]{"delete browsing data", "Elimina i dati di navigazione"}, new String[]{"third-party cookies", "Cookie di terze parti"}, new String[]{"third party cookies", "Cookie di terze parti"}, new String[]{"ad privacy", "Privacy degli annunci"}, new String[]{"ads privacy", "Privacy degli annunci"}, new String[]{"do not track", "Non tenere traccia"}, new String[]{"always use secure connections", "Usa sempre connessioni sicure"}, new String[]{"use secure dns", "Usa DNS sicuro"}, new String[]{"preload pages", "Precarica le pagine"}, new String[]{"safe browsing", "Navigazione sicura"}, new String[]{"enhanced protection", "Protezione avanzata"}, new String[]{"standard protection", "Protezione standard"}, new String[]{"no protection", "Nessuna protezione"}, new String[]{"site settings", "Impostazioni dei siti"}, new String[]{"site data", "Dati dei siti"}, new String[]{"view permissions and data stored across sites", "Visualizza autorizzazioni e dati salvati per i siti"}, new String[]{"recent activity", "Attività recente"}, new String[]{"all sites", "Tutti i siti"}, new String[]{"recently visited", "Visitati di recente"}, new String[]{"pop-ups and redirects", "Popup e reindirizzamenti"}, new String[]{"automatic downloads", "Download automatici"}, new String[]{"protected content", "Contenuti protetti"}, new String[]{"background sync", "Sincronizzazione in background"}, new String[]{"clipboard", "Appunti"}, new String[]{"motion sensors", "Sensori di movimento"}, new String[]{"virtual reality", "Realtà virtuale"}, new String[]{"augmented reality", "Realtà aumentata"}, new String[]{"usb", "USB"}, new String[]{"serial ports", "Porte seriali"}, new String[]{"file editing", "Modifica dei file"}, new String[]{"window management", "Gestione delle finestre"}, new String[]{"idle detection", "Rilevamento inattività"}, new String[]{"local network access", "Accesso alla rete locale"}, new String[]{"notifications", "Notifiche"}, new String[]{"camera", "Fotocamera"}, new String[]{"microphone", "Microfono"}, new String[]{"location", "Posizione"}, new String[]{"ask before accessing", "Chiedi prima di accedere"}, new String[]{"allow", "Consenti"}, new String[]{"don't allow", "Non consentire"}, new String[]{"blocked", "Bloccato"}, new String[]{"allowed", "Consentito"}, new String[]{"languages", "Lingue"}, new String[]{"chrome's language", "Lingua del browser"}, new String[]{"offer to translate pages", "Proponi la traduzione delle pagine"}, new String[]{"translate pages", "Traduci le pagine"}, new String[]{"add languages", "Aggiungi lingue"}, new String[]{"move to the top", "Sposta in alto"}, new String[]{"move up", "Sposta in alto"}, new String[]{"move down", "Sposta in basso"}, new String[]{"download location", "Cartella di download"}, new String[]{"download location preference", "Cartella di download"}, new String[]{"ask where to save files", "Chiedi dove salvare i file"}, new String[]{"ask where to save each file before downloading", "Chiedi dove salvare ogni file prima di scaricarlo"}, new String[]{"open pdf files", "Apri i file PDF"}, new String[]{"open pdfs", "Apri i PDF"}, new String[]{"automatically open pdf files", "Apri automaticamente i file PDF"}, new String[]{"download location changed", "Cartella di download modificata"}, new String[]{"clear data", "Cancella dati"}, new String[]{"clear data on exit", "Cancella i dati all’uscita"}, new String[]{"site settings", "Impostazioni dei siti"}, new String[]{"privacy and security", "Privacy e sicurezza"}, new String[]{"security check", "Controllo di sicurezza"}, new String[]{"safety check", "Controllo di sicurezza"}, new String[]{"check now", "Controlla ora"}, new String[]{"review permissions", "Controlla le autorizzazioni"}, new String[]{"manage permissions", "Gestisci le autorizzazioni"}, new String[]{"appearance", "Aspetto"}, new String[]{"theme", "Tema"}, new String[]{"dark", "Scuro"}, new String[]{"light", "Chiaro"}, new String[]{"system default", "Predefinito del sistema"}, new String[]{"home page", "Pagina iniziale"}, new String[]{"new tab page", "Nuova scheda"}, new String[]{"open new tabs", "Apri nuove schede"}, new String[]{"open links in apps", "Apri i link nelle app"}, new String[]{"accessibility", "Accessibilità"}, new String[]{"simplified view for web pages", "Visualizzazione semplificata delle pagine web"}, new String[]{"force enable zoom", "Forza l’attivazione dello zoom"}, new String[]{"text scaling", "Dimensione del testo"}, new String[]{"about chrome", "Informazioni sul browser"}, new String[]{"about this app", "Informazioni sull’app"}, new String[]{"version", "Versione"}, new String[]{"terms of service", "Termini di servizio"}, new String[]{"privacy policy", "Informativa sulla privacy"}, new String[]{"help and feedback", "Guida e feedback"}, new String[]{"help", "Guida"}, new String[]{"send feedback", "Invia feedback"}, new String[]{"default browser", "Browser predefinito"}, new String[]{"set as default browser", "Imposta come browser predefinito"}, new String[]{"open by default", "Apri per impostazione predefinita"}, new String[]{"notifications settings", "Impostazioni delle notifiche"}, new String[]{"site notifications", "Notifiche dei siti"}, new String[]{"sound", "Audio"}, new String[]{"images", "Immagini"}, new String[]{"cookies", "Cookie"}, new String[]{"javascript", "JavaScript"}, new String[]{"pop-ups", "Popup"}, new String[]{"third-party sign-in", "Accesso di terze parti"}, new String[]{"automatic sign-in", "Accesso automatico"}, new String[]{"data saver", "Risparmio dati"}, new String[]{"storage", "Spazio di archiviazione"}, new String[]{"clear storage", "Cancella spazio di archiviazione"}, new String[]{"site data usage", "Utilizzo dei dati del sito"}, new String[]{"send usage statistics", "Invia statistiche di utilizzo"}, new String[]{"usage and diagnostics", "Utilizzo e diagnostica"}, new String[]{"web app settings", "Impostazioni delle app web"}, new String[]{"install apps", "Installa app"}, new String[]{"downloads and files", "Download e file"}, new String[]{"manage downloads", "Gestisci i download"}, new String[]{"choose folder", "Scegli cartella"}, new String[]{"select folder", "Seleziona cartella"}, new String[]{"internal storage", "Memoria interna"}, new String[]{"external storage", "Memoria esterna"}, new String[]{"available space", "Spazio disponibile"}, new String[]{"not enough space", "Spazio insufficiente"}, new String[]{"cancel", "Annulla"}, new String[]{"done", "Fine"}, new String[]{"save", "Salva"}, new String[]{"ok", "OK"}, new String[]{"back", "Indietro"}, new String[]{"next", "Avanti"}, new String[]{"learn more", "Scopri di più"}, new String[]{"reset", "Reimposta"}, new String[]{"reset settings", "Reimposta le impostazioni"}, new String[]{"clear", "Cancella"}, new String[]{"remove", "Rimuovi"}, new String[]{"delete", "Elimina"}, new String[]{"you and google", "Tu e Google"}, new String[]{"google services", "Servizi Google"}, new String[]{"sync and google services", "Sincronizzazione e servizi Google"}, new String[]{"sync and google services settings", "Sincronizzazione e servizi Google"}, new String[]{"privacy guide", "Guida alla privacy"}, new String[]{"safety check", "Controllo di sicurezza"}, new String[]{"safety check is not available", "Il controllo di sicurezza non è disponibile"}, new String[]{"check passwords", "Controlla le password"}, new String[]{"check now", "Controlla ora"}, new String[]{"review permissions", "Controlla le autorizzazioni"}, new String[]{"review site permissions", "Controlla le autorizzazioni dei siti"}, new String[]{"clear browsing data", "Cancella i dati di navigazione"}, new String[]{"delete browsing data", "Elimina i dati di navigazione"}, new String[]{"choose what to clear", "Scegli quali dati cancellare"}, new String[]{"browsing history", "Cronologia di navigazione"}, new String[]{"download history", "Cronologia dei download"}, new String[]{"cookies and other site data", "Cookie e altri dati dei siti"}, new String[]{"cached images and files", "Immagini e file memorizzati nella cache"}, new String[]{"cached images and files", "Immagini e file memorizzati nella cache"}, new String[]{"time range", "Intervallo di tempo"}, new String[]{"all time", "Dall’inizio"}, new String[]{"last hour", "Ultima ora"}, new String[]{"last 24 hours", "Ultime 24 ore"}, new String[]{"last 7 days", "Ultimi 7 giorni"}, new String[]{"last 4 weeks", "Ultime 4 settimane"}, new String[]{"clear data", "Cancella dati"}, new String[]{"clear data on exit", "Cancella i dati all’uscita"}, new String[]{"third-party cookies", "Cookie di terze parti"}, new String[]{"third party cookies", "Cookie di terze parti"}, new String[]{"block third-party cookies", "Blocca i cookie di terze parti"}, new String[]{"allow third-party cookies", "Consenti i cookie di terze parti"}, new String[]{"send a do not track request with your browsing traffic", "Invia una richiesta di non tracciamento durante la navigazione"}, new String[]{"send a \"do not track\" request with your browsing traffic", "Invia una richiesta di non tracciamento durante la navigazione"}, new String[]{"send a “do not track” request with your browsing traffic", "Invia una richiesta di non tracciamento durante la navigazione"}, new String[]{"do not track", "Non tenere traccia"}, new String[]{"always use secure connections", "Usa sempre connessioni sicure"}, new String[]{"use secure dns", "Usa DNS sicuro"}, new String[]{"secure dns", "DNS sicuro"}, new String[]{"choose your dns provider", "Scegli il provider DNS"}, new String[]{"current service provider", "Provider attuale"}, new String[]{"custom", "Personalizzato"}, new String[]{"preload pages", "Precarica le pagine"}, new String[]{"preloading", "Precaricamento"}, new String[]{"standard preloading", "Precaricamento standard"}, new String[]{"extended preloading", "Precaricamento esteso"}, new String[]{"no preloading", "Nessun precaricamento"}, new String[]{"ad privacy", "Privacy degli annunci"}, new String[]{"ads privacy", "Privacy degli annunci"}, new String[]{"ad topics", "Argomenti degli annunci"}, new String[]{"site-suggested ads", "Annunci suggeriti dai siti"}, new String[]{"ad measurement", "Misurazione degli annunci"}, new String[]{"privacy sandbox", "Privacy Sandbox"}, new String[]{"intrusive ads", "Annunci invasivi"}, new String[]{"intrusive ads are blocked", "Gli annunci invasivi sono bloccati"}, new String[]{"additional content settings", "Altre impostazioni dei contenuti"}, new String[]{"additional permissions", "Altre autorizzazioni"}, new String[]{"view permissions and data stored across sites", "Visualizza autorizzazioni e dati salvati per i siti"}, new String[]{"recent activity", "Attività recente"}, new String[]{"recently visited", "Visitati di recente"}, new String[]{"all sites", "Tutti i siti"}, new String[]{"all websites", "Tutti i siti web"}, new String[]{"site data", "Dati dei siti"}, new String[]{"stored data", "Dati salvati"}, new String[]{"permissions and data stored across sites", "Autorizzazioni e dati salvati per i siti"}, new String[]{"camera", "Fotocamera"}, new String[]{"microphone", "Microfono"}, new String[]{"location", "Posizione"}, new String[]{"motion sensors", "Sensori di movimento"}, new String[]{"notifications", "Notifiche"}, new String[]{"javascript", "JavaScript"}, new String[]{"images", "Immagini"}, new String[]{"sound", "Audio"}, new String[]{"automatic downloads", "Download automatici"}, new String[]{"background sync", "Sincronizzazione in background"}, new String[]{"clipboard", "Appunti"}, new String[]{"protected content", "Contenuti protetti"}, new String[]{"pop-ups and redirects", "Popup e reindirizzamenti"}, new String[]{"pop-ups", "Popup"}, new String[]{"ads", "Annunci"}, new String[]{"pdf documents", "Documenti PDF"}, new String[]{"file editing", "Modifica dei file"}, new String[]{"window management", "Gestione delle finestre"}, new String[]{"idle detection", "Rilevamento inattività"}, new String[]{"local network access", "Accesso alla rete locale"}, new String[]{"ask before accessing", "Chiedi prima di accedere"}, new String[]{"ask before allowing", "Chiedi prima di consentire"}, new String[]{"don't allow", "Non consentire"}, new String[]{"not allowed", "Non consentito"}, new String[]{"allowed", "Consentito"}, new String[]{"blocked", "Bloccato"}, new String[]{"chrome's language", "Lingua del browser"}, new String[]{"browser language", "Lingua del browser"}, new String[]{"offer to translate pages", "Proponi la traduzione delle pagine"}, new String[]{"offer to translate pages in other languages", "Proponi di tradurre le pagine in altre lingue"}, new String[]{"translate pages", "Traduci le pagine"}, new String[]{"add languages", "Aggiungi lingue"}, new String[]{"preferred languages", "Lingue preferite"}, new String[]{"move to the top", "Sposta in alto"}, new String[]{"move up", "Sposta in alto"}, new String[]{"move down", "Sposta in basso"}, new String[]{"spell check", "Controllo ortografico"}, new String[]{"use spell check", "Usa il controllo ortografico"}, new String[]{"basic spell check", "Controllo ortografico di base"}, new String[]{"enhanced spell check", "Controllo ortografico avanzato"}, new String[]{"appearance", "Aspetto"}, new String[]{"theme", "Tema"}, new String[]{"dark", "Scuro"}, new String[]{"light", "Chiaro"}, new String[]{"system default", "Predefinito del sistema"}, new String[]{"accessibility", "Accessibilità"}, new String[]{"simplified view for web pages", "Visualizzazione semplificata delle pagine web"}, new String[]{"force enable zoom", "Forza l’attivazione dello zoom"}, new String[]{"text scaling", "Dimensione del testo"}, new String[]{"page zoom", "Zoom della pagina"}, new String[]{"default zoom", "Zoom predefinito"}, new String[]{"home page", "Pagina iniziale"}, new String[]{"new tab page", "Nuova scheda"}, new String[]{"open new tabs", "Apri nuove schede"}, new String[]{"open links in apps", "Apri i link nelle app"}, new String[]{"default browser", "Browser predefinito"}, new String[]{"set as default browser", "Imposta come browser predefinito"}, new String[]{"open by default", "Apri per impostazione predefinita"}, new String[]{"passwords and autofill", "Password e compilazione automatica"}, new String[]{"autofill and passwords", "Compilazione automatica e password"}, new String[]{"save and fill payment methods", "Salva e compila i metodi di pagamento"}, new String[]{"save and fill addresses", "Salva e compila gli indirizzi"}, new String[]{"offer to save passwords", "Chiedi di salvare le password"}, new String[]{"sign in automatically", "Accedi automaticamente"}, new String[]{"payment methods and addresses", "Metodi di pagamento e indirizzi"}, new String[]{"manage passwords", "Gestisci le password"}, new String[]{"password manager", "Gestore delle password"}, new String[]{"addresses and more", "Indirizzi e altro"}, new String[]{"addresses", "Indirizzi"}, new String[]{"payment methods", "Metodi di pagamento"}, new String[]{"autofill", "Compilazione automatica"}, new String[]{"downloads and files", "Download e file"}, new String[]{"manage downloads", "Gestisci i download"}, new String[]{"download location", "Percorso di download"}, new String[]{"download location preference", "Cartella di download"}, new String[]{"ask where to save files", "Chiedi dove salvare i file"}, new String[]{"ask where to save each file before downloading", "Chiedi dove salvare ogni file prima di scaricarlo"}, new String[]{"open pdf files", "Apri i file PDF"}, new String[]{"open pdfs", "Apri i PDF"}, new String[]{"automatically open pdf files", "Apri automaticamente i file PDF"}, new String[]{"internal storage", "Memoria interna"}, new String[]{"external storage", "Memoria esterna"}, new String[]{"available space", "Spazio disponibile"}, new String[]{"not enough space", "Spazio insufficiente"}, new String[]{"about chrome", "Informazioni sul browser"}, new String[]{"about this app", "Informazioni sull’app"}, new String[]{"terms of service", "Termini di servizio"}, new String[]{"privacy policy", "Informativa sulla privacy"}, new String[]{"help and feedback", "Guida e feedback"}, new String[]{"send feedback", "Invia feedback"}, new String[]{"learn more", "Scopri di più"}, new String[]{"reset settings", "Reimposta le impostazioni"}, new String[]{"reset options", "Opzioni di ripristino"}, new String[]{"restore settings to their original defaults", "Ripristina le impostazioni predefinite"}, new String[]{"send usage statistics", "Invia statistiche di utilizzo"}, new String[]{"usage and diagnostics", "Utilizzo e diagnostica"}, new String[]{"web app settings", "Impostazioni delle app web"}, new String[]{"install apps", "Installa app"}, new String[]{"turn on sync", "Attiva la sincronizzazione"}, new String[]{"sync", "Sincronizzazione"}, new String[]{"manage your google account", "Gestisci il tuo Account Google"}, new String[]{"search settings", "Impostazioni di ricerca"}, new String[]{"search suggestions", "Suggerimenti di ricerca"}, new String[]{"voice search", "Ricerca vocale"}, new String[]{"search engine", "Motore di ricerca"}, new String[]{"settings search", "Cerca nelle impostazioni"}, new String[]{"search in settings", "Cerca nelle impostazioni"}, new String[]{"save", "Salva"}, new String[]{"cancel", "Annulla"}, new String[]{"done", "Fine"}, new String[]{"ok", "OK"}, new String[]{"back", "Indietro"}, new String[]{"next", "Avanti"}, new String[]{"clear", "Cancella"}, new String[]{"remove", "Rimuovi"}, new String[]{"delete", "Elimina"}, new String[]{"enabled", "Attivato"}, new String[]{"disabled", "Disattivato"}, new String[]{"on", "Attivo"}, new String[]{"off", "Disattivato"}, new String[]{"version", "Versione"}, new String[]{"check for updates", "Controlla gli aggiornamenti"}};
        for (int i = 0; i < 414; i++) {
            String[] strArr2 = strArr[i];
            map.put(strArr2[0], strArr2[1]);
        }
        return map;
    }

    static void install(Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new SettingsExtras());
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityCreated(Activity activity, Bundle bundle) {
        track(activity);
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStarted(Activity activity) {
        track(activity);
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityResumed(Activity activity) {
        track(activity);
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityPaused(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStopped(Activity activity) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityDestroyed(Activity activity) {
        SettingsHome.forget(activity);
        try {
            ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListenerRemove = listeners.remove(activity);
            if (onGlobalLayoutListenerRemove != null) {
                activity.getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(onGlobalLayoutListenerRemove);
            }
        } catch (Throwable th) {
        }
    }

    static void track(final Activity activity) {
        try {
            String name = activity.getClass().getName();
            if (name.equals("org.chromium.chrome.browser.ChromeTabbedActivity")) {
                tabbed = new WeakReference<>(activity);
                applySelectedDownloadFolder(activity);
            }
            if (name.equals("org.chromium.chrome.browser.settings.SettingsActivity") && !listeners.containsKey(activity)) {
                View decorView = activity.getWindow().getDecorView();
                ViewTreeObserver.OnGlobalLayoutListener onGlobalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: org.essenziale.runtime.SettingsExtras.1
                    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                    public void onGlobalLayout() {
                        try {
                            SettingsExtras.inject(activity);
                        } catch (Throwable th) {
                        }
                    }
                };
                listeners.put(activity, onGlobalLayoutListener);
                decorView.getViewTreeObserver().addOnGlobalLayoutListener(onGlobalLayoutListener);
            }
            if (name.equals("org.chromium.chrome.browser.settings.SettingsActivity")) {
                activity.getWindow().getDecorView().post(new Runnable() {
                    @Override public void run() { inject(activity); }
                });
            }
        } catch (Throwable th) {
        }
    }

    static boolean isMainSettingsPage(View view, float f) {
        return findTitle(view, f);
    }

    static boolean findTitle(View view, float f) {
        if (view.getVisibility() != 0) {
            return false;
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text == null) {
                return false;
            }
            String strTrim = text.toString().trim();
            if (!strTrim.equals("Impostazioni") && !strTrim.equals("Settings")) {
                return false;
            }
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            return ((float) iArr[1]) < f * 260.0f;
        }
        if (!(view instanceof ViewGroup)) {
            return false;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            if (findTitle(viewGroup.getChildAt(i), f)) {
                return true;
            }
        }
        return false;
    }

    static View findRecycler(View view) {
        if (view.getVisibility() != 0) {
            return null;
        }
        if (!view.getClass().getName().endsWith("RecyclerView") || view.getWidth() <= 0) {
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    View viewFindRecycler = findRecycler(viewGroup.getChildAt(i));
                    if (viewFindRecycler != null) {
                        return viewFindRecycler;
                    }
                }
            }
            return null;
        }
        return view;
    }

    static void inject(final Activity activity) {
        final View viewFindRecycler;
        ViewGroup viewGroup;
        View decorView = activity.getWindow().getDecorView();
        translateSettings(decorView);
        ExtraHomeSites.lockGoogle(activity);
        SettingsHome.enhanceDownloads(activity);
        if (!SettingsHome.isMain(activity)) return;
        if (SettingsHome.refresh(activity)) return;
        if ((viewFindRecycler = findRecycler(decorView)) != null && (viewGroup = (ViewGroup) viewFindRecycler.getParent()) != null && !TAG_WRAPPED.equals(viewGroup.getTag())) {
            decorView.post(new Runnable() { // from class: org.essenziale.runtime.SettingsExtras.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        SettingsExtras.wrap(activity, viewFindRecycler);
                    } catch (Throwable th) {
                    }
                }
            });
        }
    }

    static void translateSettings(View view) {
        TextView textView;
        CharSequence text;
        if (view == null || view.getVisibility() != 0) {
            return;
        }
        if ((view instanceof TextView) && (text = (textView = (TextView) view).getText()) != null) {
            String strTrim = text.toString().trim();
            String str = ITALIAN_SETTINGS.get(strTrim.toLowerCase(Locale.ROOT));
            if (str != null && !str.equals(strTrim)) {
                textView.setText(str);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                translateSettings(viewGroup.getChildAt(i));
            }
        }
    }

    static TextView makeRow(final Activity activity, String str, final int i) {
        float f = activity.getResources().getDisplayMetrics().density;
        TypedValue typedValue = new TypedValue();
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(2, 16.0f);
        textView.setGravity(16);
        textView.setMinHeight((int) (56.0f * f));
        int i2 = (int) (24.0f * f);
        int i3 = (int) (f * 12.0f);
        textView.setPadding(i2, i3, i2, i3);
        if (activity.getTheme().resolveAttribute(R.attr.textColorPrimary, typedValue, true)) {
            try {
                TypedArray typedArrayObtainStyledAttributes = activity.obtainStyledAttributes(typedValue.resourceId, new int[]{R.attr.textColor});
                textView.setTextColor(typedArrayObtainStyledAttributes.getColorStateList(0));
                typedArrayObtainStyledAttributes.recycle();
            } catch (Throwable th) {
                textView.setTextColor(-12303292);
            }
        }
        if (activity.getTheme().resolveAttribute(R.attr.selectableItemBackground, typedValue, true)) {
            try {
                textView.setBackgroundResource(typedValue.resourceId);
            } catch (Throwable th2) {
            }
        }
        textView.setClickable(true);
        textView.setOnClickListener(new View.OnClickListener() { // from class: org.essenziale.runtime.SettingsExtras.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int i4 = i;
                Activity activity2 = activity;
                if (i4 == SettingsExtras.DOWNLOAD_FOLDER_ACTION) {
                    try {
                        SettingsExtras.launchDownloadFolderPicker(activity2);
                        return;
                    } catch (Throwable th3) {
                        Log.w("Essenziale", "Could not open download-folder picker", th3);
                        return;
                    }
                }
                SettingsExtras.open(activity2, i);
            }
        });
        if (i == DOWNLOAD_FOLDER_ACTION) {
            textView.setTag(DOWNLOAD_FOLDER_ROW_TAG);
            updateDownloadFolderRow(activity, textView);
        }
        return textView;
    }

    static void wrap(Activity activity, View view) {
        SettingsHome.install(activity, view);
    }

    static void updateDownloadFolderRow(Activity activity, TextView textView) {
        try {
            textView.setText("Cartella di download: " + activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0).getString(DOWNLOAD_FOLDER_LABEL_KEY, "Download"));
        } catch (Throwable th) {
            textView.setText("Cartella di download");
        }
    }

    static void refreshDownloadFolderRow(Activity activity) {
        SettingsHome.enhanceDownloads(activity);
        if (SettingsHome.refresh(activity)) return;
        try {
            refreshDownloadFolderRow(activity.getWindow().getDecorView(), activity);
        } catch (Throwable th) {
        }
    }

    static void refreshDownloadFolderRow(View view, Activity activity) {
        if (view == null) {
            return;
        }
        if (DOWNLOAD_FOLDER_ROW_TAG.equals(view.getTag()) && (view instanceof TextView)) {
            updateDownloadFolderRow(activity, (TextView) view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                refreshDownloadFolderRow(viewGroup.getChildAt(i), activity);
            }
        }
    }

    static void launchDownloadFolderPicker(final Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Cartella di download")
                .setItems(new CharSequence[]{"Download", "Scegli un'altra cartella"}, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            try {
                                String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getCanonicalPath();
                                boolean saved = activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0).edit()
                                        .putString(DOWNLOAD_FOLDER_PATH_KEY, path)
                                        .putString(DOWNLOAD_FOLDER_LABEL_KEY, "Download")
                                        .remove(DOWNLOAD_FOLDER_URI_KEY).commit();
                                if (!saved) throw new IllegalStateException("Could not save folder");
                                applySelectedDownloadFolder(activity);
                                refreshDownloadFolderRow(activity);
                                Toast.makeText(activity, "Cartella impostata: Download", Toast.LENGTH_SHORT).show();
                            } catch (Throwable error) {
                                Log.w("Essenziale", "Could not select Downloads", error);
                                Toast.makeText(activity, "Impossibile impostare la cartella Download", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            launchDownloadFolderTree(activity);
                        }
                    }
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    static void launchDownloadFolderTree(Activity activity) {
        Uri uriBuildDocumentUri;
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE");
        String string = activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0).getString(DOWNLOAD_FOLDER_URI_KEY, null);
        if (string == null) {
            uriBuildDocumentUri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents");
        } else {
            uriBuildDocumentUri = Uri.parse(string);
        }
        if (uriBuildDocumentUri != null) {
            intent.putExtra("android.provider.extra.INITIAL_URI", uriBuildDocumentUri);
        }
        intent.addFlags(195);
        activity.startActivityForResult(intent, REQUEST_DOWNLOAD_FOLDER);
    }

    public static void onActivityResult(Activity activity, int i, int i2, Intent intent) {
        String str = "Download";
        if (i != REQUEST_DOWNLOAD_FOLDER || i2 != -1 || intent == null || intent.getData() == null) {
            return;
        }
        Uri data = intent.getData();
        try {
            String treeDocumentId = DocumentsContract.getTreeDocumentId(data);
            int iIndexOf = treeDocumentId.indexOf(58);
            if (iIndexOf >= 1 && "primary".equalsIgnoreCase(treeDocumentId.substring(0, iIndexOf))) {
                String strReplace = treeDocumentId.substring(iIndexOf + 1).replace('\\', '/');
                File canonicalFile = new File(Environment.getExternalStorageDirectory().getCanonicalFile(), strReplace).getCanonicalFile();
                String path2 = canonicalFile.getPath();
                if (!SettingsDownloads.isSupportedFolder(canonicalFile)) {
                    Toast.makeText(activity, "Scegli una cartella in Download, Documenti o nelle cartelle multimediali", 1).show();
                    return;
                }
                int flags = intent.getFlags() & 3;
                if (flags != 0) {
                    try {
                        activity.getContentResolver().takePersistableUriPermission(data, flags);
                    } catch (Throwable th) {
                        Log.w("Essenziale", "Could not persist folder permission", th);
                    }
                }
                String name = canonicalFile.getName();
                if (name != null && !name.isEmpty()) {
                    str = name;
                }
                if (!activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0).edit().putString(DOWNLOAD_FOLDER_URI_KEY, data.toString()).putString(DOWNLOAD_FOLDER_PATH_KEY, path2).putString(DOWNLOAD_FOLDER_LABEL_KEY, str).commit()) {
                    Toast.makeText(activity, "Impossibile salvare la cartella scelta", 1).show();
                    return;
                }
                applySelectedDownloadFolder(activity);
                refreshDownloadFolderRow(activity);
                Toast.makeText(activity, "I nuovi download saranno salvati in " + str, 1).show();
                return;
            }
            Toast.makeText(activity, "Scegli una cartella nella memoria del telefono", 1).show();
        } catch (Throwable th2) {
            Log.w("Essenziale", "Invalid download folder selection", th2);
            Toast.makeText(activity, "Cartella non supportata. Scegli Download o Documenti", 1).show();
        }
    }

    static void applySelectedDownloadFolder(Activity activity) {
        try {
            String string = activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0).getString(DOWNLOAD_FOLDER_PATH_KEY, null);
            if (string != null && !string.isEmpty()) {
                Class<?> cls = Class.forName("org.chromium.chrome.browser.profiles.Profile");
                Method declaredMethod = Class.forName("org.chromium.chrome.browser.profiles.ProfileManager").getDeclaredMethod("b", new Class[0]);
                declaredMethod.setAccessible(true);
                Object objInvoke = declaredMethod.invoke(null, new Object[0]);
                Method declaredMethod2 = Class.forName("m0g").getDeclaredMethod("a", cls);
                declaredMethod2.setAccessible(true);
                Object objInvoke2 = declaredMethod2.invoke(null, objInvoke);
                objInvoke2.getClass().getMethod("h", String.class, String.class).invoke(objInvoke2, "download.default_directory", string);
            }
        } catch (Throwable th) {
            Log.w("Essenziale", "Could not apply selected download folder", th);
        }
    }

    static void open(Activity activity, final int i) {
        final Activity activity2 = tabbed.get();
        try {
            activity.finish();
        } catch (Throwable th) {
        }
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: org.essenziale.runtime.SettingsExtras.4
            @Override // java.lang.Runnable
            public void run() {
                SettingsExtras.trigger(activity2 != null ? activity2 : SettingsExtras.tabbed.get(), i);
            }
        }, 450L);
    }

    static void trigger(Activity activity, int i) {
        if (activity != null) {
            try {
                for (Class<?> superclass = activity.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                    for (Method method : superclass.getDeclaredMethods()) {
                        Class<?>[] parameterTypes = method.getParameterTypes();
                        if (method.getName().equals("G2") && parameterTypes.length == 4 && parameterTypes[0] == Integer.TYPE && parameterTypes[1] == Boolean.TYPE) {
                            method.setAccessible(true);
                            method.invoke(activity, Integer.valueOf(i), Boolean.TRUE, null, null);
                            return;
                        }
                    }
                }
            } catch (Throwable th) {
            }
        }
    }
}
