import { api } from '../services/api.js';
import { buildGeneralEnquiryUrl } from '../services/whatsapp.js';
import { showToast } from '../components/toast.js';

export function renderContact() {
  const section = document.createElement('section');
  section.id = 'contact';
  section.className = 'section reveal-on-scroll';
  section.innerHTML = `
    <div class="container">
      <div class="split-layout">
        <div>
          <div class="eyebrow">Contact GENZ</div>
          <h2 class="section-title">TALK TO THE STUDIO</h2>
          <p class="section-subtitle" style="margin-top:16px;">
            Questions about sizing, bulk orders, fabric selection, or custom designs? Send a message or reach out directly on WhatsApp.
          </p>
          <div style="margin-top:24px;">
            <a href="${buildGeneralEnquiryUrl()}" target="_blank" rel="noopener" class="btn btn-outline">Open WhatsApp (+91 8248073438)</a>
          </div>
        </div>
        <div class="form-panel">
          <form id="contact-form" class="form-grid">
            <div class="field"><label>Full Name *</label><input name="fullName" required /></div>
            <div class="field"><label>Mobile Number</label><input name="mobileNumber" placeholder="+91 9876543210" /></div>
            <div class="field full"><label>Email *</label><input name="email" type="email" required /></div>
            <div class="field full"><label>Subject *</label><input name="subject" required /></div>
            <div class="field full"><label>Message *</label><textarea name="message" rows="3" required></textarea></div>
            <div class="field full"><button class="btn btn-primary" type="submit">Send Enquiry</button></div>
          </form>
          <div id="contact-feedback"></div>
        </div>
      </div>
    </div>
  `;

  const form = section.querySelector('#contact-form');
  const feedback = section.querySelector('#contact-feedback');
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    try {
      const res = await api.submitContact({
        fullName: String(fd.get('fullName')).trim(),
        mobileNumber: String(fd.get('mobileNumber') || '').trim(),
        email: String(fd.get('email')).trim(),
        subject: String(fd.get('subject')).trim(),
        message: String(fd.get('message')).trim()
      });
      feedback.innerHTML = `<div class="confirmation-box"><div class="eyebrow">Message Saved</div><p style="margin-top:6px;">Reference: <strong>${res.data.referenceCode}</strong></p><p class="status-note">Email notification status: ${res.data.notificationStatus}</p></div>`;
      form.reset();
      showToast('Enquiry sent.');
    } catch (err) {
      feedback.innerHTML = `<p class="field-error" style="margin-top:12px;">${err.message}</p>`;
    }
  });

  return section;
}
