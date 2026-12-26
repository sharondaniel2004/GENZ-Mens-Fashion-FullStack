export function renderEditorial() {
  const wrap = document.createElement('div');
  wrap.innerHTML = `
    <div class="brand-band" aria-hidden="true">
      <div class="brand-band-track">
        <span>GENZ</span><span class="accent">/</span>
        <span>ORIGINAL SHIRTS</span><span class="accent">/</span>
        <span>CUSTOM STITCHING</span><span class="accent">/</span>
        <span>COIMBATORE</span><span class="accent">/</span>
        <span>NOT MADE TO BLEND IN</span><span class="accent">/</span>
        <span>GENZ</span><span class="accent">/</span>
        <span>ORIGINAL SHIRTS</span><span class="accent">/</span>
        <span>CUSTOM STITCHING</span><span class="accent">/</span>
        <span>COIMBATORE</span><span class="accent">/</span>
        <span>NOT MADE TO BLEND IN</span><span class="accent">/</span>
      </div>
    </div>
    <section id="atelier" class="section reveal-on-scroll">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">The GENZ Standard</div>
            <h2 class="section-title">BUILT FOR SHARP SILHOUETTES</h2>
          </div>
          <p class="section-subtitle">
            Every shirt enquiry and custom stitching appointment connects directly to our Spring Boot API and MySQL database.
          </p>
        </div>
        <div class="editorial-grid">
          <article class="editorial-card">
            <div class="editorial-num">01</div>
            <h3>Original Silhouettes</h3>
            <p>Oversized drop-shoulders, clean camp collars, monochrome streetwear, and tailored formal cuts.</p>
          </article>
          <article class="editorial-card">
            <div class="editorial-num">02</div>
            <h3>Personalised Measurements</h3>
            <p>Book a one-on-one session in Coimbatore to pick fabric, collar structure, sleeve length, and fit.</p>
          </article>
          <article class="editorial-card">
            <div class="editorial-num">03</div>
            <h3>Direct Confirmation</h3>
            <p>Every request receives a tracked reference code. Confirmations happen personally after studio review.</p>
          </article>
        </div>
      </div>
    </section>
  `;
  return wrap;
}
