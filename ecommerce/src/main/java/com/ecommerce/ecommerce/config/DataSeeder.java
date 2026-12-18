package com.ecommerce.ecommerce.config;

import com.ecommerce.ecommerce.entity.*;
import com.ecommerce.ecommerce.entity.enums.Gender;
import com.ecommerce.ecommerce.entity.enums.Role;
import com.ecommerce.ecommerce.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            CartRepository cartRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        if (categoryRepository.count() == 0) {
            seedCatalog();
        }
        seedKidsIfMissing();
        seedExtraSectionProductsIfMissing();
        seedLifestyleAndOccasionSections();
        migrateBrandNamesToShopeva();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmailIgnoreCase("admin@slikk.in")) {
            User admin = new User();
            admin.setFullName("Slikk Admin");
            admin.setEmail("admin@slikk.in");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setPhone("+91 9876543210");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            admin = userRepository.save(admin);

            Cart c = new Cart();
            c.setUser(admin);
            cartRepository.save(c);
        }

        if (!userRepository.existsByEmailIgnoreCase("riya@slikk.in")) {
            User customer = new User();
            customer.setFullName("Riya Sharma");
            customer.setEmail("riya@slikk.in");
            customer.setPasswordHash(passwordEncoder.encode("Customer@123"));
            customer.setPhone("+91 9123456780");
            customer.setRole(Role.CUSTOMER);
            customer.setActive(true);
            customer = userRepository.save(customer);

            Cart c = new Cart();
            c.setUser(customer);
            cartRepository.save(c);
        }
    }

    private void seedCatalog() {
        Category menTees = saveCategory("Oversized Tees", "oversized-tees-men", Gender.MEN,
                "Drop-shoulder boxy silhouettes in heavyweight 240 GSM cotton.",
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80");
        Category menCargos = saveCategory("Cargo & Trousers", "cargo-trousers-men", Gender.MEN,
                "Utility cargos and relaxed pleated trousers built for movement.",
                "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=800&q=80");
        Category menJackets = saveCategory("Denim & Jackets", "denim-jackets-men", Gender.MEN,
                "Structured varsity bombers, cropped denim, and utility overshirts.",
                "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80");
        Category womenDresses = saveCategory("Dresses & Co-ords", "dresses-coords-women", Gender.WOMEN,
                "Ribbed bodycons, satin slip dresses, and matching street co-ord sets.",
                "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=80");
        Category womenTops = saveCategory("Crop Tops & Shirts", "crop-tops-women", Gender.WOMEN,
                "Corset tops, crisp poplin shirts, and effortless everyday layers.",
                "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=800&q=80");
        Category womenDenim = saveCategory("Wide-Leg Denim", "wide-leg-denim-women", Gender.WOMEN,
                "High-rise relaxed jeans, baggy cargos, and tailored trousers.",
                "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=800&q=80");
        Category unisexHoodies = saveCategory("Streetwear Hoodies", "streetwear-hoodies-unisex", Gender.UNISEX,
                "420 GSM French terry hoodies and washed zip-ups.",
                "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80");

        saveProduct(
                "Noir Heavyweight Boxy Tee", "noir-heavyweight-boxy-tee", "SLIKK STUDIO",
                "Crafted from 240 GSM combed cotton with a dropped shoulder and thick ribbed neckline. Pre-shrunk for a clean street drape.",
                new BigDecimal("1299.00"), 20, Gender.MEN, menTees, 42,
                "S,M,L,XL", "Obsidian Black,Chalk White,Espresso", "100% Combed Cotton (240 GSM)",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Acid-Wash Graphic Drop Tee", "acid-wash-graphic-drop-tee", "SLIKK DROP",
                "Vintage enzyme-washed oversized tee featuring tonal back typography and raw-edge hem detailing.",
                new BigDecimal("1499.00"), 15, Gender.MEN, menTees, 28,
                "S,M,L,XL", "Charcoal Wash,Washed Olive", "100% Organic Cotton",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1503341504253-dff4815485f1?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Tactical Parachute Cargo Pants", "tactical-parachute-cargo-pants", "SLIKK UTILITY",
                "Relaxed-fit utility cargos with gusseted bellows pockets, adjustable ankle toggles, and articulated knees.",
                new BigDecimal("2499.00"), 25, Gender.MEN, menCargos, 30,
                "28,30,32,34,36", "Olive Khaki,Jet Black,Stone", "Cotton-Nylon Ripstop",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Cropped Leather Moto Jacket", "cropped-leather-moto-jacket", "SLIKK ATELIER",
                "Boxy cropped vegan-leather jacket with matte silver hardware, storm collar, and quilted satin lining.",
                new BigDecimal("4999.00"), 20, Gender.MEN, menJackets, 14,
                "S,M,L,XL", "Matte Black,Espresso Brown", "Premium Vegan Leather",
                true, false,
                List.of(
                        "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1520975954732-35dd22299614?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Raw Selvedge Overshirt", "raw-selvedge-overshirt", "SLIKK STUDIO",
                "Structured workwear overshirt in indigo twill with twin chest flap pockets and corozo buttons.",
                new BigDecimal("2799.00"), 10, Gender.MEN, menJackets, 22,
                "S,M,L,XL", "Indigo,Slate Grey", "12oz Cotton Twill",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487222477894-8943e31ef7b2?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Satin Bias-Cut Slip Dress", "satin-bias-cut-slip-dress", "SLIKK ATELIER",
                "Fluid bias-cut midi dress with adjustable rouleau straps and a subtle cowl neckline for day-to-night styling.",
                new BigDecimal("2899.00"), 20, Gender.WOMEN, womenDresses, 25,
                "XS,S,M,L", "Champagne,Crimson,Midnight Black", "Heavyweight Viscose Satin",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1539008835657-9e8e9680c956?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Sculpted Ribbed Co-ord Set", "sculpted-ribbed-coord-set", "SLIKK STUDIO",
                "Two-piece modal-ribbed crop tank and high-waisted flare pant set designed for effortless off-duty polish.",
                new BigDecimal("2599.00"), 30, Gender.WOMEN, womenDresses, 34,
                "XS,S,M,L,XL", "Oatmeal,Cocoa,Black", "Modal-Spandex Rib",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1483985988655-71728e1935b8?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Crisp Poplin Cropped Shirt", "crisp-poplin-cropped-shirt", "SLIKK STUDIO",
                "Architectural cropped button-down in crisp organic cotton poplin with elongated cuffs.",
                new BigDecimal("1699.00"), 15, Gender.WOMEN, womenTops, 40,
                "XS,S,M,L", "Optic White,Sky Blue,Striped Navy", "100% Cotton Poplin",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1551163943-3f6a855d1153?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Corset Seam Halter Top", "corset-seam-halter-top", "SLIKK NIGHT",
                "Structured halter top with tonal boning seams and concealed side zip for a sculpted evening fit.",
                new BigDecimal("1399.00"), 10, Gender.WOMEN, womenTops, 19,
                "XS,S,M,L", "Black,Ivory,Cherry Red", "Cotton-Elastane Ponte",
                true, false,
                List.of(
                        "https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529139574466-a303027c1d8b?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "90s Wide-Leg Vintage Jeans", "90s-wide-leg-vintage-jeans", "SLIKK DENIM",
                "High-rise full-length wide-leg denim washed for a lived-in 90s fade with zero-stretch structure.",
                new BigDecimal("2699.00"), 20, Gender.WOMEN, womenDenim, 32,
                "26,28,30,32,34", "Vintage Blue,Washed Black,Ecru", "100% Rigid Cotton Denim",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1584370848010-d7fe6bc767ec?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "420 GSM Cloud Fleece Hoodie", "420-gsm-cloud-fleece-hoodie", "SLIKK CORE",
                "Double-lined hood, dropped shoulders, and ultra-plush 420 GSM brushed French terry built for daily rotation.",
                new BigDecimal("2999.00"), 25, Gender.UNISEX, unisexHoodies, 50,
                "XS,S,M,L,XL", "Heather Ash,Jet Black,Forest Green", "420 GSM Cotton Fleece",
                true, true,
                List.of(
                        "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1578768079052-aa76e52ff62e?auto=format&fit=crop&w=900&q=80"
                )
        );

        saveProduct(
                "Washed Zip-Up Studio Hoodie", "washed-zip-up-studio-hoodie", "SLIKK DROP",
                "Two-way metal zip hoodie with sun-faded pigment wash and boxy cropped proportions.",
                new BigDecimal("3199.00"), 15, Gender.UNISEX, unisexHoodies, 4,
                "S,M,L,XL", "Faded Charcoal,Washed Slate", "100% French Terry",
                false, true,
                List.of(
                        "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1509942774463-acf339cf87d5?auto=format&fit=crop&w=900&q=80"
                )
        );
    }

    private void seedKidsIfMissing() {
        Category kidsWear = categoryRepository.findBySlug("kids-wear")
                .orElseGet(() -> saveCategory(
                        "Kids Streetwear & Gear",
                        "kids-wear",
                        Gender.KIDS,
                        "Play-ready tees, cozy hoodies, joggers, and everyday accessories for kids.",
                        "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=800&q=80"
                ));

        if (!productRepository.existsBySlug("junior-cloud-cotton-tee")) {
            saveProduct(
                    "Junior Cloud Cotton Tee", "junior-cloud-cotton-tee", "SHOPEVA KIDS",
                    "Soft breathable 100% organic cotton graphic tee built for all-day play.",
                    new BigDecimal("799.00"), 20, Gender.KIDS, kidsWear, 35,
                    "4-5Y,6-7Y,8-9Y,10-12Y", "Sky Blue,Coral Red,Cream", "100% Organic Cotton",
                    true, true,
                    List.of(
                            "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }

        if (!productRepository.existsBySlug("kids-cozy-fleece-hoodie")) {
            saveProduct(
                    "Kids Cozy Fleece Hoodie", "kids-cozy-fleece-hoodie", "SHOPEVA KIDS",
                    "Warm brushed fleece pullover hoodie with kangaroo pocket and ribbed cuffs.",
                    new BigDecimal("1499.00"), 15, Gender.KIDS, kidsWear, 28,
                    "4-5Y,6-7Y,8-9Y,10-12Y", "Mustard,Navy,Heather Grey", "320 GSM Cotton Fleece",
                    true, false,
                    List.of(
                            "https://images.unsplash.com/photo-1519457431-44ccd64a579b?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1522771930-78848d9293e8?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }

        if (!productRepository.existsBySlug("kids-denim-play-overalls")) {
            saveProduct(
                    "Kids Denim Play Set", "kids-denim-play-overalls", "SHOPEVA KIDS",
                    "Durable stretch-denim casual set with adjustable straps and reinforced knees.",
                    new BigDecimal("1699.00"), 25, Gender.KIDS, kidsWear, 22,
                    "4-5Y,6-7Y,8-9Y,10-12Y", "Classic Indigo,Washed Blue", "98% Cotton 2% Elastane",
                    false, true,
                    List.of(
                            "https://images.unsplash.com/photo-1518831959646-742c3a14ebf7?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }

        if (!productRepository.existsBySlug("kids-explorer-mini-backpack")) {
            saveProduct(
                    "Kids Explorer Mini Backpack", "kids-explorer-mini-backpack", "SHOPEVA KIDS",
                    "Lightweight water-resistant school & travel backpack with padded straps.",
                    new BigDecimal("1199.00"), 10, Gender.KIDS, kidsWear, 30,
                    "ONE SIZE", "Tangerine,Mint Green,Jet Black", "Water-Resistant Recycled Poly",
                    false, true,
                    List.of(
                            "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1581605405669-fcdf81165afa?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }
    }

    private void seedExtraSectionProductsIfMissing() {
        Category menTees = categoryRepository.findBySlug("oversized-tees-men").orElse(null);
        Category womenTops = categoryRepository.findBySlug("crop-tops-women").orElse(null);
        Category unisexHoodies = categoryRepository.findBySlug("streetwear-hoodies-unisex").orElse(null);

        if (menTees != null && !productRepository.existsBySlug("men-utility-overshirt-olive")) {
            saveProduct(
                    "Utility Twill Overshirt", "men-utility-overshirt-olive", "SHOPEVA MEN",
                    "Structured heavyweight cotton-twill overshirt with twin chest pockets.",
                    new BigDecimal("2199.00"), 20, Gender.MEN, menTees, 24,
                    "S,M,L,XL", "Olive Drab,Charcoal", "100% Cotton Twill",
                    true, true,
                    List.of(
                            "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }

        if (womenTops != null && !productRepository.existsBySlug("women-ribbed-knit-cardigan")) {
            saveProduct(
                    "Cropped Ribbed Knit Cardigan", "women-ribbed-knit-cardigan", "SHOPEVA WOMEN",
                    "Soft-touch fine-ribbed button cardigan tailored for effortless layering.",
                    new BigDecimal("1899.00"), 25, Gender.WOMEN, womenTops, 26,
                    "XS,S,M,L", "Buttercream,Espresso,Rose", "Cotton-Modal Knit",
                    true, true,
                    List.of(
                            "https://images.unsplash.com/photo-1434389677669-e08b4cac3105?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }

        if (unisexHoodies != null && !productRepository.existsBySlug("unisex-varsity-crewneck")) {
            saveProduct(
                    "Varsity Drop Crewneck", "unisex-varsity-crewneck", "SHOPEVA STUDIO",
                    "Loopback French terry crewneck sweatshirt with tonal chenille chest emblem.",
                    new BigDecimal("2499.00"), 30, Gender.UNISEX, unisexHoodies, 30,
                    "XS,S,M,L,XL", "Cobalt,Jet Black,Off-White", "380 GSM French Terry",
                    true, true,
                    List.of(
                            "https://images.unsplash.com/photo-1578768079052-aa76e52ff62e?auto=format&fit=crop&w=900&q=80",
                            "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=900&q=80"
                    )
            );
        }
    }

    private void seedLifestyleAndOccasionSections() {
        Category tripCat = categoryRepository.findBySlug("trip-travel").orElseGet(() ->
                saveCategory("Trip & Travel", "trip-travel", Gender.UNISEX,
                        "Packable jackets, resort shirts, and travel-ready gear.",
                        "https://images.unsplash.com/photo-1501555088652-021faa106b9b?auto=format&fit=crop&w=800&q=80"));
        Category festivalCat = categoryRepository.findBySlug("festivals-ethnic").orElseGet(() ->
                saveCategory("Festivals", "festivals-ethnic", Gender.UNISEX,
                        "Vibrant ethnic kurtas, festive tunics, and celebration wear.",
                        "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=800&q=80"));
        Category marriageCat = categoryRepository.findBySlug("marriage-wedding").orElseGet(() ->
                saveCategory("Marriage & Wedding", "marriage-wedding", Gender.UNISEX,
                        "Tailored sherwanis, wedding blazers, lehengas, and occasion wear.",
                        "https://images.unsplash.com/photo-1519741497674-611481863552?auto=format&fit=crop&w=800&q=80"));
        Category accCat = categoryRepository.findBySlug("accessories").orElseGet(() ->
                saveCategory("Accessories", "accessories", Gender.UNISEX,
                        "Crossbody bags, sunglasses, caps, and everyday essentials.",
                        "https://images.unsplash.com/photo-1523779917675-b6ed3a42a561?auto=format&fit=crop&w=800&q=80"));
        Category sandalsCat = categoryRepository.findBySlug("sandals").orElseGet(() ->
                saveCategory("Sandals", "sandals", Gender.UNISEX,
                        "Cloud slides, leather sandals, and effortless slip-ons.",
                        "https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=800&q=80"));
        Category shoesCat = categoryRepository.findBySlug("shoes").orElseGet(() ->
                saveCategory("Shoes", "shoes", Gender.UNISEX,
                        "Street sneakers, running kicks, and classic boots.",
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80"));

        // Trip & Travel
        seedIfAbsent("packable-trip-windbreaker", "Packable Trip Windbreaker", "SHOPEVA TRAVEL",
                "Ultralight water-repellent windbreaker that folds into its own pocket.",
                "2299.00", 15, Gender.UNISEX, tripCat, 25, "S,M,L,XL", "Cobalt,Olive,Black", "Ripstop Nylon",
                "https://images.unsplash.com/photo-1544441893-675973e31985?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("weekender-travel-duffel", "Weekender Travel Duffel", "SHOPEVA TRAVEL",
                "Cabin-approved 40L canvas & vegan-leather travel duffel bag.",
                "2799.00", 20, Gender.UNISEX, tripCat, 18, "ONE SIZE", "Charcoal,Tan", "Heavy Canvas",
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("breeze-resort-linen-shirt", "Breeze Resort Linen Shirt", "SHOPEVA TRAVEL",
                "Relaxed Cuban-collar linen shirt made for beach & hill-station getaways.",
                "1699.00", 10, Gender.MEN, tripCat, 30, "S,M,L,XL", "Ivory,Sage,Sand", "100% Linen",
                "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("wanderer-cargo-shorts", "Wanderer Cargo Shorts", "SHOPEVA TRAVEL",
                "Quick-dry stretch travel shorts with secure zip passport pocket.",
                "1399.00", 15, Gender.UNISEX, tripCat, 28, "S,M,L,XL", "Khaki,Slate", "Nylon Spandex",
                "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?auto=format&fit=crop&w=900&q=80");

        // Festivals
        seedIfAbsent("festive-embroidered-kurta-set", "Festive Embroidered Kurta", "SHOPEVA ETHNIC",
                "Breathable silk-blend festive kurta with subtle tonal threadwork.",
                "2499.00", 25, Gender.MEN, festivalCat, 22, "S,M,L,XL", "Marigold,Ivory,Emerald", "Silk Cotton Blend",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("festive-mirrorwork-anarkali", "Festive Mirror-Work Tunic Set", "SHOPEVA ETHNIC",
                "Flared festive ethnic set with delicate mirror accents and organza dupatta.",
                "3299.00", 20, Gender.WOMEN, festivalCat, 16, "XS,S,M,L,XL", "Crimson,Teal,Mustard", "Georgette",
                "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("festive-nehru-jacket", "Jacquard Festive Nehru Jacket", "SHOPEVA ETHNIC",
                "Structured bandhgala waistcoat with woven geometric festive motif.",
                "2199.00", 15, Gender.MEN, festivalCat, 20, "S,M,L,XL", "Midnight Blue,Wine", "Woven Jacquard",
                "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("kids-festive-ethnic-set", "Kids Festive Kurta Set", "SHOPEVA KIDS",
                "Soft cotton-silk festive kurta & pajama set designed for comfort.",
                "1499.00", 20, Gender.KIDS, festivalCat, 24, "4-5Y,6-7Y,8-9Y,10-12Y", "Saffron,Royal Blue", "Cotton Silk",
                "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80");

        // Marriage & Wedding
        seedIfAbsent("royal-ivory-sherwani", "Royal Ivory Wedding Sherwani", "SHOPEVA COUTURE",
                "Tailored wedding sherwani with antique gold buttons and mandarin collar.",
                "6999.00", 20, Gender.MEN, marriageCat, 10, "S,M,L,XL", "Ivory,Champagne", "Raw Silk",
                "https://images.unsplash.com/photo-1594938298603-c8148c4dae35?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("sequined-wedding-lehenga", "Sequined Bridal & Reception Lehenga", "SHOPEVA COUTURE",
                "Hand-embellished reception lehenga with flowing net dupatta.",
                "7499.00", 25, Gender.WOMEN, marriageCat, 8, "XS,S,M,L", "Blush Rose,Champagne Gold", "Silk Net",
                "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("tailored-wedding-tuxedo", "Midnight Velvet Tuxedo Blazer", "SHOPEVA COUTURE",
                "Slim-fit satin-lapel tuxedo blazer crafted for cocktail & reception nights.",
                "4999.00", 15, Gender.MEN, marriageCat, 14, "S,M,L,XL", "Midnight Black,Emerald", "Velvet Blend",
                "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("pastel-organza-saree", "Pastel Floral Organza Saree", "SHOPEVA COUTURE",
                "Lightweight hand-painted pastel organza saree with scalloped border.",
                "4299.00", 20, Gender.WOMEN, marriageCat, 12, "ONE SIZE", "Lilac,Peach,Mint", "Pure Organza",
                "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80");

        // Accessories
        seedIfAbsent("leather-crossbody-bag", "Minimalist Leather Crossbody", "SHOPEVA ACC",
                "Compact everyday sling bag with brushed metal clasp and adjustable strap.",
                "1799.00", 20, Gender.UNISEX, accCat, 30, "ONE SIZE", "Espresso,Black,Tan", "Vegan Pebbled Leather",
                "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("retro-aviator-sunglasses", "Retro UV400 Sunglasses", "SHOPEVA ACC",
                "Acetate frame polarized sunglasses with anti-glare gradient lenses.",
                "999.00", 25, Gender.UNISEX, accCat, 40, "ONE SIZE", "Tortoise,Jet Black", "Bio-Acetate",
                "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("heavy-canvas-cap", "Washed Street Baseball Cap", "SHOPEVA ACC",
                "6-panel unstructured pigment-dyed cotton twill cap.",
                "699.00", 15, Gender.UNISEX, accCat, 45, "ONE SIZE", "Washed Charcoal,Olive,Cream", "100% Cotton Twill",
                "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("classic-chronograph-watch", "Chronograph Matte Steel Watch", "SHOPEVA ACC",
                "Water-resistant minimalist dial timepiece with interchangeable strap.",
                "2999.00", 20, Gender.UNISEX, accCat, 18, "ONE SIZE", "Matte Black,Silver", "316L Stainless Steel",
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80");

        // Sandals
        seedIfAbsent("cloud-foam-slides", "Cloud Foam Street Slides", "SHOPEVA FOOTWEAR",
                "Ultra-cushioned contoured EVA slides for recovery and everyday wear.",
                "899.00", 20, Gender.UNISEX, sandalsCat, 40, "UK 6,UK 7,UK 8,UK 9,UK 10", "Bone,Jet Black,Sage", "Dual-Density EVA",
                "https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("tan-leather-sandals", "Tan Leather Buckle Sandals", "SHOPEVA FOOTWEAR",
                "Ergonomic cork-footbed two-strap sandals with suede lining.",
                "1699.00", 15, Gender.UNISEX, sandalsCat, 25, "UK 6,UK 7,UK 8,UK 9,UK 10", "Tan,Espresso", "Leather & Cork",
                "https://images.unsplash.com/photo-1562273138-f46be4ebdf33?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("strappy-block-heel-sandals", "Strappy Block Heel Sandals", "SHOPEVA FOOTWEAR",
                "Cushioned 2.5-inch block heel sandals ideal for parties and weddings.",
                "1999.00", 25, Gender.WOMEN, sandalsCat, 20, "UK 4,UK 5,UK 6,UK 7,UK 8", "Champagne,Nude,Black", "Vegan Suede",
                "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("kids-velcro-sport-sandals", "Kids Adventure Grip Sandals", "SHOPEVA KIDS",
                "Quick-dry cushioned kids sandals with dual velcro straps and grip sole.",
                "999.00", 15, Gender.KIDS, sandalsCat, 30, "UK 1,UK 2,UK 3,UK 4", "Navy/Lime,Coral", "EVA & Mesh",
                "https://images.unsplash.com/photo-1560769629-975ec94e6a86?auto=format&fit=crop&w=900&q=80");

        // Shoes
        seedIfAbsent("chunky-retro-sneakers", "Chunky Retro Street Sneakers", "SHOPEVA FOOTWEAR",
                "Layered suede & mesh low-top sneakers with high-rebound midsole.",
                "3499.00", 25, Gender.UNISEX, shoesCat, 24, "UK 6,UK 7,UK 8,UK 9,UK 10", "White/Crimson,Triple Black", "Suede & Breathable Mesh",
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("knit-runner-pro-shoes", "Knit Runner Pro Sneakers", "SHOPEVA FOOTWEAR",
                "Featherweight sock-knit running shoes with responsive foam cushioning.",
                "2999.00", 20, Gender.UNISEX, shoesCat, 28, "UK 6,UK 7,UK 8,UK 9,UK 10", "Volt Grey,Obsidian", "Engineered Knit",
                "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("suede-chelsea-boots", "Suede Chelsea Boots", "SHOPEVA FOOTWEAR",
                "Classic ankle Chelsea boots with elastic side gussets and crepe sole.",
                "3899.00", 15, Gender.MEN, shoesCat, 15, "UK 7,UK 8,UK 9,UK 10", "Sand Suede,Dark Brown", "Genuine Suede",
                "https://images.unsplash.com/photo-1638247025967-b4e38f787b76?auto=format&fit=crop&w=900&q=80");
        seedIfAbsent("high-top-canvas-kicks", "High-Top Canvas Kicks", "SHOPEVA FOOTWEAR",
                "Vulcanized rubber-sole high-top sneakers built for everyday street style.",
                "2199.00", 20, Gender.UNISEX, shoesCat, 32, "UK 5,UK 6,UK 7,UK 8,UK 9", "Off-White,Jet Black", "14oz Organic Canvas",
                "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=900&q=80");
    }

    private void migrateBrandNamesToShopeva() {
        List<Product> all = productRepository.findAll();
        for (Product p : all) {
            if (p.getBrand() != null && p.getBrand().startsWith("SLIKK")) {
                p.setBrand(p.getBrand().replace("SLIKK", "SHOPEVA"));
                productRepository.save(p);
            }
        }
    }

    private void seedIfAbsent(
            String slug, String name, String brand, String description,
            String price, int discountPercent, Gender gender, Category category,
            int stock, String sizes, String colors, String material, String imageUrl
    ) {
        if (!productRepository.existsBySlug(slug)) {
            saveProduct(name, slug, brand, description, new BigDecimal(price), discountPercent,
                    gender, category, stock, sizes, colors, material, true, true, List.of(imageUrl));
        }
    }

    private Category saveCategory(String name, String slug, Gender gender, String desc, String imageUrl) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setGender(gender);
        c.setDescription(desc);
        c.setImageUrl(imageUrl);
        return categoryRepository.save(c);
    }

    private void saveProduct(
            String name, String slug, String brand, String description,
            BigDecimal price, int discountPercent, Gender gender, Category category,
            int stock, String sizes, String colors, String material,
            boolean featured, boolean trending, List<String> imageUrls
    ) {
        Product p = new Product();
        p.setName(name);
        p.setSlug(slug);
        p.setBrand(brand);
        p.setDescription(description);
        p.setPrice(price);
        p.setDiscountPercent(discountPercent);
        p.setGender(gender);
        p.setCategory(category);
        p.setStockQuantity(stock);
        p.setSizes(sizes);
        p.setColors(colors);
        p.setMaterial(material);
        p.setFeatured(featured);
        p.setTrending(trending);
        p.setActive(true);

        int idx = 0;
        for (String url : imageUrls) {
            ProductImage img = new ProductImage();
            img.setProduct(p);
            img.setImageUrl(url);
            img.setAltText(name);
            img.setPrimary(idx == 0);
            img.setDisplayOrder(idx++);
            p.getImages().add(img);
        }
        productRepository.save(p);
    }
}

