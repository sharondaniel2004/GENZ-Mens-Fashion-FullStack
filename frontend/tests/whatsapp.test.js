import test from 'node:test';
import assert from 'node:assert/strict';
import {
  GENZ_WHATSAPP_NUMBER,
  buildGeneralEnquiryUrl,
  buildProductEnquiryUrl,
  buildAppointmentWhatsAppUrl
} from '../src/services/whatsapp.js';

test('general enquiry URL targets official GENZ WhatsApp number', () => {
  const url = buildGeneralEnquiryUrl();
  assert.ok(url.startsWith(`https://wa.me/${GENZ_WHATSAPP_NUMBER}?text=`));
  assert.ok(url.includes('GENZ'));
});

test('product enquiry URL includes product name, size, colour, and quantity', () => {
  const url = buildProductEnquiryUrl(
    { productName: 'Heavyweight Oversized Shirt', price: 1499 },
    'L',
    'Obsidian Black',
    2
  );
  const decoded = decodeURIComponent(url);
  assert.ok(decoded.includes('Heavyweight Oversized Shirt'));
  assert.ok(decoded.includes('Size: L'));
  assert.ok(decoded.includes('Colour: Obsidian Black'));
  assert.ok(decoded.includes('Quantity: 2'));
});

test('appointment WhatsApp URL includes reference code and status', () => {
  const url = buildAppointmentWhatsAppUrl({
    referenceCode: 'GNZ-APT-260101-AB12CD',
    fullName: 'Arjun',
    preferredShirtStyle: 'Oversized Shirt',
    preferredDate: '2026-12-30',
    preferredTime: '03:00 PM',
    status: 'PENDING'
  });
  const decoded = decodeURIComponent(url);
  assert.ok(decoded.includes('GNZ-APT-260101-AB12CD'));
  assert.ok(decoded.includes('Status: PENDING'));
});
