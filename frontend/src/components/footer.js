import { buildGeneralEnquiryUrl } from '../services/whatsapp.js';

export function renderFooter() {
  const footer = document.createElement('footer');
  footer.className = 'site-footer';
  footer.innerHTML = `
    <div class="container">
      <div class="footer-grid">
        <div>
          <div class="brand-mark"><span>GENZ</span><span class="brand-dot"></span></div>
          <p class="section-subtitle" style="margin-top:14px;">
            Modern men's fashion crafted in Coimbatore, Tamil Nadu. Original shirts and bespoke custom stitching built around your fit.
          </p>
        </div>
        <div>
          <div class="eyebrow">Explore</div>
          <ul style="list-style:none; margin-top:14px; display:flex; flex-direction:column; gap:10px; color:var(--color-silver); font-size:0.9rem;">
            <li><a href="#catalogue">Shirt Catalogue</a></li>
            <li><a href="#custom-stitching">Custom Stitching</a></li>
            <li><a href="#contact">Contact Studio</a></li>
            <li><a href="#admin">Admin Dashboard</a></li>
          </ul>
        </div>
        <div>
          <div class="eyebrow">Direct Studio Contact</div>
          <ul style="list-style:none; margin-top:14px; display:flex; flex-direction:column; gap:10px; color:var(--color-silver); font-size:0.9rem;">
            <li>Coimbatore, Tamil Nadu, India</li>
            <li><a href="mailto:sharondaniel24@gmail.com">sharondaniel24@gmail.com</a></li>
            <li><a href="${buildGeneralEnquiryUrl()}" target="_blank" rel="noopener">WhatsApp: +91 8248073438</a></li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <span>&copy; ${new Date().getFullYear()} GENZ Men's Fashion.</span>
        <span>Built with Java 21, Spring Boot 3, MySQL, Vite &amp; Three.js</span>
      </div>
    </div>
  `;
  return footer;
}
