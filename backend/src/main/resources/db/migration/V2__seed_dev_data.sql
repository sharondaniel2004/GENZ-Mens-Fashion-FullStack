-- =============================================================================
-- GENZ Men's Fashion & Custom Stitching
-- Flyway Migration V2: CLEARLY MARKED SAMPLE DEVELOPMENT DATA
--
-- IMPORTANT:
-- Every row below has is_sample = TRUE. These are development catalog entries
-- so the frontend and API can be demonstrated immediately. Replace or edit them
-- inside the GENZ Admin Dashboard with your real studio photography and pricing.
-- No fake reviews, fake discounts, or fake sales figures are included.
-- Admin accounts are NEVER seeded with plain-text passwords in SQL; set
-- GENZ_ADMIN_EMAIL and GENZ_ADMIN_PASSWORD in your environment variables.
-- =============================================================================

INSERT INTO products (sku, product_name, description, category, price, available_sizes, available_colours, image_url, is_sample, active)
VALUES
    ('GNZ-OVR-001', 'Sample: Drop-Shoulder Heavyweight Oversized Shirt', 'Sample development entry. Boxy architectural silhouette cut for everyday Gen-Z layering. Replace description and photography in Admin Dashboard.', 'OVERSIZED', 1499.00, 'S,M,L,XL,XXL', 'Obsidian Black,Off-White,Slate Charcoal', '/images/shirt-oversized.svg', TRUE, TRUE),
    ('GNZ-STR-002', 'Sample: Utility Pocket Streetwear Overshirt', 'Sample development entry. Structured twin-pocket overshirt designed for monochrome streetwear styling. Update pricing and fabric specs in Admin.', 'STREETWEAR', 1799.00, 'S,M,L,XL', 'Graphite,Matte Black,Olive Stone', '/images/shirt-streetwear.svg', TRUE, TRUE),
    ('GNZ-CAS-003', 'Sample: Relaxed Cotton Camp-Collar Shirt', 'Sample development entry. Breathable daily-wear casual shirt with an open camp collar and minimal tonal placket.', 'CASUAL', 1299.00, 'S,M,L,XL,XXL', 'Off-White,Sand,Midnight Black', '/images/shirt-casual.svg', TRUE, TRUE),
    ('GNZ-FRM-004', 'Sample: Sharp-Collar Monochrome Formal Shirt', 'Sample development entry. Clean-line tailored formal shirt intended for office and evening wear with minimal topstitching.', 'FORMAL', 1699.00, '38,40,42,44', 'Crisp Off-White,Jet Black,Charcoal', '/images/shirt-formal.svg', TRUE, TRUE),
    ('GNZ-PRM-005', 'Sample: Studio Edition Structured Shirt', 'Sample development entry. Heavyweight premium weave shirt featuring matte concealed buttons and crisp cuff geometry.', 'PREMIUM', 2199.00, 'S,M,L,XL', 'Obsidian Black,Chalk White', '/images/shirt-premium.svg', TRUE, TRUE),
    ('GNZ-CST-006', 'Sample: Bespoke Custom-Stitched Signature Shirt', 'Sample development entry. Made-to-measure shirt crafted from your selected fabric, collar, cuff, and fit specifications at our Coimbatore studio.', 'CUSTOM', 2499.00, 'Custom Fit', 'Custom Fabric Selection', '/images/shirt-custom.svg', TRUE, TRUE);
