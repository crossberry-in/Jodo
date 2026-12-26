# Privacy

JODO's core keyboard is intended to work offline. This fork does not add analytics or an AI provider. Existing upstream clipboard history is opt-in; review its history retention, pinning and sensitive-content controls before enabling it. Android restricts clipboard access depending on OS version and input-method state. Do not use the keyboard to transmit typed text without a user-initiated, explicitly consented action. AI integration is not present; no provider is configured. Existing upstream network-enabled features such as extension update checks should be reviewed independently before a release.


## Experimental browser panel

The optional browser action requires Android's INTERNET permission to load user-submitted HTTPS pages. Core typing does not require network access. URLs and search queries are sent only after a user submits an address/search; the selected search provider receives the query. WebView cookies/cache may persist outside the panel lifetime; do not treat it as incognito. No browser history database, page-content collection or automatic download is added in this phase. See [BROWSER.md](BROWSER.md) for security choices and limitations.
