# JODO browser experiment (not production ready)

## Architecture

The Android application is `:app` with `FlorisImeService` (an `InputMethodService`), `ImeRootView` / `ImeWindow` (Compose), `TextInputLayout` and the configurable `QuickActionArrangement` smartbar. The browser action is placed first in the default toolbar arrangement and also uses the existing action/icon mapping, so it can be moved or hidden by the existing quick-action editor. Older stored arrangements are left intact. The browser panel is drawn in the existing IME window above `Smartbar` and `ImeKeyboardBox`; it does **not** start an Activity or use a system overlay permission. Its state belongs to the IME controller, and the WebView is destroyed when the panel closes. The panel is also closed when the input view finishes. No additional library dependencies or signing changes were made.

This design preserves the external editor's `InputConnection` while the IME window remains visible; Android may resize the host application's visible area to accommodate the expanded IME window. It cannot guarantee a website's editable field can request the same IME while already inside the IME's own window. **Device testing of WebView focus and external-editor behavior is mandatory before treating this as a usable keyboard browser.** Do not use browser text as an implicit source for the host app's editor. Browser action is disabled in password-type editors.

## Implemented in this phase

- An explicit browser toolbar action, closable panel, draggable height handle, session-only WebView, HTTPS address/search submission, four selectable search engines (stored in existing local preferences), back/forward/reload/stop/home, progress bar.
- No page loads automatically on panel open. URL parsing accepts HTTPS sites and recognized domains; ambiguous text is percent-encoded into a selected search engine query. HTTP, file, javascript, content and intent schemes are rejected. HTTPS redirects remain inside the WebView.
- JavaScript, DOM storage, file/content access and multiple windows disabled. Safe Browsing enabled where supported; SSL errors are cancelled. Mixed content is blocked. No JS bridge or search-suggestion network API. Download attempts are not silently processed; the panel reports they are unsupported. Local browser history consists only of WebView's ephemeral navigation stack and disappears on close. Browser needs the `INTERNET` permission; the core keyboard still works offline.
- Pure JVM unit tests cover URL recognition, query encoding, search engine switching and dangerous scheme rejection.

## Not implemented / do not advertise as complete

Persistent bookmarks/history, suggestions, downloads, tabs, private-mode cookie isolation, page text insertion, voice search, custom search engines, desktop mode, website permission UI, comprehensive browser settings and WebView form-focus management. WebView incognito isolation cannot be claimed merely from ephemeral history: cookies, cache and other WebView storage are process-wide. The Browser panel is an **experimental phase-1 integration** and must not be described as a production browser. Links and address entry in an IME window require on-device testing across Android versions, host apps and sensitive input fields. Do not publish it as a complete mini browser until those issues are resolved.
