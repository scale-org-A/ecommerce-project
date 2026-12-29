import pandas as pd
from sqlalchemy import create_engine, text
import re
import random
from datetime import datetime, timedelta
from collections import defaultdict

import os
DB_URL = os.getenv('DATABASE_URL', 'mysql+pymysql://root:1234@localhost/ecommerce_db')

BCRYPT_HASH = '$2a$10$aeFyLvwmm9xvTtAzfDGUveWWimLRLc5hbOpiRFlDQsvGFIgNlu4UK'
DB_URL = "mysql+pymysql://root:1234@localhost/ecommerce_db"
engine = create_engine(DB_URL)

def log(msg):
    print(f"[{datetime.now().strftime('%H:%M:%S')}] {msg}")

def sanitize(val):
    if not isinstance(val, str):
        return val
    return re.sub(r'<[^>]*>', '', str(val)).strip()

def random_date_last_12_months():
    days_ago = random.randint(0, 365)
    hours = random.randint(0, 23)
    minutes = random.randint(0, 59)
    return datetime.now() - timedelta(days=days_ago, hours=hours, minutes=minutes)

def cleanup():
    log("Veritabanı kontrol ediliyor...")
    with engine.connect() as conn:
        result = conn.execute(text("SELECT COUNT(*) FROM users"))
        count = result.scalar()
        if count > 0:
            log("Veritabanı dolu, temizleme atlanıyor.")
            return
    log("Veritabanı temizleniyor...")
    with engine.begin() as conn:
        conn.execute(text("SET FOREIGN_KEY_CHECKS=0"))
        conn.execute(text("DELETE FROM reviews"))
        conn.execute(text("DELETE FROM returns"))
        conn.execute(text("DELETE FROM shipments"))
        conn.execute(text("DELETE FROM order_items"))
        conn.execute(text("DELETE FROM orders"))
        conn.execute(text("DELETE FROM products"))
        conn.execute(text("DELETE FROM customer_profiles"))
        conn.execute(text("DELETE FROM carts"))
        conn.execute(text("DELETE FROM cart_items"))
        conn.execute(text("DELETE FROM stores"))
        conn.execute(text("DELETE FROM refresh_tokens"))
        conn.execute(text("DELETE FROM activity_logs"))
        # Sadece ETL kullanıcılarını sil, manuel eklenenler korunsun
        conn.execute(text("DELETE FROM users WHERE id BETWEEN 101 AND 450"))
        conn.execute(text("DELETE FROM users WHERE id BETWEEN 10001 AND 10005"))
        conn.execute(text("DELETE FROM users WHERE email = 'admin@test.com'"))
        conn.execute(text("DELETE FROM categories"))
        conn.execute(text("SET FOREIGN_KEY_CHECKS=1"))
    log("Temizleme tamamlandı.")

def load_categories():
    log("Kategoriler yükleniyor...")
    categories = [
        {'id': 1, 'name': 'Electronics', 'slug': 'electronics', 'parent_id': None},
        {'id': 2, 'name': 'Clothing', 'slug': 'clothing', 'parent_id': None},
        {'id': 3, 'name': 'Home & Garden', 'slug': 'home-garden', 'parent_id': None},
        {'id': 4, 'name': 'Sports', 'slug': 'sports', 'parent_id': None},
        {'id': 5, 'name': 'Books', 'slug': 'books', 'parent_id': None},
        {'id': 6, 'name': 'Beauty', 'slug': 'beauty', 'parent_id': None},
        {'id': 7, 'name': 'Toys', 'slug': 'toys', 'parent_id': None},
        {'id': 8, 'name': 'Food', 'slug': 'food', 'parent_id': None},
        {'id': 9, 'name': 'Automotive', 'slug': 'automotive', 'parent_id': None},
        {'id': 10, 'name': 'Other', 'slug': 'other', 'parent_id': None},
    ]
    pd.DataFrame(categories).to_sql('categories', engine, if_exists='append', index=False)
    log(f"{len(categories)} kategori yüklendi.")

