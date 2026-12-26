-- V3: Initial seed records for categories, coin products, and gift items

INSERT INTO LIVE_CATEGORY (CATEGORY_CODE, CATEGORY_NAME, SORT_ORDER) VALUES
    ('TALK', '토크/소통', 1),
    ('MUSIC', '음악', 2),
    ('GAME', '게임', 3),
    ('DANCE', '댄스', 4),
    ('COOKING', '요리/먹방', 5);

INSERT INTO PAYMENT_PRODUCT (PRODUCT_CODE, PRODUCT_NAME, PRICE_AMOUNT, CURRENCY_CODE, COIN_AMOUNT, BONUS_COIN_AMOUNT, SORT_ORDER) VALUES
    ('COIN_100', '100 코인', 1200, 'KRW', 100, 0, 1),
    ('COIN_500', '500 코인', 5500, 'KRW', 500, 25, 2),
    ('COIN_1000', '1,000 코인', 11000, 'KRW', 1000, 100, 3),
    ('COIN_5000', '5,000 코인', 55000, 'KRW', 5000, 750, 4);

INSERT INTO GIFT_ITEM (GIFT_NAME, GIFT_PRICE, ANIMATION_URL, GIFT_STATUS, SORT_ORDER) VALUES
    ('하트', 1, 'https://cdn.example.com/gifts/heart.json', 'ACTIVE', 1),
    ('장미', 10, 'https://cdn.example.com/gifts/rose.json', 'ACTIVE', 2),
    ('별풍선', 50, 'https://cdn.example.com/gifts/star.json', 'ACTIVE', 3),
    ('왕관', 500, 'https://cdn.example.com/gifts/crown.json', 'ACTIVE', 4),
    ('스포츠카', 2000, 'https://cdn.example.com/gifts/car.json', 'ACTIVE', 5);
