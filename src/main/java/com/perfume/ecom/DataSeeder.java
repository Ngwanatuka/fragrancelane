package com.perfume.ecom;

import com.perfume.ecom.entity.Category;
import com.perfume.ecom.entity.Product;
import com.perfume.ecom.repository.CategoryRepository;
import com.perfume.ecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

// @Component - Disabled to prevent automatic seeding of mock products
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

        private final ProductRepository productRepository;
        private final CategoryRepository categoryRepository;

        @Override
        public void run(String... args) throws Exception {
                System.out.println("--- DATA SEEDER RUNNING ---");
                if (categoryRepository.count() == 0) {
                        System.out.println("--- SEEDING FRESH DATA ---");
                        seedData();
                        seedSeasonalUpdate();
                } else {
                        System.out.println("--- FORCING SEASONAL UPDATE ---");
                        seedSeasonalUpdate();
                }
        }

        private void seedSeasonalUpdate() {
                Category uni = categoryRepository.findByName("Unisex");
                Category men = categoryRepository.findByName("Men");
                Category wom = categoryRepository.findByName("Women");

                if (uni == null)
                        uni = categoryRepository.findAll().get(0);
                if (men == null)
                        men = categoryRepository.findAll().get(0);
                if (wom == null)
                        wom = categoryRepository.findAll().get(0);

                // Archive ALL existing
                List<Product> all = productRepository.findAll();
                all.forEach(p -> {
                        p.setActive(false);
                        p.setSeasonal(false);
                });
                productRepository.saveAll(all);

                // Add Summer Collection
                // Add Summer Collection (Expanded to 12 items for pagination)
                List<Product> summerCollection = Arrays.asList(
                                createSeasonalProduct("Mediterranean Breeze", "Amalfi Scents", 190.00,
                                                "A zesty explosion of Sicilian lemons and fresh mint. The ultimate refresher for hot summer days.",
                                                "https://images.unsplash.com/photo-1594035910387-fea4779426e9?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Sicilian Lemon\", \"Mint\"], \"heart\":[\"Sea Salt\", \"Jasmine\"], \"base\":[\"Cedar\", \"White Musk\"]}",
                                                uni),
                                createSeasonalProduct("Sunset Paradise", "Tropicalia", 210.00,
                                                "Sweet, exotic, and seductive. Captures the golden hour in a bottle with notes of coconut and exotic florals.",
                                                "https://images.unsplash.com/photo-1541643600914-78b084683601?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Coconut Water\", \"Pineapple\"], \"heart\":[\"Tiare Flower\", \"Ylang-Ylang\"], \"base\":[\"Vanilla\", \"Sandalwood\"]}",
                                                wom),
                                createSeasonalProduct("Ocean Mist", "Deep Blue", 185.00,
                                                "Crisp, clean, and invigorating. Like diving into the deep blue ocean. Pure aquatic bliss.",
                                                "https://images.unsplash.com/photo-1592945403244-b3fbafd7f539?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Sea Spray\", \"Cucumber\"], \"heart\":[\"Lotus\", \"Geranium\"], \"base\":[\"Ambergris\", \"Driftwood\"]}",
                                                men),
                                // Additional 9 products
                                createSeasonalProduct("Citrus Splash", "Zest & Co", 150.00,
                                                "Bright and energetic citrus blend.",
                                                "https://images.unsplash.com/photo-1616091216791-a5360b5fc78a?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Orange\", \"Grapefruit\"], \"heart\":[\"Basil\", \"Neroli\"], \"base\":[\"Vetiver\"]}",
                                                uni),
                                createSeasonalProduct("Vanilla Sky", "Sweet Dreams", 175.00,
                                                "Soft, creamy vanilla with a hint of lavender.",
                                                "https://images.unsplash.com/photo-1595425970377-c9703cf48b6d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Lavender\", \"Bergamot\"], \"heart\":[\"Vanilla Orchid\"], \"base\":[\"Musk\", \"Tonka\"]}",
                                                wom),
                                createSeasonalProduct("Woodland Walk", "Nature's Path", 195.00,
                                                "Earthy and grounding scent of the forest.",
                                                "https://images.unsplash.com/photo-1590736939955-71cc7a4214f5?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Pine\", \"Juniper\"], \"heart\":[\"Cedar\", \"Sage\"], \"base\":[\"Moss\", \"Patchouli\"]}",
                                                men),
                                createSeasonalProduct("Rose Garden", "Flora", 220.00,
                                                "The quintessential scent of a blooming rose garden.",
                                                "https://images.unsplash.com/photo-1587017539504-67cfb48031bc?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Tea Rose\"], \"heart\":[\"Damask Rose\", \"Peony\"], \"base\":[\"Honey\", \"Amber\"]}",
                                                wom),
                                createSeasonalProduct("Spiced Amber", "Warmth", 180.00,
                                                "A cozy, spicy scent for cool summer nights.",
                                                "https://images.unsplash.com/photo-1585232004423-244e0e6904e3?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Cardamom\", \"Ginger\"], \"heart\":[\"Amber\", \"Nutmeg\"], \"base\":[\"Vanilla\", \"Sandalwood\"]}",
                                                uni),
                                createSeasonalProduct("Blue Lagooon", "Aqua Vita", 200.00,
                                                "Fresh, watery, and serene.",
                                                "https://images.unsplash.com/photo-1588405748880-12d1d2a59f75?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Water Notes\", \"Lime\"], \"heart\":[\"Sea Salt\"], \"base\":[\"Cedar\"]}",
                                                men),
                                createSeasonalProduct("Sunny Day", "Bright Side", 160.00,
                                                "Cheerful and sunny florals.",
                                                "https://images.unsplash.com/photo-1519669011783-4eaa95fa1b7d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Sunflower\", \"Mandarin\"], \"heart\":[\"Jasmine\", \"Honey\"], \"base\":[\"Musk\"]}",
                                                wom),
                                createSeasonalProduct("Midnight Jazz", "Noir", 230.00,
                                                "Deep, dark, and mysterious.",
                                                "https://images.unsplash.com/photo-1516550893823-88daec3c65b9?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Pepper\", \"Rum\"], \"heart\":[\"Tobacco\", \"Leather\"], \"base\":[\"Agarwood\"]}",
                                                men),
                                createSeasonalProduct("Fresh Linen", "Pure", 140.00,
                                                "The scent of clean sheets drying in the sun.",
                                                "https://images.unsplash.com/photo-1583001851214-386dbe333790?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80",
                                                "{\"top\":[\"Cotton Flower\", \"Lemon\"], \"heart\":[\"Lily\"], \"base\":[\"White Musk\"]}",
                                                uni));

                productRepository.saveAll(summerCollection);
        }

        private void seedData() {
                Category wom = new Category();
                wom.setName("Women");
                categoryRepository.save(wom);
                Category men = new Category();
                men.setName("Men");
                categoryRepository.save(men);
                Category uni = new Category();
                uni.setName("Unisex");
                categoryRepository.save(uni);

                List<Product> products = Arrays.asList(
                                createProduct("Chanel No. 5", "Chanel", 135.00,
                                                "The most famous fragrance in the world.",
                                                "https://fimgs.net/mdimg/perfume/375x500.608.jpg",
                                                "{\"top\":[\"Aldehydes\", \"Ylang-Ylang\", \"Neroli\"], \"heart\":[\"Jasmine\", \"Rose\", \"Iris\"], \"base\":[\"Vetiver\", \"Sandalwood\", \"Vanilla\"]}",
                                                wom),
                                createProduct("Bleu de Chanel", "Chanel", 110.00,
                                                "A woody aromatic fragrance for the man who defies convention.",
                                                "https://fimgs.net/mdimg/perfume/375x500.9713.jpg",
                                                "{\"top\":[\"Lemon\", \"Mint\", \"Pink Pepper\"], \"heart\":[\"Ginger\", \"Iso E Super\", \"Nutmeg\"], \"base\":[\"Labdanum\", \"Sandalwood\", \"Patchouli\"]}",
                                                men),
                                createProduct("Black Orchid", "Tom Ford", 150.00,
                                                "A luxurious and sensual fragrance of rich, dark accords.",
                                                "https://fimgs.net/mdimg/perfume/375x500.1018.jpg",
                                                "{\"top\":[\"Truffle\", \"Gardenia\", \"Black Currant\"], \"heart\":[\"Orchid\", \"Spices\", \"Fruity Notes\"], \"base\":[\"Mexican Chocolate\", \"Patchouli\", \"Vanila\"]}",
                                                uni),
                                createProduct("Santal 33", "Le Labo", 190.00,
                                                "A unisex fragrance that captures a defining image of the spirit of the American West.",
                                                "https://fimgs.net/mdimg/perfume/375x500.12201.jpg",
                                                "{\"top\":[\"Violet Accord\", \"Cardamom\"], \"heart\":[\"Iris\", \"Ambrox\"], \"base\":[\"Cedarwood\", \"Leather\", \"Sandalwood\"]}",
                                                uni),
                                createProduct("J'adore", "Dior", 120.00,
                                                "The absolute femininity of an eternal emotion.",
                                                "https://fimgs.net/mdimg/perfume/375x500.210.jpg",
                                                "{\"top\":[\"Pear\", \"Melon\", \"Magnolia\"], \"heart\":[\"Jasmine\", \"Lily-of-the-Valley\", \"Tuberose\"], \"base\":[\"Musk\", \"Vanilla\", \"Cedar\"]}",
                                                wom),
                                createProduct("Sauvage", "Dior", 105.00,
                                                "A radically fresh composition, dictated by a name that has the ring of a manifesto.",
                                                "https://fimgs.net/mdimg/perfume/375x500.31436.jpg",
                                                "{\"top\":[\"Calabrian bergamot\", \"Pepper\"], \"heart\":[\"Sichuan Pepper\", \"Lavender\", \"Pink Pepper\"], \"base\":[\"Ambroxan\", \"Cedar\", \"Labdanum\"]}",
                                                men),
                                createProduct("Aventus", "Creed", 325.00,
                                                "The exceptional Aventus was inspired by the dramatic life of a historic emperor.",
                                                "https://fimgs.net/mdimg/perfume/375x500.9828.jpg",
                                                "{\"top\":[\"Pineapple\", \"Bergamot\", \"Black Currant\"], \"heart\":[\"Birch\", \"Patchouli\", \"Moroccan Jasmine\"], \"base\":[\"Musk\", \"Oak Moss\", \"Ambergris\"]}",
                                                men),
                                createProduct("Flowerbomb", "Viktor&Rolf", 115.00, "An explosive floral bouquet.",
                                                "https://fimgs.net/mdimg/perfume/375x500.1460.jpg",
                                                "{\"top\":[\"Tea\", \"Bergamot\", \"Osmanthus\"], \"heart\":[\"Orchid\", \"Jasmine\", \"Rose\"], \"base\":[\"Patchouli\", \"Vanilla\", \"Musk\"]}",
                                                wom),
                                createProduct("Tobacco Vanille", "Tom Ford", 250.00, "Opulent. Warm. Iconic.",
                                                "https://fimgs.net/mdimg/perfume/375x500.1825.jpg",
                                                "{\"top\":[\"Tobacco Leaf\", \"Spicy Notes\"], \"heart\":[\"Tonka Bean\", \"Tobacco Blossom\", \"Vanilla\"], \"base\":[\"Dried Fruits\", \"Woody Notes\"]}",
                                                uni),
                                createProduct("Baccarat Rouge 540", "Maison Francis Kurkdjian", 310.00,
                                                "Luminous and sophisticated, Baccarat Rouge 540 lays on the skin like an amber, floral and woody breeze.",
                                                "https://fimgs.net/mdimg/perfume/375x500.33519.jpg",
                                                "{\"top\":[\"Saffron\", \"Jasmine\"], \"heart\":[\"Amberwood\", \"Ambergris\"], \"base\":[\"Fir Resin\", \"Cedar\"]}",
                                                uni),
                                createProduct("Lost Cherry", "Tom Ford", 350.00, "Luscious. Tempting. Insatiable.",
                                                "https://fimgs.net/mdimg/perfume/375x500.51269.jpg",
                                                "{\"top\":[\"Sour Cherry\", \"Bitter Almond\", \"Liquor\"], \"heart\":[\"Sour Cherry\", \"Plum\", \"Turkish Rose\"], \"base\":[\"Tonka Bean\", \"Peru Balsam\", \"Vanilla\"]}",
                                                uni),
                                createProduct("Light Blue", "Dolce & Gabbana", 85.00,
                                                "The joy of living the light blue Mediterranean life.",
                                                "https://fimgs.net/mdimg/perfume/375x500.485.jpg",
                                                "{\"top\":[\"Sicilian Lemon\", \"Apple\", \"Cedar\"], \"heart\":[\"Bamboo\", \"Jasmine\", \"White Rose\"], \"base\":[\"Cedar\", \"Musk\", \"Amber\"]}",
                                                wom),
                                createProduct("Acqua di Gio", "Giorgio Armani", 95.00,
                                                "A scent of freedom, full of wind and water.",
                                                "https://fimgs.net/mdimg/perfume/375x500.410.jpg",
                                                "{\"top\":[\"Lime\", \"Lemon\", \"Bergamot\"], \"heart\":[\"Sea Notes\", \"Peach\", \"Jasmine\"], \"base\":[\"White Musk\", \"Cedar\", \"Oakmoss\"]}",
                                                men),
                                createProduct("Oud Wood", "Tom Ford", 260.00, "Rare. Exotic. Distinctive.",
                                                "https://fimgs.net/mdimg/perfume/375x500.1826.jpg",
                                                "{\"top\":[\"Rosewood\", \"Cardamom\", \"Chinese Pepper\"], \"heart\":[\"Oud\", \"Sandalwood\", \"Vetiver\"], \"base\":[\"Tonka Bean\", \"Vanilla\", \"Amber\"]}",
                                                uni),
                                createProduct("La Vie Est Belle", "Lancôme", 100.00,
                                                "Universal yet personal, Lancôme's femininity is a choice embraced by women, not an imposed standard.",
                                                "https://fimgs.net/mdimg/perfume/375x500.15784.jpg",
                                                "{\"top\":[\"Black Currant\", \"Pear\"], \"heart\":[\"Iris\", \"Jasmine\", \"Orange Blossom\"], \"base\":[\"Praline\", \"Vanilla\", \"Patchouli\"]}",
                                                wom),
                                createProduct("Green Irish Tweed", "Creed", 300.00,
                                                "A classic, as the old saying goes, never goes out of style.",
                                                "https://fimgs.net/mdimg/perfume/375x500.474.jpg",
                                                "{\"top\":[\"Lemon Verbena\", \"Iris\"], \"heart\":[\"Violet Leaf\"], \"base\":[\"Ambergris\", \"Sandalwood\"]}",
                                                men),
                                createProduct("Delina", "Parfums de Marly", 280.00,
                                                "A floral bouquet seeking to challenge beauty.",
                                                "https://fimgs.net/mdimg/perfume/375x500.43977.jpg",
                                                "{\"top\":[\"Litchi\", \"Rhubarb\", \"Bergamot\"], \"heart\":[\"Turkish Rose\", \"Peony\", \"Musk\"], \"base\":[\"Vanilla\", \"Cashmeran\", \"Cedar\"]}",
                                                wom),
                                createProduct("Angels' Share", "Kilian", 210.00,
                                                "The Hennessy savoir-faire infused into a perfume.",
                                                "https://fimgs.net/mdimg/perfume/375x500.62615.jpg",
                                                "{\"top\":[\"Cognac\"], \"heart\":[\"Cinnamon\", \"Tonka Bean\", \"Oak\"], \"base\":[\"Praline\", \"Vanilla\", \"Sandalwood\"]}",
                                                uni),
                                createProduct("Jazz Club", "Maison Margiela", 145.00, "Heady cocktails and cigars.",
                                                "https://fimgs.net/mdimg/perfume/375x500.20541.jpg",
                                                "{\"top\":[\"Pink Pepper\", \"Lemon\", \"Neroli\"], \"heart\":[\"Rum\", \"Java Vetiver Oil\", \"Clary Sage\"], \"base\":[\"Tobacco Leaf\", \"Vanilla Bean\", \"Styrax\"]}",
                                                men),
                                createProduct("Good Girl", "Carolina Herrera", 98.00,
                                                "A fragrance as powerful as it is sensual.",
                                                "https://fimgs.net/mdimg/perfume/375x500.39524.jpg",
                                                "{\"top\":[\"Almond\", \"Coffee\", \"Bergamot\"], \"heart\":[\"Tuberose\", \"Jasmine Sambac\", \"Orris\"], \"base\":[\"Tonka Bean\", \"Cacao\", \"Vanilla\"]}",
                                                wom));

                productRepository.saveAll(products);
        }

        private Product createProduct(String name, String brand, double price, String desc, String img, String notes,
                        Category cat) {
                Product p = new Product();
                p.setName(name);
                p.setBrand(brand);
                p.setPrice(BigDecimal.valueOf(price));
                p.setDescription(desc);
                p.setImageUrl(img);
                p.setScentNotes(notes);
                p.setCategory(cat);
                p.setStockQuantity(50);
                p.setActive(false); // Legacy items archived
                return p;
        }

        private Product createSeasonalProduct(String name, String brand, double price, String desc, String img,
                        String notes, Category cat) {
                Product p = new Product();
                p.setName(name);
                p.setBrand(brand);
                p.setPrice(BigDecimal.valueOf(price));
                p.setDescription(desc);
                p.setImageUrl(img);
                p.setScentNotes(notes);
                p.setCategory(cat);
                p.setStockQuantity(100);
                p.setActive(true);
                p.setSeasonal(true);
                return p;
        }
}
