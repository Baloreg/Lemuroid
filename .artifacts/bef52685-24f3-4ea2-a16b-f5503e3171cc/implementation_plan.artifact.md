# Fix Achievement Translation Errors (IA:404 / G:429)

The user is experiencing failures in achievement translations.
- **IA:404**: Gemini API endpoint or key issue.
- **G:429**: Google Translate rate limiting (Too Many Requests), exacerbated by concurrent requests.

## User Review Required

> [!IMPORTANT]
> I will update the code to fetch the Gemini API key from the app settings. If you have your own Google AI Studio key, make sure to enter it in the app settings to avoid the 404 error if the default one is invalid.

> [!NOTE]
> To fix the 429 error, I will serialize Google Translate requests and batch the title/description into a single call. This might make the initial translation slightly slower but much more reliable.

## Proposed Changes

### [Lemuroid App]

#### [MODIFY] [CheevosTranslator.kt](file:///home/baloreg/Lemuroid/lemuroid-app/src/main/java/com/swordfish/lemuroid/app/shared/cheevos/CheevosTranslator.kt)
- Add `SettingsManager` to the constructor to fetch the user-defined API key.
- Update Gemini endpoint to `v1beta/models/gemini-1.5-flash:generateContent`.
- Implement a `Mutex` to serialize Google Translate requests, preventing concurrent bursts that trigger 429.
- Optimize Google Translate by batching `title` and `description` into one request using a separator.
- Switch Google Translate `client` to `tw-ob` for better stability.

## Verification Plan

### Automated Tests
- I will check for compilation errors after the changes.
- Since this involves external network calls, I'll verify the logic by looking at the generated URLs and request handling.

### Manual Verification
- The user should try to translate achievements again.
- Check if "Gemini IA" or "Google" appears as the source instead of "Fallito".
- If IA still gives 404, verify the API key in Settings.
