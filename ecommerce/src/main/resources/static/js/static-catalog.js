// Static catalog fallback used only when /api/* is unavailable (e.g. static Vercel preview)
export const STATIC_CATEGORIES = [
  { id: 1, name: 'Oversized Tees', slug: 'oversized-tees-men', gender: 'MEN', productCount: 3, imageUrl: 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80' },
  { id: 2, name: 'Cargo & Trousers', slug: 'cargo-trousers-men', gender: 'MEN', productCount: 1, imageUrl: 'https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=800&q=80' },
  { id: 3, name: 'Denim & Jackets', slug: 'denim-jackets-men', gender: 'MEN', productCount: 2, imageUrl: 'https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80' },
  { id: 4, name: 'Dresses & Co-ords', slug: 'dresses-coords-women', gender: 'WOMEN', productCount: 2, imageUrl: 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=80' },
  { id: 5, name: 'Crop Tops & Shirts', slug: 'crop-tops-women', gender: 'WOMEN', productCount: 3, imageUrl: 'https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=800&q=80' },
  { id: 6, name: 'Wide-Leg Denim', slug: 'wide-leg-denim-women', gender: 'WOMEN', productCount: 1, imageUrl: 'https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=800&q=80' },
  { id: 7, name: 'Streetwear Hoodies', slug: 'streetwear-hoodies-unisex', gender: 'UNISEX', productCount: 3, imageUrl: 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80' },
  { id: 8, name: 'Kids Streetwear & Gear', slug: 'kids-wear', gender: 'KIDS', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=800&q=80' },
  { id: 9, name: 'Trip & Travel', slug: 'trip-travel', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1501555088652-021faa106b9b?auto=format&fit=crop&w=800&q=80' },
  { id: 10, name: 'Festivals', slug: 'festivals-ethnic', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=800&q=80' },
  { id: 11, name: 'Marriage & Wedding', slug: 'marriage-wedding', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1519741497674-611481863552?auto=format&fit=crop&w=800&q=80' },
  { id: 12, name: 'Accessories', slug: 'accessories', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1523779917675-b6ed3a42a561?auto=format&fit=crop&w=800&q=80' },
  { id: 13, name: 'Sandals', slug: 'sandals', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=800&q=80' },
  { id: 14, name: 'Shoes', slug: 'shoes', gender: 'UNISEX', productCount: 4, imageUrl: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80' }
];

function prod(id, name, slug, brand, price, discountPercent, gender, categorySlug, categoryName, stockQuantity, sizes, colors, material, primaryImageUrl, description) {
  const effectivePrice = Math.round(price * (1 - discountPercent / 100));
  return {
    id, name, slug, brand, price, discountPercent, effectivePrice, gender,
    categorySlug, categoryName, stockQuantity, sizes, colors, material,
    primaryImageUrl, images: [{ id, imageUrl: primaryImageUrl, altText: name, primary: true, displayOrder: 0 }],
    description, featured: true, trending: true, active: true
  };
}

export const STATIC_PRODUCTS = [
  prod(1, 'Noir Heavyweight Boxy Tee', 'noir-heavyweight-boxy-tee', 'SHOPEVA STUDIO', 1299, 20, 'MEN', 'oversized-tees-men', 'Oversized Tees', 42, ['S','M','L','XL'], ['Obsidian Black','Chalk White'], '100% Combed Cotton (240 GSM)', 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80', '240 GSM combed cotton oversized boxy tee.'),
  prod(2, 'Utility Twill Overshirt', 'men-utility-overshirt-olive', 'SHOPEVA MEN', 2199, 20, 'MEN', 'oversized-tees-men', 'Oversized Tees', 24, ['S','M','L','XL'], ['Olive Drab','Charcoal'], '100% Cotton Twill', 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=80', 'Structured cotton-twill overshirt.'),
  prod(3, 'Tactical Parachute Cargo Pants', 'tactical-parachute-cargo-pants', 'SHOPEVA UTILITY', 2499, 25, 'MEN', 'cargo-trousers-men', 'Cargo & Trousers', 30, ['28','30','32','34'], ['Olive Khaki','Jet Black'], 'Cotton-Nylon Ripstop', 'https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=900&q=80', 'Relaxed utility cargos with bellows pockets.'),
  prod(4, 'Cropped Leather Moto Jacket', 'cropped-leather-moto-jacket', 'SHOPEVA ATELIER', 4999, 20, 'MEN', 'denim-jackets-men', 'Denim & Jackets', 14, ['S','M','L','XL'], ['Matte Black'], 'Premium Vegan Leather', 'https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=900&q=80', 'Boxy cropped vegan-leather moto jacket.'),

  prod(5, 'Satin Bias-Cut Slip Dress', 'satin-bias-cut-slip-dress', 'SHOPEVA ATELIER', 2899, 20, 'WOMEN', 'dresses-coords-women', 'Dresses & Co-ords', 25, ['XS','S','M','L'], ['Champagne','Black'], 'Viscose Satin', 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=900&q=80', 'Fluid bias-cut midi slip dress.'),
  prod(6, 'Cropped Ribbed Knit Cardigan', 'women-ribbed-knit-cardigan', 'SHOPEVA WOMEN', 1899, 25, 'WOMEN', 'crop-tops-women', 'Crop Tops & Shirts', 26, ['XS','S','M','L'], ['Buttercream','Rose'], 'Cotton-Modal Knit', 'https://images.unsplash.com/photo-1434389677669-e08b4cac3105?auto=format&fit=crop&w=900&q=80', 'Soft-touch fine-ribbed button cardigan.'),
  prod(7, 'Crisp Poplin Cropped Shirt', 'crisp-poplin-cropped-shirt', 'SHOPEVA STUDIO', 1699, 15, 'WOMEN', 'crop-tops-women', 'Crop Tops & Shirts', 40, ['XS','S','M','L'], ['Optic White','Sky Blue'], '100% Cotton Poplin', 'https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=900&q=80', 'Architectural cropped button-down.'),
  prod(8, '90s Wide-Leg Vintage Jeans', '90s-wide-leg-vintage-jeans', 'SHOPEVA DENIM', 2699, 20, 'WOMEN', 'wide-leg-denim-women', 'Wide-Leg Denim', 32, ['26','28','30','32'], ['Vintage Blue'], '100% Cotton Denim', 'https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=900&q=80', 'High-rise 90s wide-leg denim.'),

  prod(9, 'Junior Cloud Cotton Tee', 'junior-cloud-cotton-tee', 'SHOPEVA KIDS', 799, 20, 'KIDS', 'kids-wear', 'Kids Streetwear & Gear', 35, ['4-5Y','6-7Y','8-9Y','10-12Y'], ['Sky Blue','Cream'], '100% Organic Cotton', 'https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80', 'Soft breathable organic cotton tee for kids.'),
  prod(10, 'Kids Cozy Fleece Hoodie', 'kids-cozy-fleece-hoodie', 'SHOPEVA KIDS', 1499, 15, 'KIDS', 'kids-wear', 'Kids Streetwear & Gear', 28, ['4-5Y','6-7Y','8-9Y','10-12Y'], ['Mustard','Navy'], '320 GSM Cotton Fleece', 'https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&w=900&q=80', 'Warm brushed fleece pullover hoodie.'),
  prod(11, 'Kids Denim Play Set', 'kids-denim-play-overalls', 'SHOPEVA KIDS', 1699, 25, 'KIDS', 'kids-wear', 'Kids Streetwear & Gear', 22, ['4-5Y','6-7Y','8-9Y','10-12Y'], ['Classic Indigo'], '98% Cotton 2% Elastane', 'https://images.unsplash.com/photo-1518831959646-742c3a14ebf7?auto=format&fit=crop&w=900&q=80', 'Durable stretch-denim casual set.'),
  prod(12, 'Kids Explorer Mini Backpack', 'kids-explorer-mini-backpack', 'SHOPEVA KIDS', 1199, 10, 'KIDS', 'kids-wear', 'Kids Streetwear & Gear', 30, ['ONE SIZE'], ['Tangerine','Jet Black'], 'Recycled Poly', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80', 'Lightweight water-resistant backpack.'),

  prod(13, 'Packable Trip Windbreaker', 'packable-trip-windbreaker', 'SHOPEVA TRAVEL', 2299, 15, 'UNISEX', 'trip-travel', 'Trip & Travel', 25, ['S','M','L','XL'], ['Cobalt','Olive'], 'Ripstop Nylon', 'https://images.unsplash.com/photo-1544441893-675973e31985?auto=format&fit=crop&w=900&q=80', 'Ultralight packable travel windbreaker.'),
  prod(14, 'Weekender Travel Duffel', 'weekender-travel-duffel', 'SHOPEVA TRAVEL', 2799, 20, 'UNISEX', 'trip-travel', 'Trip & Travel', 18, ['ONE SIZE'], ['Charcoal','Tan'], 'Heavy Canvas', 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80', 'Cabin-approved 40L travel duffel bag.'),
  prod(15, 'Breeze Resort Linen Shirt', 'breeze-resort-linen-shirt', 'SHOPEVA TRAVEL', 1699, 10, 'MEN', 'trip-travel', 'Trip & Travel', 30, ['S','M','L','XL'], ['Ivory','Sage'], '100% Linen', 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=900&q=80', 'Relaxed Cuban-collar linen shirt.'),
  prod(16, 'Wanderer Cargo Shorts', 'wanderer-cargo-shorts', 'SHOPEVA TRAVEL', 1399, 15, 'UNISEX', 'trip-travel', 'Trip & Travel', 28, ['S','M','L','XL'], ['Khaki','Slate'], 'Nylon Spandex', 'https://images.unsplash.com/photo-1591195853828-11db59a44f6b?auto=format&fit=crop&w=900&q=80', 'Quick-dry stretch travel shorts.'),

  prod(17, 'Festive Embroidered Kurta', 'festive-embroidered-kurta-set', 'SHOPEVA ETHNIC', 2499, 25, 'MEN', 'festivals-ethnic', 'Festivals', 22, ['S','M','L','XL'], ['Marigold','Ivory'], 'Silk Cotton Blend', 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80', 'Breathable silk-blend festive kurta.'),
  prod(18, 'Festive Mirror-Work Tunic Set', 'festive-mirrorwork-anarkali', 'SHOPEVA ETHNIC', 3299, 20, 'WOMEN', 'festivals-ethnic', 'Festivals', 16, ['XS','S','M','L'], ['Crimson','Teal'], 'Georgette', 'https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=900&q=80', 'Flared festive ethnic set with mirror accents.'),
  prod(19, 'Jacquard Festive Nehru Jacket', 'festive-nehru-jacket', 'SHOPEVA ETHNIC', 2199, 15, 'MEN', 'festivals-ethnic', 'Festivals', 20, ['S','M','L','XL'], ['Midnight Blue','Wine'], 'Woven Jacquard', 'https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80', 'Structured bandhgala waistcoat.'),
  prod(20, 'Kids Festive Kurta Set', 'kids-festive-ethnic-set', 'SHOPEVA KIDS', 1499, 20, 'KIDS', 'festivals-ethnic', 'Festivals', 24, ['4-5Y','6-7Y','8-9Y'], ['Saffron','Royal Blue'], 'Cotton Silk', 'https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80', 'Soft cotton-silk kids festive kurta set.'),

  prod(21, 'Royal Ivory Wedding Sherwani', 'royal-ivory-sherwani', 'SHOPEVA COUTURE', 6999, 20, 'MEN', 'marriage-wedding', 'Marriage & Wedding', 10, ['S','M','L','XL'], ['Ivory','Champagne'], 'Raw Silk', 'https://images.unsplash.com/photo-1594938298603-c8148c4dae35?auto=format&fit=crop&w=900&q=80', 'Tailored wedding sherwani with antique buttons.'),
  prod(22, 'Sequined Bridal & Reception Lehenga', 'sequined-wedding-lehenga', 'SHOPEVA COUTURE', 7499, 25, 'WOMEN', 'marriage-wedding', 'Marriage & Wedding', 8, ['XS','S','M','L'], ['Blush Rose','Gold'], 'Silk Net', 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=900&q=80', 'Hand-embellished reception lehenga.'),
  prod(23, 'Midnight Velvet Tuxedo Blazer', 'tailored-wedding-tuxedo', 'SHOPEVA COUTURE', 4999, 15, 'MEN', 'marriage-wedding', 'Marriage & Wedding', 14, ['S','M','L','XL'], ['Midnight Black'], 'Velvet Blend', 'https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80', 'Slim-fit satin-lapel tuxedo blazer.'),
  prod(24, 'Pastel Floral Organza Saree', 'pastel-organza-saree', 'SHOPEVA COUTURE', 4299, 20, 'WOMEN', 'marriage-wedding', 'Marriage & Wedding', 12, ['ONE SIZE'], ['Lilac','Peach'], 'Pure Organza', 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80', 'Hand-painted pastel organza saree.'),

  prod(25, 'Minimalist Leather Crossbody', 'leather-crossbody-bag', 'SHOPEVA ACC', 1799, 20, 'UNISEX', 'accessories', 'Accessories', 30, ['ONE SIZE'], ['Espresso','Black'], 'Vegan Leather', 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=900&q=80', 'Compact everyday sling bag.'),
  prod(26, 'Retro UV400 Sunglasses', 'retro-aviator-sunglasses', 'SHOPEVA ACC', 999, 25, 'UNISEX', 'accessories', 'Accessories', 40, ['ONE SIZE'], ['Tortoise','Black'], 'Bio-Acetate', 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=900&q=80', 'Acetate frame polarized sunglasses.'),
  prod(27, 'Washed Street Baseball Cap', 'heavy-canvas-cap', 'SHOPEVA ACC', 699, 15, 'UNISEX', 'accessories', 'Accessories', 45, ['ONE SIZE'], ['Charcoal','Olive'], '100% Cotton Twill', 'https://images.unsplash.com/photo-1588850561407-ed78c282e89b?auto=format&fit=crop&w=900&q=80', '6-panel pigment-dyed cotton cap.'),
  prod(28, 'Chronograph Matte Steel Watch', 'classic-chronograph-watch', 'SHOPEVA ACC', 2999, 20, 'UNISEX', 'accessories', 'Accessories', 18, ['ONE SIZE'], ['Matte Black'], '316L Stainless Steel', 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80', 'Water-resistant minimalist watch.'),

  prod(29, 'Cloud Foam Street Slides', 'cloud-foam-slides', 'SHOPEVA FOOTWEAR', 899, 20, 'UNISEX', 'sandals', 'Sandals', 40, ['UK 6','UK 7','UK 8','UK 9'], ['Bone','Black'], 'Dual-Density EVA', 'https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=900&q=80', 'Ultra-cushioned contoured EVA slides.'),
  prod(30, 'Tan Leather Buckle Sandals', 'tan-leather-sandals', 'SHOPEVA FOOTWEAR', 1699, 15, 'UNISEX', 'sandals', 'Sandals', 25, ['UK 6','UK 7','UK 8','UK 9'], ['Tan','Espresso'], 'Leather & Cork', 'https://images.unsplash.com/photo-1562273138-f46be4ebdf33?auto=format&fit=crop&w=900&q=80', 'Ergonomic cork-footbed sandals.'),
  prod(31, 'Strappy Block Heel Sandals', 'strappy-block-heel-sandals', 'SHOPEVA FOOTWEAR', 1999, 25, 'WOMEN', 'sandals', 'Sandals', 20, ['UK 4','UK 5','UK 6','UK 7'], ['Champagne','Black'], 'Vegan Suede', 'https://images.unsplash.com/photo-1543163521-1bf539c55dd2?auto=format&fit=crop&w=900&q=80', 'Cushioned 2.5-inch block heel sandals.'),
  prod(32, 'Kids Adventure Grip Sandals', 'kids-velcro-sport-sandals', 'SHOPEVA KIDS', 999, 15, 'KIDS', 'sandals', 'Sandals', 30, ['UK 1','UK 2','UK 3','UK 4'], ['Navy/Lime'], 'EVA & Mesh', 'https://images.unsplash.com/photo-1560769629-975ec94e6a86?auto=format&fit=crop&w=900&q=80', 'Quick-dry cushioned kids sandals.'),

  prod(33, 'Chunky Retro Street Sneakers', 'chunky-retro-sneakers', 'SHOPEVA FOOTWEAR', 3499, 25, 'UNISEX', 'shoes', 'Shoes', 24, ['UK 6','UK 7','UK 8','UK 9'], ['White/Crimson','Triple Black'], 'Suede & Mesh', 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80', 'Layered suede & mesh low-top sneakers.'),
  prod(34, 'Knit Runner Pro Sneakers', 'knit-runner-pro-shoes', 'SHOPEVA FOOTWEAR', 2999, 20, 'UNISEX', 'shoes', 'Shoes', 28, ['UK 6','UK 7','UK 8','UK 9'], ['Volt Grey'], 'Engineered Knit', 'https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=900&q=80', 'Featherweight sock-knit running shoes.'),
  prod(35, 'Suede Chelsea Boots', 'suede-chelsea-boots', 'SHOPEVA FOOTWEAR', 3899, 15, 'MEN', 'shoes', 'Shoes', 15, ['UK 7','UK 8','UK 9','UK 10'], ['Sand Suede'], 'Genuine Suede', 'https://images.unsplash.com/photo-1638247025967-b4e38f787b76?auto=format&fit=crop&w=900&q=80', 'Classic ankle Chelsea boots.'),
  prod(36, 'High-Top Canvas Kicks', 'high-top-canvas-kicks', 'SHOPEVA FOOTWEAR', 2199, 20, 'UNISEX', 'shoes', 'Shoes', 32, ['UK 5','UK 6','UK 7','UK 8'], ['Off-White','Black'], '14oz Organic Canvas', 'https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=900&q=80', 'Vulcanized rubber-sole high-top sneakers.')
];

export function resolveStaticCatalog(path) {
  const [pathname, queryStr] = path.split('?');
  const params = new URLSearchParams(queryStr || '');

  if (pathname === '/categories') {
    const g = params.get('gender');
    return g ? STATIC_CATEGORIES.filter(c => c.gender === g || c.gender === 'UNISEX') : STATIC_CATEGORIES;
  }

  if (pathname === '/products/featured') return STATIC_PRODUCTS.slice(0, 8);
  if (pathname === '/products/trending') return STATIC_PRODUCTS.slice(4, 12);

  if (pathname.startsWith('/products/')) {
    const slug = decodeURIComponent(pathname.replace('/products/', ''));
    return STATIC_PRODUCTS.find(p => p.slug === slug) || STATIC_PRODUCTS[0];
  }

  if (pathname === '/products') {
    let list = [...STATIC_PRODUCTS];
    const gender = params.get('gender');
    const cat = params.get('category');
    const q = (params.get('q') || '').trim().toLowerCase();
    const sort = params.get('sort') || 'newest';
    const size = Number(params.get('size') || 20);

    if (gender) list = list.filter(p => p.gender === gender || p.gender === 'UNISEX');
    if (cat) list = list.filter(p => p.categorySlug === cat);
    if (q) list = list.filter(p => p.name.toLowerCase().includes(q) || p.brand.toLowerCase().includes(q) || p.categoryName.toLowerCase().includes(q));
    if (sort === 'discount') list.sort((a, b) => b.discountPercent - a.discountPercent);
    else if (sort === 'price_asc') list.sort((a, b) => a.effectivePrice - b.effectivePrice);
    else if (sort === 'price_desc') list.sort((a, b) => b.effectivePrice - a.effectivePrice);
    else list.sort((a, b) => b.id - a.id);

    return { content: list.slice(0, size), totalElements: list.length };
  }

  return null;
}
