import { buildGeneralEnquiryUrl } from '../services/whatsapp.js';

export function renderHero() {
  const section = document.createElement('section');
  section.id = 'hero';
  section.className = 'hero-section';
  section.innerHTML = `
    <div id="hero-canvas-wrap" aria-hidden="true"></div>
    <div class="container hero-overlay">
      <div class="hero-copy">
        <div class="eyebrow">Coimbatore, Tamil Nadu // Original Men's Fashion</div>
        <h1 class="hero-headline">NOT MADE TO BLEND IN.</h1>
        <div class="hero-subline">WEAR YOUR GENERATION.</div>
        <p class="hero-desc">
          Modern men's fashion. Original GENZ shirts. Custom fits made around your style.
        </p>
        <div class="hero-ctas">
          <a href="#catalogue" class="btn btn-primary">Explore Shirts</a>
          <a href="#custom-stitching" class="btn btn-outline">Book Custom Stitching</a>
          <a href="${buildGeneralEnquiryUrl()}" target="_blank" rel="noopener" class="btn btn-ghost">WhatsApp Studio</a>
        </div>
      </div>
    </div>
    <div class="hero-scroll-hint">Scroll to rotate garment</div>
  `;
  return section;
}