def load_stores():
    log("Mağazalar ve kurumsal kullanıcılar yükleniyor...")
    corporate_users = [
        {'id': 10001, 'email': 'tech@store.com', 'password_hash': BCRYPT_HASH, 'role': 'CORPORATE', 'gender': None, 'first_name': 'Tech', 'last_name': 'Manager', 'created_at': datetime.now()},
        {'id': 10002, 'email': 'fashion@store.com', 'password_hash': BCRYPT_HASH, 'role': 'CORPORATE', 'gender': None, 'first_name': 'Fashion', 'last_name': 'Manager', 'created_at': datetime.now()},
        {'id': 10003, 'email': 'home@store.com', 'password_hash': BCRYPT_HASH, 'role': 'CORPORATE', 'gender': None, 'first_name': 'Home', 'last_name': 'Manager', 'created_at': datetime.now()},
        {'id': 10004, 'email': 'sport@store.com', 'password_hash': BCRYPT_HASH, 'role': 'CORPORATE', 'gender': None, 'first_name': 'Sport', 'last_name': 'Manager', 'created_at': datetime.now()},
        {'id': 10005, 'email': 'book@store.com', 'password_hash': BCRYPT_HASH, 'role': 'CORPORATE', 'gender': None, 'first_name': 'Book', 'last_name': 'Manager', 'created_at': datetime.now()},
    ]
    pd.DataFrame(corporate_users).to_sql('users', engine, if_exists='append', index=False)

    stores = [
        {'id': 1, 'owner_id': 10001, 'name': 'TechStore', 'status': 'ACTIVE', 'created_at': datetime.now()},
        {'id': 2, 'owner_id': 10002, 'name': 'FashionHub', 'status': 'ACTIVE', 'created_at': datetime.now()},
        {'id': 3, 'owner_id': 10003, 'name': 'HomeGoods', 'status': 'ACTIVE', 'created_at': datetime.now()},
        {'id': 4, 'owner_id': 10004, 'name': 'SportZone', 'status': 'ACTIVE', 'created_at': datetime.now()},
        {'id': 5, 'owner_id': 10005, 'name': 'BookWorld', 'status': 'ACTIVE', 'created_at': datetime.now()},
    ]
    pd.DataFrame(stores).to_sql('stores', engine, if_exists='append', index=False)
    log(f"5 mağaza yüklendi.")

def load_users():
    log("Bireysel kullanıcılar yükleniyor...")

    first_names = ['James', 'John', 'Robert', 'Michael', 'William', 'David', 'Richard',
                   'Joseph', 'Thomas', 'Charles', 'Mary', 'Patricia', 'Jennifer', 'Linda',
                   'Barbara', 'Elizabeth', 'Susan', 'Jessica', 'Sarah', 'Karen']
    last_names = ['Smith', 'Johnson', 'Williams', 'Brown', 'Jones', 'Garcia', 'Miller',
                  'Davis', 'Wilson', 'Taylor', 'Anderson', 'Thomas', 'Jackson', 'White',
                  'Harris', 'Martin', 'Thompson', 'Young', 'Robinson', 'Lewis']

    df = pd.read_csv(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'datasets', 'E-commerce Customer Behavior - Sheet1.csv'))
    df.columns = df.columns.str.strip()
    df = df.drop_duplicates(subset=['Customer ID'])
    df = df.dropna(subset=['Customer ID'])

    users = []
    profiles = []
    for i, (_, row) in enumerate(df.iterrows()):
        user_id = int(row['Customer ID'])
        users.append({
            'id': user_id,
            'email': f"customer{user_id}@ecommerce.com",
            'password_hash': BCRYPT_HASH,
            'role': 'INDIVIDUAL',
            'gender': sanitize(str(row.get('Gender', ''))),
            'first_name': first_names[i % len(first_names)],
            'last_name': last_names[i % len(last_names)],
            'created_at': datetime.now()
        })
        profiles.append({
            'user_id': user_id,
            'age': int(row['Age']) if pd.notna(row.get('Age')) else None,
            'city': sanitize(str(row.get('City', ''))),
            'membership_type': sanitize(str(row.get('Membership Type', 'Bronze'))),
            'total_spend': float(row['Total Spend']) if pd.notna(row.get('Total Spend')) else 0.0,
            'items_purchased': int(row['Items Purchased']) if pd.notna(row.get('Items Purchased')) else 0,
            'avg_rating': float(row['Average Rating']) if pd.notna(row.get('Average Rating')) else 0.0,
            'discount_applied': bool(row.get('Discount Applied', False)),
            'satisfaction_level': sanitize(str(row.get('Satisfaction Level', '')))
        })

    pd.DataFrame(users).to_sql('users', engine, if_exists='append', index=False)
    pd.DataFrame(profiles).to_sql('customer_profiles', engine, if_exists='append', index=False)
    log(f"{len(users)} kullanıcı yüklendi.")

