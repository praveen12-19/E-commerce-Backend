ALTER TABLE payments MODIFY COLUMN payment_method ENUM('CARD', 'UPI', 'WALLET', 'COD') NOT NULL;
ALTER TABLE wallet_transactions MODIFY COLUMN method ENUM('CARD', 'UPI', 'WALLET', 'COD') NULL;

UPDATE users SET role = 'CUSTOMER' WHERE email = 'john@example.com';
UPDATE users SET role = 'CUSTOMER' WHERE email = 'jane@example.com';

-- Categories
INSERT INTO categories (id, name, description, image_url) VALUES (1, 'Electronics', 'Phones, laptops, accessories, and smart devices', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=800') ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);
INSERT INTO categories (id, name, description, image_url) VALUES (2, 'Clothing', 'Men, women, and kids apparel', 'https://images.unsplash.com/photo-1489987707025-afc232f7ea0f?w=800') ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);
INSERT INTO categories (id, name, description, image_url) VALUES (3, 'Home & Kitchen', 'Furniture, cookware, and decoration', 'https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=800') ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);
INSERT INTO categories (id, name, description, image_url) VALUES (4, 'Books', 'Fiction, science, biography, and history books', 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=800') ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);
INSERT INTO categories (id, name, description, image_url) VALUES (5, 'Sports & Outdoors', 'Fitness gear, outdoor clothing, and sports equipment', 'https://images.unsplash.com/photo-1517649763962-0c623066013b?w=800') ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);

