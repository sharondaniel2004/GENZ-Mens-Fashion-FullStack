import { api } from '../services/api.js';
import { buildAppointmentWhatsAppUrl } from '../services/whatsapp.js';
import { showToast } from '../components/toast.js';

export function renderCustomStitching() {
  const today = new Date().toISOString().split('T')[0];
  const section = document.createElement('section');
  section.id = 'custom-stitching';
  section.className = 'section reveal-on-scroll';
  section.innerHTML = `
    <div class="container">
      <div class="split-layout">
        <div>
          <div class="eyebrow">Bespoke Studio Service</div>
          <h2 class="section-title">CUSTOM STITCHING APPOINTMENTS</h2>
          <p class="section-subtitle" style="margin-top:16px;">
            Submit your preferred shirt style, fabric, collar, sleeve, and measurements. Requests are stored in MySQL as <strong>PENDING</strong> and confirmed only after review by GENZ.
          </p>
          <div style="margin-top:28px; display:flex; flex-direction:column; gap:12px; color:var(--color-silver); font-size:0.9rem;">
            <div>Location: Coimbatore, Tamil Nadu, India</div>
            <div>Email Notification Target: sharondaniel24@gmail.com</div>
            <div>WhatsApp Desk: +91 8248073438</div>
          </div>
        </div>

        <div class="form-panel">
          <form id="appointment-form" class="form-grid" novalidate>
            <div class="field">
              <label for="apt-name">Full Name *</label>
              <input id="apt-name" name="fullName" required />
            </div>
            <div class="field">
              <label for="apt-mobile">Mobile Number *</label>
              <input id="apt-mobile" name="mobileNumber" placeholder="+91 9876543210" required />
            </div>
            <div class="field full">
              <label for="apt-email">Email *</label>
              <input id="apt-email" name="email" type="email" required />
            </div>
            <div class="field">
              <label for="apt-style">Preferred Shirt Style *</label>
              <select id="apt-style" name="preferredShirtStyle" required>
                <option value="Oversized Shirt">Oversized Shirt</option>
                <option value="Streetwear Overshirt">Streetwear Overshirt</option>
                <option value="Casual Shirt">Casual Shirt</option>
                <option value="Formal Tailored Shirt">Formal Tailored Shirt</option>
                <option value="Custom Design">Custom Design</option>
              </select>
            </div>
            <div class="field">
              <label for="apt-fabric">Fabric Preference</label>
              <input id="apt-fabric" name="fabricPreference" placeholder="e.g. Heavyweight Cotton, Linen" />
            </div>
            <div class="field">
              <label for="apt-collar">Collar Preference</label>
              <select id="apt-collar" name="collarPreference">
                <option value="Spread Collar">Spread Collar</option>
                <option value="Camp Collar">Camp Collar</option>
                <option value="Mandarin Collar">Mandarin Collar</option>
                <option value="Classic Point Collar">Classic Point Collar</option>
              </select>
            </div>
            <div class="field">
              <label for="apt-sleeve">Sleeve Preference</label>
              <select id="apt-sleeve" name="sleevePreference">
                <option value="Full Sleeve">Full Sleeve</option>
                <option value="Half Sleeve">Half Sleeve</option>
                <option value="Drop-Shoulder Half">Drop-Shoulder Half</option>
              </select>
            </div>
            <div class="field">
              <label for="apt-date">Preferred Date *</label>
              <input id="apt-date" name="preferredDate" type="date" min="${today}" required />
            </div>
            <div class="field">
              <label for="apt-time">Preferred Time *</label>
              <select id="apt-time" name="preferredTime" required>
                <option value="10:30 AM">10:30 AM</option>
                <option value="12:00 PM">12:00 PM</option>
                <option value="03:00 PM">03:00 PM</option>
                <option value="05:00 PM">05:00 PM</option>
                <option value="06:30 PM">06:30 PM</option>
              </select>
            </div>
            <div class="field full">
              <label for="apt-measurements">Measurements (Optional)</label>
              <textarea id="apt-measurements" name="measurements" rows="2" placeholder="Chest, shoulder, sleeve length, shirt length (in inches)"></textarea>
            </div>
            <div class="field full">
              <label for="apt-notes">Additional Requirements</label>
              <textarea id="apt-notes" name="additionalRequirements" rows="2" placeholder="Fit notes, pocket style, colour inspiration..."></textarea>
            </div>
            <div class="field full">
              <button class="btn btn-primary" type="submit" id="apt-submit-btn">Request Appointment</button>
            </div>
          </form>
          <div id="apt-feedback"></div>
        </div>
      </div>
    </div>
  `;

  const form = section.querySelector('#appointment-form');
  const feedback = section.querySelector('#apt-feedback');
  let idempotencyKey = crypto.randomUUID ? crypto.randomUUID() : String(Date.now());

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    const chosenDate = String(fd.get('preferredDate') || '');
    if (!chosenDate || chosenDate < today) {
      feedback.innerHTML = `<p class="field-error" style="margin-top:12px;">Please choose today or a future date.</p>`;
      return;
    }

    const btn = section.querySelector('#apt-submit-btn');
    btn.disabled = true;
    btn.textContent = 'Submitting...';
    feedback.innerHTML = '';

    try {
      const payload = {
        idempotencyKey,
        fullName: String(fd.get('fullName')).trim(),
        mobileNumber: String(fd.get('mobileNumber')).trim(),
        email: String(fd.get('email')).trim(),
        preferredShirtStyle: String(fd.get('preferredShirtStyle')),
        fabricPreference: String(fd.get('fabricPreference') || '').trim(),
        collarPreference: String(fd.get('collarPreference') || ''),
        sleevePreference: String(fd.get('sleevePreference') || ''),
        measurements: String(fd.get('measurements') || '').trim(),
        preferredDate: chosenDate,
        preferredTime: String(fd.get('preferredTime')),
        additionalRequirements: String(fd.get('additionalRequirements') || '').trim()
      };

      const res = await api.createAppointment(payload);
      const apt = res.data;
      const waUrl = buildAppointmentWhatsAppUrl(apt);

      let mailNote = `Email notification: ${apt.notificationStatus}`;
      if (apt.notificationStatus === 'SKIPPED_UNCONFIGURED') {
        mailNote = 'Appointment saved to MySQL. Email notification skipped because SMTP credentials are not configured yet.';
      } else if (apt.notificationStatus === 'FAILED') {
        mailNote = 'Appointment saved to MySQL, but email notification failed. GENZ admin can retry from the dashboard.';
      }

      feedback.innerHTML = `
        <div class="confirmation-box">
          <div class="eyebrow">Request Received — Pending Review</div>
          <p style="margin-top:8px;">Reference Code: <strong>${apt.referenceCode}</strong></p>
          <p class="status-note">${mailNote}</p>
          <a class="btn btn-outline btn-sm" style="margin-top:14px;" href="${waUrl}" target="_blank" rel="noopener">Send Details via WhatsApp</a>
        </div>
      `;
      form.reset();
      idempotencyKey = crypto.randomUUID ? crypto.randomUUID() : String(Date.now());
      showToast(`Appointment request ${apt.referenceCode} saved.`);
    } catch (err) {
      const detailText = err.details ? Object.values(err.details).join(' | ') : err.message;
      feedback.innerHTML = `<p class="field-error" style="margin-top:14px;">${detailText}</p>`;
      showToast(err.message || 'Submission failed.', 'error');
    } finally {
      btn.disabled = false;
      btn.textContent = 'Request Appointment';
    }
  });

  return section;
}