def load_products():
    log("Ürünler yükleniyor...")
    df = pd.read_csv(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'datasets', 'amazon.csv'))
    df.columns = df.columns.str.strip()
    df = df.drop_duplicates(subset=['product_id'])
    df = df.dropna(subset=['product_id', 'product_name'])
    df = df.head(1000)

    category_map = {
        'electronics': 1, 'computer': 1, 'phone': 1, 'camera': 1,
        'cloth': 2, 'fashion': 2, 'shirt': 2, 'dress': 2,
        'home': 3, 'kitchen': 3, 'garden': 3,
        'sport': 4, 'fitness': 4,
        'book': 5,
        'beauty': 6, 'skin': 6, 'hair': 6,
        'toy': 7, 'game': 7,
        'food': 8, 'grocery': 8,
        'car': 9, 'auto': 9,
    }

    def get_category(cat_str):
        if pd.isna(cat_str):
            return 10
        cat_lower = str(cat_str).lower()
        for keyword, cat_id in category_map.items():
            if keyword in cat_lower:
                return cat_id
        return 10

    def parse_price(price_str):
        if pd.isna(price_str):
            return 9.99
        cleaned = re.sub(r'[^\d.]', '', str(price_str))
        try:
            return round(float(cleaned), 2)
        except:
            return 9.99

    products = []
    for i, row in enumerate(df.itertuples(), 1):
        products.append({
            'id': i,
            'store_id': (i % 5) + 1,
            'category_id': get_category(getattr(row, 'category', '')),
            'sku': sanitize(str(row.product_id))[:50],
            'name': sanitize(str(row.product_name))[:255],
            'description': sanitize(str(getattr(row, 'about_product', '')))[:500] if pd.notna(getattr(row, 'about_product', None)) else None,
            'unit_price': parse_price(getattr(row, 'actual_price', 9.99)),
            'stock_quantity': 100,
            'is_active': True,
            'is_deleted': False,
            'created_at': datetime.now()
        })

    pd.DataFrame(products).to_sql('products', engine, if_exists='append', index=False)
    log(f"{len(products)} ürün yüklendi.")

def sync_customer_profiles_with_orders():
    """CSV'den gelen total_spend ile online_retail siparişleri aynı kişi için uyuşmaz;
    profil tutarlarını gerçek sipariş ve kalem toplamlarıyla hizalar."""
    log("Müşteri profilleri sipariş toplamlarıyla senkronize ediliyor...")
    with engine.begin() as conn:
        conn.execute(text("""
            UPDATE customer_profiles cp
            LEFT JOIN (
                SELECT o.user_id AS uid,
                    COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN o.grand_total ELSE 0 END), 0) AS spent,
                    COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.item_qty ELSE 0 END), 0) AS items
                FROM orders o
                LEFT JOIN (
                    SELECT order_id, SUM(quantity) AS item_qty
                    FROM order_items
                    GROUP BY order_id
                ) oi ON o.id = oi.order_id
                GROUP BY o.user_id
            ) agg ON cp.user_id = agg.uid
            SET cp.total_spend = COALESCE(agg.spent, 0),
                cp.items_purchased = COALESCE(agg.items, 0)
        """))
    log("Profil total_spend / items_purchased siparişlerle güncellendi.")

def load_orders():
    log("Siparişler yükleniyor...")
    import random as _random
    ship_df = pd.read_csv(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'datasets', 'Train.csv'), encoding='utf-8', on_bad_lines='skip')

    with engine.connect() as conn:
        result = conn.execute(text("SELECT id FROM users WHERE role='INDIVIDUAL'"))
        valid_user_ids = list({row[0] for row in result})
        store_categories = {1: [1], 2: [2], 3: [3], 4: [4], 5: [5]}
        store_products = {}
        for store_id, cat_ids in store_categories.items():
            for cat_id in cat_ids:
                rows = conn.execute(text(
                    f"SELECT id FROM products WHERE store_id={store_id} AND category_id={cat_id}"
                )).fetchall()
                if rows:
                    store_products[store_id] = [r[0] for r in rows]
                else:
                    rows = conn.execute(text(
                        f"SELECT id FROM products WHERE store_id={store_id}"
                    )).fetchall()
                    store_products[store_id] = [r[0] for r in rows]

    orders_list = []
    order_items = []
    order_id = 1
    status_weights = ['DELIVERED', 'DELIVERED', 'DELIVERED', 'SHIPPED', 'CONFIRMED', 'PENDING', 'CANCELLED']
    payment_list = ['CREDIT_CARD', 'DEBIT_CARD', 'STRIPE', 'BANK_TRANSFER']

    for user_id in valid_user_ids:
        num_orders = _random.randint(2, 5)
        for _ in range(num_orders):
            store_id = _random.randint(1, 5)
            status = _random.choice(status_weights)
            created_at = random_date_last_12_months()
            products = store_products.get(store_id, [])
            if not products:
                continue
            num_items = _random.randint(1, 4)
            selected_products = _random.choices(products, k=num_items)
            grand_total = 0.0
            items_for_order = []
            for product_id in selected_products:
                price = round(_random.uniform(5.0, 500.0), 2)
                qty = _random.randint(1, 3)
                grand_total += price * qty
                items_for_order.append({
                    'order_id': order_id,
                    'product_id': product_id,
                    'quantity': qty,
                    'unit_price_snapshot': price
                })
            orders_list.append({
                'id': order_id,
                'user_id': user_id,
                'store_id': store_id,
                'status': status,
                'grand_total': round(grand_total, 2),
                'payment_method': _random.choice(payment_list),
                'created_at': created_at
            })
            order_items.extend(items_for_order)
            order_id += 1

    pd.DataFrame(orders_list).to_sql('orders', engine, if_exists='append', index=False)
    pd.DataFrame(order_items).to_sql('order_items', engine, if_exists='append', index=False)
    log(f"{len(orders_list)} sipariş, {len(order_items)} kalem yüklendi.")

    shipments = []
    for i, order in enumerate(orders_list):
        ship_row = ship_df.iloc[i % len(ship_df)]
        shipments.append({
            'order_id': order['id'],
            'warehouse_block': str(ship_row.get('Warehouse_block', 'A')),
            'mode_of_shipment': str(ship_row.get('Mode_of_Shipment', 'Ship')),
            'carrier': _random.choice(['DHL', 'FedEx', 'UPS', 'PTT']),
            'tracking_number': f"TRK{order['id']:06d}",
            'status': 'DELIVERED' if order['status'] == 'DELIVERED' else 'PENDING',
            'shipped_at': None,
            'delivered_at': None
        })
    pd.DataFrame(shipments).to_sql('shipments', engine, if_exists='append', index=False)
    log(f"{len(shipments)} kargo kaydı yüklendi.")