-- Products for Electronics (Category 1)
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (1, 'iPhone 15 Pro', 'Apple flagship smartphone', 999.99, 50, 'Apple', 1, 0, NULL, 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (2, 'Galaxy S24 Ultra', 'Samsung flagship smartphone', 1199.99, 45, 'Samsung', 1, 0, NULL, 'https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (3, 'MacBook Pro 16', 'Apple premium laptop', 2499.00, 20, 'Apple', 1, 0, NULL, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (4, 'ThinkPad X1 Carbon', 'Lenovo business laptop', 1599.99, 30, 'Lenovo', 1, 0, NULL, 'https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (5, 'Dell XPS 15', 'Dell high performance laptop', 1799.00, 25, 'Dell', 1, 0, NULL, 'https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (6, 'WH-1000XM5 Headphones', 'Sony wireless noise cancelling headphones', 398.00, 60, 'Sony', 1, 0, NULL, 'https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (7, 'QuietComfort Ultra', 'Bose flagship over-ear headphones', 429.00, 40, 'Bose', 1, 0, NULL, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (8, 'Apple Watch Series 9', 'Apple smartwatch with health tracking', 399.00, 75, 'Apple', 1, 0, NULL, 'https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (9, 'Galaxy Watch 6', 'Samsung Android smartwatch', 299.99, 50, 'Samsung', 1, 0, NULL, 'https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (10, 'iPad Pro 12.9', 'Apple liquid retina tablet', 1099.00, 15, 'Apple', 1, 0, NULL, 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (11, 'Kindle Paperwhite', 'Amazon e-reader with paper-like screen', 139.99, 100, 'Amazon', 1, 0, NULL, 'https://images.unsplash.com/photo-1592496001020-d31bd830651f?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (12, 'GoPro HERO12', 'Waterproof action camera with high stabilization', 399.99, 35, 'GoPro', 1, 0, NULL, 'https://images.unsplash.com/photo-1565849906660-f19747a06c88?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (13, 'RX100 VII Camera', 'Sony premium compact camera', 1298.00, 10, 'Sony', 1, 0, NULL, 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (14, 'Sonos One Speaker', 'Sonos smart speaker with voice control', 219.00, 45, 'Sonos', 1, 0, NULL, 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (15, 'Nintendo Switch OLED', 'Nintendo gaming console with vibrant screen', 349.99, 55, 'Nintendo', 1, 0, NULL, 'https://images.unsplash.com/photo-1578301978693-85fa9c0320b9?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (16, 'PS5 Console', 'Sony PlayStation 5 next-gen console', 499.99, 30, 'Sony', 1, 0, NULL, 'https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (17, 'Xbox Series X', 'Microsoft flagship console', 499.99, 20, 'Microsoft', 1, 0, NULL, 'https://images.unsplash.com/photo-1605901309584-818e25960a8f?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (18, 'Quest 3 VR Headset', 'Meta mixed reality virtual reality headset', 499.99, 25, 'Meta', 1, 0, NULL, 'https://images.unsplash.com/photo-1622979135225-d2ba269cf1ac?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (19, 'MX Master 3S Mouse', 'Logitech premium ergonomic wireless mouse', 99.99, 90, 'Logitech', 1, 0, NULL, 'https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (20, 'HHKB Professional Hybrid', 'Premium mechanical keyboard with Topre switches', 320.00, 15, 'PFU', 1, 0, NULL, 'https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?w=500');

-- Products for Clothing (Category 2)
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (21, 'Leather Jacket', 'Zara stylish black leather jacket', 129.99, 20, 'Zara', 2, 0, NULL, 'https://images.unsplash.com/photo-1551028719-00167b16eac5?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (22, 'Slim Fit Denim Jeans', 'Levis 511 classic denim jeans', 69.50, 60, 'Levis', 2, 0, NULL, 'https://images.unsplash.com/photo-1542272604-787c3835535d?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (23, 'Cashmere Sweater', 'Everlane soft cashmere crewneck', 150.00, 30, 'Everlane', 2, 0, NULL, 'https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (24, 'Trench Coat', 'Burberry premium classic trench coat', 1890.00, 5, 'Burberry', 2, 0, NULL, 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (25, 'Oxford Cotton Shirt', 'Polo Ralph Lauren long sleeve casual shirt', 98.50, 45, 'Polo Ralph Lauren', 2, 0, NULL, 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (26, 'Linen Summer Dress', 'Reformation stylish breathable floral dress', 218.00, 15, 'Reformation', 2, 0, NULL, 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (27, 'Running Shorts', 'Nike dri-fit athletic lightweight shorts', 35.00, 80, 'Nike', 2, 0, NULL, 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (28, 'Performance Hoodie', 'Under Armour athletic activewear hoodie', 55.00, 50, 'Under Armour', 2, 0, NULL, 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (29, 'Wool Suit Blazer', 'Hugo Boss sharp tailored business blazer', 495.00, 12, 'Hugo Boss', 2, 0, NULL, 'https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (30, 'Silk Scarf', 'Hermes luxurious patterned silk accessory', 450.00, 8, 'Hermes', 2, 0, NULL, 'https://images.unsplash.com/photo-1601924994987-69e26d50dc26?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (31, 'Puffer Winter Jacket', 'North Face warm water-resistant winter jacket', 299.00, 25, 'The North Face', 2, 0, NULL, 'https://images.unsplash.com/photo-1544923246-77307dd654cb?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (32, 'Active Leggings', 'Lululemon high-rise athletic leggings', 98.00, 70, 'Lululemon', 2, 0, NULL, 'https://images.unsplash.com/photo-1506152983158-b4a74a01c721?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (33, 'Polo Shirt', 'Lacoste classic signature cotton polo', 95.00, 40, 'Lacoste', 2, 0, NULL, 'https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (34, 'Cargo Pants', 'Carhartt utility work pants with side pockets', 78.00, 30, 'Carhartt', 2, 0, NULL, 'https://images.unsplash.com/photo-1517423568366-8b83523034fd?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (35, 'Crewneck T-Shirt 3-Pack', 'Hanes everyday cotton crewneck shirts', 24.00, 150, 'Hanes', 2, 0, NULL, 'https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (36, 'Merino Wool Socks', 'Darn Tough durable moisture-wicking outdoor socks', 25.00, 120, 'Darn Tough', 2, 0, NULL, 'https://images.unsplash.com/photo-1582966772680-860e372bb558?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (37, 'Swim Shorts', 'Patagonia eco-friendly quick-dry swim trunks', 65.00, 35, 'Patagonia', 2, 0, NULL, 'https://images.unsplash.com/photo-1604644401890-0bd678c83785?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (38, 'Corduroy Cap', 'Patagonia retro corduroy adjustable hat', 39.00, 20, 'Patagonia', 2, 0, NULL, 'https://images.unsplash.com/photo-1534215754734-18e55d13e346?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (39, 'Leather Belt', 'Allen Edmonds formal brown dress belt', 88.00, 28, 'Allen Edmonds', 2, 0, NULL, 'https://images.unsplash.com/photo-1624222247344-550fb8ecf7db?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (40, 'Fleece Vest', 'Columbia warm lightweight zip-up vest', 45.00, 50, 'Columbia', 2, 0, NULL, 'https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=500');

-- Products for Home & Kitchen (Category 3)
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (41, 'Chefs Knife 8"', 'Wusthof forged German stainless steel knife', 170.00, 15, 'Wusthof', 3, 0, NULL, 'https://images.unsplash.com/photo-1593618998160-e34014e67546?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (42, 'Dutch Oven 5.5 Qt', 'Le Creuset enameled cast iron cookware', 420.00, 10, 'Le Creuset', 3, 0, NULL, 'https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (43, 'Stand Mixer Artisan 5 Qt', 'KitchenAid powerful baking mixer with accessories', 449.99, 18, 'KitchenAid', 3, 0, NULL, 'https://images.unsplash.com/photo-1594385208974-2e75f9d8ab48?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (44, 'Non-Stick Fry Pan 10"', 'All-Clad premium tri-ply non-stick skillet', 149.99, 25, 'All-Clad', 3, 0, NULL, 'https://images.unsplash.com/photo-1599940824399-b87987ceb72a?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (45, 'Espresso Machine Barista Express', 'Breville home coffee espresso system', 699.95, 8, 'Breville', 3, 0, NULL, 'https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (46, 'Vitamix E310 Explorian', 'Vitamix powerful high-performance blender', 349.95, 12, 'Vitamix', 3, 0, NULL, 'https://images.unsplash.com/photo-1578643463396-0997cb5328c1?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (47, 'Instant Pot Duo 7-in-1', 'Instant Pot multi-functional pressure cooker', 89.99, 50, 'Instant Pot', 3, 0, NULL, 'https://images.unsplash.com/photo-1585238342024-78d387f4a707?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (48, 'Air Fryer Max XL', 'Cosori hot air fryer with customizable settings', 119.99, 30, 'Cosori', 3, 0, NULL, 'https://images.unsplash.com/photo-1621972750749-0fbb1abb7736?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (49, 'Ceramic Dinnerware Set', 'Gibson modern 16-piece dinnerware set', 85.00, 22, 'Gibson', 3, 0, NULL, 'https://images.unsplash.com/photo-1610701596007-11502861dcfa?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (50, 'Stainless Steel Trash Can', 'Simplehuman dual-compartment recycle trash can', 130.00, 14, 'Simplehuman', 3, 0, NULL, 'https://images.unsplash.com/photo-1520580413066-ac45757bd7a1?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (51, 'Memory Foam Mattress', 'Nectar medium-firm adaptive foam mattress', 799.00, 5, 'Nectar', 3, 0, NULL, 'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (52, 'Percale Sheet Set', 'Brooklinen high quality luxury cotton bedsheets', 149.00, 35, 'Brooklinen', 3, 0, NULL, 'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (53, 'Down Alternative Pillow', 'Casper comfortable supportive sleeping pillow', 65.00, 45, 'Casper', 3, 0, NULL, 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (54, 'Dyson V15 Vacuum', 'Dyson cordless vacuum cleaner with laser detection', 749.99, 10, 'Dyson', 3, 0, NULL, 'https://images.unsplash.com/photo-1558317374-067fb5f30001?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (55, 'Smart Thermostat', 'Nest energy-saving smart temperature control', 249.00, 40, 'Nest', 3, 0, NULL, 'https://images.unsplash.com/photo-1568605117036-5fe5e7bab0b7?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (56, 'HEPA Air Purifier', 'Levoit filter purifier for home allergens', 99.99, 65, 'Levoit', 3, 0, NULL, 'https://images.unsplash.com/photo-1601625463687-25541fb7c167?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (57, 'Ergonomic Desk Chair', 'Herman Miller premium adjustable office chair', 1295.00, 6, 'Herman Miller', 3, 0, NULL, 'https://images.unsplash.com/photo-1505797149-43b0069ec26b?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (58, 'LED Desk Lamp', 'BenQ reading lamp with auto-dimming smart control', 229.00, 20, 'BenQ', 3, 0, NULL, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (59, 'Porcelain Coffee Mug Set', 'Sweese elegant colorful stackable mugs', 29.99, 48, 'Sweese', 3, 0, NULL, 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (60, 'Bamboo Cutting Board Set', 'Royal Craft Wood organic kitchen prep boards', 34.99, 30, 'Royal Craft Wood', 3, 0, NULL, 'https://images.unsplash.com/photo-1574672280200-c0202672a2c0?w=500');

-- Products for Books (Category 4)
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (61, 'Clean Code', 'A Handbook of Agile Software Craftsmanship by Uncle Bob', 42.50, 45, 'Robert C. Martin', 4, 0, NULL, 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (62, 'Design Patterns', 'Elements of Reusable Object-Oriented Software by Gang of Four', 54.99, 35, 'Erich Gamma', 4, 0, NULL, 'https://images.unsplash.com/photo-1629654297299-c8506221ca97?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (63, 'Effective Java', 'Best practices guidebook for the Java platform', 48.00, 60, 'Joshua Bloch', 4, 0, NULL, 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (64, 'Introduction to Algorithms', 'The definitive resource on programming algorithms', 89.99, 25, 'Thomas H. Cormen', 4, 0, NULL, 'https://images.unsplash.com/photo-1610116306796-6fea9f4fae38?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (65, 'Refactoring', 'Improving the Design of Existing Code by Martin Fowler', 45.00, 30, 'Martin Fowler', 4, 0, NULL, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (66, 'The Pragmatic Programmer', 'Your Journey to Mastery, 20th Anniversary Edition', 43.50, 40, 'David Thomas', 4, 0, NULL, 'https://images.unsplash.com/photo-1606326608606-aa0b62935f2b?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (67, 'Cracking the Coding Interview', '189 programming questions and solutions', 39.99, 50, 'Gayle Laakmann McDowell', 4, 0, NULL, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (68, 'Head First Design Patterns', 'Brain-friendly guide to object-oriented patterns', 46.99, 35, 'Eric Freeman', 4, 0, NULL, 'https://images.unsplash.com/photo-1516979187457-637abb4f9353?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (69, 'Code Complete', 'A Practical Handbook of Software Construction', 49.99, 20, 'Steve McConnell', 4, 0, NULL, 'https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (70, 'Structure and Interpretation of Computer Programs', 'SICP classic programming textbook', 65.00, 15, 'Harold Abelson', 4, 0, NULL, 'https://images.unsplash.com/photo-1497633762265-9d179a990aa6?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (71, 'Compilers: Principles, Tech & Tools', 'Dragon Book on compiler construction design', 95.00, 18, 'Alfred Aho', 4, 0, NULL, 'https://images.unsplash.com/photo-1550399105-c4dbb6779758?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (72, 'Clean Architecture', 'Craftsmans Guide to Software Structure and Design', 38.00, 50, 'Robert C. Martin', 4, 0, NULL, 'https://images.unsplash.com/photo-1618666012174-83b441c0bc76?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (73, 'Domain-Driven Design', 'Tackling Complexity in the Heart of Software', 59.99, 22, 'Eric Evans', 4, 0, NULL, 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (74, 'Designing Data-Intensive Applications', 'Guide to databases, distributed systems, architectures', 44.99, 55, 'Martin Kleppmann', 4, 0, NULL, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (75, 'Working Effectively with Legacy Code', 'Strategies to modify code safely without tests', 42.00, 28, 'Michael Feathers', 4, 0, NULL, 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (76, 'Test Driven Development', 'By Example guide to TDD methodology', 39.50, 30, 'Kent Beck', 4, 0, NULL, 'https://images.unsplash.com/photo-1600132806370-bf17e65e942f?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (77, 'Patterns of Enterprise Application Arch', 'Martin Fowler classic architecture book', 55.00, 24, 'Martin Fowler', 4, 0, NULL, 'https://images.unsplash.com/photo-1513001900722-370f803f498d?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (78, 'Continuous Delivery', 'Reliable Software Releases through Build Test Automation', 48.00, 30, 'Jez Humble', 4, 0, NULL, 'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (79, 'Computer Networking', 'A Top-Down Approach guide to networks', 120.00, 15, 'James Kurose', 4, 0, NULL, 'https://images.unsplash.com/photo-1515879218367-8466d910aaa4?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (80, 'Database System Concepts', 'Comprehensive guide to database design and use', 135.00, 10, 'Abraham Silberschatz', 4, 0, NULL, 'https://images.unsplash.com/photo-1501504905252-473c47e087f8?w=500');

-- Products for Sports & Outdoors (Category 5)
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (81, 'Hydro Flask 32 oz Wide Mouth', 'Insulated vacuum stainless steel water bottle', 44.95, 80, 'Hydro Flask', 5, 0, NULL, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (82, 'Ultralight Backpacking Tent', 'Big Agnes lightweight double-walled outdoor tent', 399.95, 12, 'Big Agnes', 5, 0, NULL, 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (83, 'Mummy Sleeping Bag', 'Thermarest highly compact warm sleeping bag', 269.95, 20, 'Therm-a-Rest', 5, 0, NULL, 'https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (84, 'Hiking Backpack 65L', 'Osprey heavy-duty multi-day hiking pack', 260.00, 18, 'Osprey', 5, 0, NULL, 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (85, 'Trail Running Shoes', 'Salomon speedcross waterproof outdoor sneakers', 140.00, 45, 'Salomon', 5, 0, NULL, 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (86, 'Carbon Trekking Poles', 'Black Diamond lightweight collapsible poles', 169.95, 30, 'Black Diamond', 5, 0, NULL, 'https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (87, 'Portable Camping Stove', 'MSR pocketrocket micro lightweight stove burner', 89.95, 50, 'MSR', 5, 0, NULL, 'https://images.unsplash.com/photo-1526253038957-bce54e05968e?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (88, 'Inflatable Kayak Explorer K2', 'Intex 2-person water kayak with paddles', 159.00, 15, 'Intex', 5, 0, NULL, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (89, 'Mountain Bike', 'Trek hybrid trail bike with front suspension', 899.00, 8, 'Trek', 5, 0, NULL, 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (90, 'Road Cycling Helmet', 'Giro safety protective cycling helmet', 120.00, 25, 'Giro', 5, 0, NULL, 'https://images.unsplash.com/photo-1557803175-ee7c965737ed?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (91, 'Resistance Bands Set', 'Premium exercise elastic pull loop bands', 19.95, 150, 'Fit Simplify', 5, 0, NULL, 'https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (92, 'Adjustable Dumbbells Pair', 'Bowflex SelectTech heavy selectable weight dumbells', 429.00, 12, 'Bowflex', 5, 0, NULL, 'https://images.unsplash.com/photo-1638536532686-d610adfc8e5c?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (93, 'Premium Yoga Mat', 'Manduka non-slip high-density yoga exercise mat', 120.00, 40, 'Manduka', 5, 0, NULL, 'https://images.unsplash.com/photo-1599447421416-3414500d18a5?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (94, 'Golf Driver', 'Callaway rogue st max golf club', 549.99, 10, 'Callaway', 5, 0, NULL, 'https://images.unsplash.com/photo-1535131749006-b7f58c99034b?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (95, 'Tennis Racket', 'Wilson pro staff high precision racket', 229.00, 20, 'Wilson', 5, 0, NULL, 'https://images.unsplash.com/photo-1622279457486-62dcc4a4b1ca?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (96, 'Soccer Ball', 'Adidas Champions League official replica match ball', 39.99, 60, 'Adidas', 5, 0, NULL, 'https://images.unsplash.com/photo-1579952363873-27f3bade9f55?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (97, 'Basketball', 'Spalding TF-1000 indoor leather basketball', 45.00, 50, 'Spalding', 5, 0, NULL, 'https://images.unsplash.com/photo-1519766304817-4f37bda74a27?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (98, 'Snorkel and Mask Set', 'Cressi professional panoramic viewing dive mask', 59.99, 35, 'Cressi', 5, 0, NULL, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (99, 'Polarized Sports Sunglasses', 'Oakley half jacket lightweight glasses', 189.00, 30, 'Oakley', 5, 0, NULL, 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=500');
INSERT INTO products (id, name, description, price, stock, brand, category_id, version, admin_user_id, image_url) VALUES (100, 'GPS Running Watch', 'Garmin Forerunner active running fitness smartwatch', 299.99, 25, 'Garmin', 5, 0, NULL, 'https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=500');

-- Users
-- Admin password: admin123  (BCrypt strength 10)
-- Customer password: password123  (BCrypt strength 10)
-- Dealer password: password123
-- Supplier password: password123
INSERT INTO users (id, first_name, last_name, email, password, phone, role, date_of_birth, enabled) VALUES 
(1, 'System', 'Admin', 'admin@gmail.com', '$2a$10$fnuZdatc8I1hhENYC7IeB.OVI8idZQSd1oUbxaXPLi9Pqdd3lsYci', '1234567890', 'ADMIN', '1990-01-01', true),
(2, 'John', 'Doe', 'john@example.com', '$2a$10$t0Oho12JIo4Un9jru2mn9.USC7Iz9yJyoeoD29X/c0AkQUhZDIa5u', '0987654321', 'CUSTOMER', '1995-05-15', true),
(3, 'Jane', 'Smith', 'jane@example.com', '$2a$10$t0Oho12JIo4Un9jru2mn9.USC7Iz9yJyoeoD29X/c0AkQUhZDIa5u', '5555555555', 'CUSTOMER', '1992-08-22', true),
(4, 'Seller', 'One', 'dealer@gmail.com', '$2a$10$t0Oho12JIo4Un9jru2mn9.USC7Iz9yJyoeoD29X/c0AkQUhZDIa5u', '2222222222', 'DEALER', '1990-01-01', true),
(5, 'Supplier', 'One', 'supplier@gmail.com', '$2a$10$t0Oho12JIo4Un9jru2mn9.USC7Iz9yJyoeoD29X/c0AkQUhZDIa5u', '3333333333', 'SUPPLIER', '1990-01-01', true);

-- Customer Details
INSERT INTO customer_details (id, user_id) VALUES 
(1, 2),
(2, 3);

-- Dealer Details
INSERT INTO dealer_details (id, user_id, verified) VALUES 
(1, 4, true);

-- Supplier Details
INSERT INTO supplier_details (id, user_id, verified) VALUES 
(1, 5, true);

-- Wallets
INSERT INTO wallets (id, user_id, balance) VALUES 
(1, 1, 0.00),
(2, 2, 0.00),
(3, 3, 0.00),
(4, 4, 1000.00),
(5, 5, 0.00);

-- Carts
INSERT INTO carts (id, user_id, total_price) VALUES 
(1, 1, 0.00),
(2, 2, 0.00),
(3, 3, 0.00),
(4, 4, 0.00),
(5, 5, 0.00);

-- Wishlists
INSERT INTO wishlists (id, user_id) VALUES 
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5);

-- Addresses
INSERT INTO addresses (id, house_no, street, city, state, country, pincode, user_id, is_default) VALUES 
(1, '100', 'Admin Rd', 'System City', 'Admin State', 'USA', '12345', 1, true),
(2, '12A', 'Maple Street', 'Springfield', 'IL', 'USA', '62701', 2, true),
(3, '45B', 'Oak Avenue', 'Austin', 'TX', 'USA', '73301', 3, true);

-- Wishlist Items
INSERT INTO wishlist_items (wishlist_id, product_id) VALUES 
(2, 1),
(2, 3),
(3, 2);

-- Reviews
INSERT INTO reviews (id, comment, rating, review_date, product_id, user_id) VALUES 
(1, 'Amazing phone, highly recommend!', 5, '2026-07-01 10:00:00', 1, 2),
(2, 'Great laptop, very fast.', 4, '2026-07-02 14:30:00', 3, 3),
(3, 'Good phone, but battery could be better.', 4, '2026-07-03 09:15:00', 2, 2);

-- Orders
INSERT INTO orders (id, order_date, order_status, payment_status, total_amount, user_id) VALUES 
(1, '2026-07-10 11:00:00', 'DELIVERED', 'SUCCESS', 999.99, 2),
(2, '2026-07-12 15:00:00', 'SHIPPED', 'SUCCESS', 1254.98, 3);

-- Order Items
INSERT INTO order_items (id, price, quantity, order_id, product_id) VALUES 
(1, 999.99, 1, 1, 1),
(2, 1199.99, 1, 2, 2),
(3, 54.99, 1, 2, 62);

-- Payments
INSERT INTO payments (id, payment_date, payment_method, status, transaction_id, order_id) VALUES 
(1, '2026-07-10 11:05:00', 'CARD', 'SUCCESS', 'TXN-9823748234', 1),
(2, '2026-07-12 15:05:00', 'UPI', 'SUCCESS', 'TXN-0984320984', 2);

-- Coupons
INSERT INTO coupons (id, code, discount_type, discount_value, min_order_value, expiry_date, active, created_by) VALUES
(1, 'WELCOME50', 'FIXED', 50.00, 200.00, '2027-12-31', true, 1),
(2, 'SAVE10', 'PERCENTAGE', 10.00, 100.00, '2027-12-31', true, 1),
(3, 'FESTIVE25', 'PERCENTAGE', 25.00, 500.00, '2027-12-31', true, 1),
(4, 'SUPER100', 'FIXED', 100.00, 1000.00, '2027-12-31', true, 1);

-- Product Images
INSERT INTO product_images (id, product_id, image_url) VALUES
(1, 1, 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500'),
(2, 2, 'https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500'),
(3, 3, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500'),
(4, 4, 'https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?w=500'),
(5, 5, 'https://images.unsplash.com/photo-1593642632823-8f785ba67e45?w=500'),
(6, 6, 'https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=500'),
(7, 7, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500'),
(8, 8, 'https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=500'),
(9, 9, 'https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=500'),
(10, 10, 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=500'),
(11, 11, 'https://images.unsplash.com/photo-1592496001020-d31bd830651f?w=500'),
(12, 12, 'https://images.unsplash.com/photo-1565849906660-f19747a06c88?w=500'),
(13, 13, 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=500'),
(14, 14, 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=500'),
(15, 15, 'https://images.unsplash.com/photo-1578301978693-85fa9c0320b9?w=500'),
(16, 16, 'https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=500'),
(17, 17, 'https://images.unsplash.com/photo-1605901309584-818e25960a8f?w=500'),
(18, 18, 'https://images.unsplash.com/photo-1622979135225-d2ba269cf1ac?w=500'),
(19, 19, 'https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?w=500'),
(20, 20, 'https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?w=500'),
(21, 21, 'https://images.unsplash.com/photo-1551028719-00167b16eac5?w=500'),
(22, 22, 'https://images.unsplash.com/photo-1542272604-787c3835535d?w=500'),
(23, 23, 'https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=500'),
(24, 24, 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=500'),
(25, 25, 'https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=500'),
(26, 26, 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=500'),
(27, 27, 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=500'),
(28, 28, 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=500'),
(29, 29, 'https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=500'),
(30, 30, 'https://images.unsplash.com/photo-1601924994987-69e26d50dc26?w=500'),
(31, 31, 'https://images.unsplash.com/photo-1544923246-77307dd654cb?w=500'),
(32, 32, 'https://images.unsplash.com/photo-1506152983158-b4a74a01c721?w=500'),
(33, 33, 'https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=500'),
(34, 34, 'https://images.unsplash.com/photo-1517423568366-8b83523034fd?w=500'),
(35, 35, 'https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=500'),
(36, 36, 'https://images.unsplash.com/photo-1582966772680-860e372bb558?w=500'),
(37, 37, 'https://images.unsplash.com/photo-1604644401890-0bd678c83785?w=500'),
(38, 38, 'https://images.unsplash.com/photo-1534215754734-18e55d13e346?w=500'),
(39, 39, 'https://images.unsplash.com/photo-1624222247344-550fb8ecf7db?w=500'),
(40, 40, 'https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=500'),
(41, 41, 'https://images.unsplash.com/photo-1593618998160-e34014e67546?w=500'),
(42, 42, 'https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=500'),
(43, 43, 'https://images.unsplash.com/photo-1594385208974-2e75f9d8ab48?w=500'),
(44, 44, 'https://images.unsplash.com/photo-1599940824399-b87987ceb72a?w=500'),
(45, 45, 'https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=500'),
(46, 46, 'https://images.unsplash.com/photo-1578643463396-0997cb5328c1?w=500'),
(47, 47, 'https://images.unsplash.com/photo-1585238342024-78d387f4a707?w=500'),
(48, 48, 'https://images.unsplash.com/photo-1621972750749-0fbb1abb7736?w=500'),
(49, 49, 'https://images.unsplash.com/photo-1610701596007-11502861dcfa?w=500'),
(50, 50, 'https://images.unsplash.com/photo-1520580413066-ac45757bd7a1?w=500'),
(51, 51, 'https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=500'),
(52, 52, 'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=500'),
(53, 53, 'https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=500'),
(54, 54, 'https://images.unsplash.com/photo-1558317374-067fb5f30001?w=500'),
(55, 55, 'https://images.unsplash.com/photo-1568605117036-5fe5e7bab0b7?w=500'),
(56, 56, 'https://images.unsplash.com/photo-1601625463687-25541fb7c167?w=500'),
(57, 57, 'https://images.unsplash.com/photo-1505797149-43b0069ec26b?w=500'),
(58, 58, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=500'),
(59, 59, 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500'),
(60, 60, 'https://images.unsplash.com/photo-1574672280200-c0202672a2c0?w=500'),
(61, 61, 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500'),
(62, 62, 'https://images.unsplash.com/photo-1629654297299-c8506221ca97?w=500'),
(63, 63, 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=500'),
(64, 64, 'https://images.unsplash.com/photo-1610116306796-6fea9f4fae38?w=500'),
(65, 65, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=500'),
(66, 66, 'https://images.unsplash.com/photo-1606326608606-aa0b62935f2b?w=500'),
(67, 67, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500'),
(68, 68, 'https://images.unsplash.com/photo-1516979187457-637abb4f9353?w=500'),
(69, 69, 'https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?w=500'),
(70, 70, 'https://images.unsplash.com/photo-1497633762265-9d179a990aa6?w=500'),
(71, 71, 'https://images.unsplash.com/photo-1550399105-c4dbb6779758?w=500'),
(72, 72, 'https://images.unsplash.com/photo-1618666012174-83b441c0bc76?w=500'),
(73, 73, 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=500'),
(74, 74, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500'),
(75, 75, 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=500'),
(76, 76, 'https://images.unsplash.com/photo-1600132806370-bf17e65e942f?w=500'),
(77, 77, 'https://images.unsplash.com/photo-1513001900722-370f803f498d?w=500'),
(78, 78, 'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=500'),
(79, 79, 'https://images.unsplash.com/photo-1515879218367-8466d910aaa4?w=500'),
(80, 80, 'https://images.unsplash.com/photo-1501504905252-473c47e087f8?w=500'),
(81, 81, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=500'),
(82, 82, 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=500'),
(83, 83, 'https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?w=500'),
(84, 84, 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500'),
(85, 85, 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=500'),
(86, 86, 'https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=500'),
(87, 87, 'https://images.unsplash.com/photo-1526253038957-bce54e05968e?w=500'),
(88, 88, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=500'),
(89, 89, 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=500'),
(90, 90, 'https://images.unsplash.com/photo-1557803175-ee7c965737ed?w=500'),
(91, 91, 'https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=500'),
(92, 92, 'https://images.unsplash.com/photo-1638536532686-d610adfc8e5c?w=500'),
(93, 93, 'https://images.unsplash.com/photo-1599447421416-3414500d18a5?w=500'),
(94, 94, 'https://images.unsplash.com/photo-1535131749006-b7f58c99034b?w=500'),
(95, 95, 'https://images.unsplash.com/photo-1622279457486-62dcc4a4b1ca?w=500'),
(96, 96, 'https://images.unsplash.com/photo-1579952363873-27f3bade9f55?w=500'),
(97, 97, 'https://images.unsplash.com/photo-1519766304817-4f37bda74a27?w=500'),
(98, 98, 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=500'),
(99, 99, 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=500'),
(100, 100, 'https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=500');
