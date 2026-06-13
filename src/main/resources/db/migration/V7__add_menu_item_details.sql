ALTER TABLE menu_items
    ADD COLUMN ingredients VARCHAR(1000),
    ADD COLUMN origin VARCHAR(200);

UPDATE menu_items SET
    ingredients = 'Bánh tráng, thịt heo, tôm, nấm mèo, cà rốt, miến, hành lá, trứng gà',
    origin = 'Việt Nam'
WHERE name = 'Spring Rolls';

UPDATE menu_items SET
    ingredients = 'Xà lách romaine, phô mai parmesan, bánh mì nướng, sốt Caesar, thịt gà nướng',
    origin = 'Ý'
WHERE name = 'Salad Caesar';

UPDATE menu_items SET
    ingredients = 'Phi lê cá hồi Na Uy, chanh tươi, bơ, tỏi, thì là, muối biển, tiêu đen',
    origin = 'Na Uy'
WHERE name = 'Grilled Salmon';

UPDATE menu_items SET
    ingredients = 'Thăn bò Úc, sốt tiêu đen, khoai tây nghiền, rau củ nướng, bơ thảo mộc',
    origin = 'Úc'
WHERE name = 'Beef Steak';

UPDATE menu_items SET
    ingredients = 'Mì fettuccine, ức gà, kem tươi, phô mai parmesan, tỏi, nấm, húng quế',
    origin = 'Ý'
WHERE name = 'Chicken Pasta';

UPDATE menu_items SET
    ingredients = 'Tôm hùm, cua, sò điệp, mực, nghêu, chanh, bơ tỏi, rau thơm',
    origin = 'Việt Nam (hải sản nhập khẩu)'
WHERE name = 'Seafood Platter';

UPDATE menu_items SET
    ingredients = 'Sô cô la đen 70%, bơ, trứng, đường, bột mì, kem tươi',
    origin = 'Pháp'
WHERE name = 'Chocolate Lava';

UPDATE menu_items SET
    ingredients = 'Bánh ladyfinger, mascarpone, cà phê espresso, trứng, cacao, rượu Marsala',
    origin = 'Ý'
WHERE name = 'Tiramisu';

UPDATE menu_items SET
    ingredients = 'Trái cây theo mùa (cam, dứa, dưa hấu), đường, đá viên',
    origin = 'Việt Nam'
WHERE name = 'Fresh Juice';

UPDATE menu_items SET
    ingredients = 'Rượu rum, nước cốt chanh, syrup, đường, đá, trái cây tươi trang trí',
    origin = 'Cuba'
WHERE name = 'Cocktail';