def load_reviews():
    log("Yorumlar yükleniyor...")
    df = pd.read_csv(
        os.path.join(os.path.dirname(os.path.abspath(__file__)), 'datasets', 'amazon_reviews_us_Digital_Software_v1_00.tsv'),
        sep='\t',
        on_bad_lines='skip',
    )
    df.columns = df.columns.str.strip()
    df = df.dropna(subset=['customer_id', 'product_id', 'star_rating'])
    df = df.head(2000)

    with engine.connect() as conn:
        result = conn.execute(text("SELECT id FROM users WHERE role='INDIVIDUAL'"))
        valid_user_ids = sorted({row[0] for row in result})
        result2 = conn.execute(text("SELECT id, sku FROM products"))
        product_rows = list(result2)
        sku_to_product_id = {str(r[1]).strip(): r[0] for r in product_rows}
        valid_product_ids = [r[0] for r in product_rows]

    if not valid_user_ids or not valid_product_ids:
        log("Yorum yüklenemedi: bireysel kullanıcı veya ürün bulunamadı.")
        return

    user_ids = list(valid_user_ids)
    reviews = []

    def safe_int_vote(v):
        if pd.isna(v):
            return 0
        try:
            return int(float(v))
        except (ValueError, TypeError):
            return 0

    for i, row in enumerate(df.itertuples(), 1):
        sku_key = sanitize(str(row.product_id))[:50] if pd.notna(row.product_id) else ''
        product_id = sku_to_product_id.get(sku_key)
        if product_id is None:
            product_id = valid_product_ids[i % len(valid_product_ids)]

        stars_raw = row.star_rating
        stars = int(stars_raw) if str(stars_raw).strip().isdigit() else 3
        stars = max(1, min(5, stars))

        body = getattr(row, 'review_body', None)
        reviews.append({
            'user_id': user_ids[i % len(user_ids)],
            'product_id': product_id,
            'star_rating': stars,
            'review_text': sanitize(str(body))[:500] if pd.notna(body) else None,
            'helpful_votes': safe_int_vote(getattr(row, 'helpful_votes', None)),
            'total_votes': safe_int_vote(getattr(row, 'total_votes', None)),
            'sentiment': 'POSITIVE' if stars >= 4 else ('NEGATIVE' if stars <= 2 else 'NEUTRAL'),
            'is_approved': True,
            'created_at': datetime.now(),
        })

    pd.DataFrame(reviews).to_sql('reviews', engine, if_exists='append', index=False)
    log(f"{len(reviews)} yorum yüklendi.")

if __name__ == '__main__':
    log("ETL başlıyor...")
    cleanup()
    load_categories()
    load_stores()
    load_users()
    load_products()
    load_orders()
    sync_customer_profiles_with_orders()
    load_reviews()
    with engine.begin() as conn:
        conn.execute(text(
            f"INSERT INTO users (email, password_hash, role, gender, first_name, last_name, created_at) "
            f"VALUES ('admin@test.com', '{BCRYPT_HASH}', 'ADMIN', NULL, 'Admin', 'User', NOW())"
        ))
    log("Admin kullanıcısı eklendi.")
    log("ETL tamamlandı!")
