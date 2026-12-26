export const GENZ_WHATSAPP_NUMBER = '918248073438';

/**
 * Generates a WhatsApp click-to-chat URL with prefilled text.
 * Note: Clicking opens WhatsApp; the customer must tap Send inside WhatsApp.
 */
export function buildWhatsAppUrl(message) {
  const encoded = encodeURIComponent(message.trim());
  return `https://wa.me/${GENZ_WHATSAPP_NUMBER}?text=${encoded}`;
}

export function buildGeneralEnquiryUrl() {
  return buildWhatsAppUrl('Hello GENZ, I would like to enquire about your shirts and custom stitching services.');
}

export function buildProductEnquiryUrl(product, size = '', colour = '', qty = 1) {
  return buildWhatsAppUrl(
    `Hello GENZ, I am interested in: ${product.productName} (INR ${product.price})\n` +
    `Size: ${size || 'To be confirmed'}\n` +
    `Colour: ${colour || 'To be confirmed'}\n` +
    `Quantity: ${qty}`
  );
}

export function buildOrderEnquiryUrl(referenceCode, items, total) {
  const lines = items
    .map((i) => `- ${i.productName} | ${i.selectedSize} | ${i.selectedColour} | Qty ${i.quantity}`)
    .join('\n');
  return buildWhatsAppUrl(
    `Hello GENZ, I just submitted order enquiry ${referenceCode}.\n` +
    `${lines}\n` +
    `Estimated Total: INR ${total}`
  );
}

export function buildAppointmentWhatsAppUrl(apt) {
  return buildWhatsAppUrl(
    `Hello GENZ, I submitted a custom stitching appointment request.\n` +
    `Reference: ${apt.referenceCode}\n` +
    `Name: ${apt.fullName}\n` +
    `Style: ${apt.preferredShirtStyle}\n` +
    `Date: ${apt.preferredDate} | Time: ${apt.preferredTime}\n` +
    `Status: ${apt.status}`
  );
}
