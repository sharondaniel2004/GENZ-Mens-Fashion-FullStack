# Optional Meta WhatsApp Business Platform Webhook Setup

Click-to-chat (`https://wa.me/918248073438`) works immediately with zero credentials.

If you later want incoming messages sent directly to your WhatsApp Business number to be forwarded automatically to `sharondaniel24@gmail.com`, configure Meta's WhatsApp Business Platform:

1. Create an app in **Meta for Developers** and enable the **WhatsApp** product.
2. Obtain your **Phone Number ID**, **Permanent System User Access Token**, **App Secret**, and choose a **Verify Token**.
3. Expose your backend over HTTPS (e.g., behind a reverse proxy or ngrok for local testing).
4. Set the callback URL in Meta to `https://<your-domain>/api/webhooks/whatsapp` with your verify token.
5. Set these environment variables on your backend host (never in the frontend):
   ```bash
   META_WHATSAPP_ENABLED=true
   META_WHATSAPP_VERIFY_TOKEN=<your_verify_token>
   META_WHATSAPP_APP_SECRET=<your_app_secret>
   META_WHATSAPP_ACCESS_TOKEN=<your_access_token>
   META_WHATSAPP_PHONE_NUMBER_ID=<your_phone_number_id>
   ```
6. Note: `WhatsAppWebhookController.java` includes the `verifyHmacSha256` helper; wire it to a raw-body filter before accepting untrusted internet traffic in production.
