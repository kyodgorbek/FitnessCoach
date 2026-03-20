# Required GitHub Secrets

Go to: Repository → Settings → Secrets and variables → Actions → New repository secret

| Secret | Description | Required For |
|---|---|---|
| `GROQ_API_KEY` | Your Groq API key from console.groq.com | CI + CD |
| `KEYSTORE_BASE64` | Base64-encoded release keystore: `base64 -i release.jks` | CD only |
| `KEY_ALIAS` | Keystore key alias | CD only |
| `KEY_PASSWORD` | Key password | CD only |
| `STORE_PASSWORD` | Keystore password | CD only |
| `PLAY_SERVICE_ACCOUNT_JSON` | Google Play service account JSON (for Play Store upload) | CD only |
