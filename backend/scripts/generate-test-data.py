#!/usr/bin/env python3
"""
向 HBase 插入测试数据
需要先启动 HBase Thrift 服务: hbase-daemon.sh start thrift
"""

import happybase
import random
import time
from datetime import datetime, timedelta

# 连接 HBase Thrift (默认端口 9090)
connection = happybase.Connection('localhost', 9090)
connection.open()

# 1. 向 user_log 表插入用户行为数据
table_user_log = connection.table('user_log')
users = [f'user_{i:04d}' for i in range(1, 101)]
actions = ['click', 'view', 'purchase', 'add_to_cart', 'favorite']
products = [f'product_{i:04d}' for i in range(1, 501)]

print("Inserting into user_log...")
for i in range(1000):
    user = random.choice(users)
    action = random.choice(actions)
    product = random.choice(products)
    ts = int(time.time() * 1000) - random.randint(0, 86400000)  # 最近一天
    row_key = f"{user}_{ts}"
    data = {
        b'info:user_id': user.encode(),
        b'info:action_time': str(ts).encode(),
        b'event:action': action.encode(),
        b'event:product_id': product.encode(),
        b'event:quantity': str(random.randint(1, 5)).encode(),
    }
    table_user_log.put(row_key.encode(), data)
print("Done.")

# 2. 向 product_stats 表插入商品统计数据
table_product_stats = connection.table('product_stats')
print("Inserting into product_stats...")
for product in products:
    row_key = product
    data = {
        b'dim:product_name': f"商品_{product}".encode(),
        b'dim:category': f"category_{random.randint(1, 20)}".encode(),
        b'metric:views': str(random.randint(1000, 100000)).encode(),
        b'metric:purchases': str(random.randint(10, 5000)).encode(),
        b'metric:revenue': str(random.randint(1000, 50000)).encode(),
    }
    table_product_stats.put(row_key.encode(), data)
print("Done.")

# 3. 向 video_features 表插入视频特征
table_video_features = connection.table('video_features')
print("Inserting into video_features...")
videos = [f'video_{i:05d}' for i in range(1, 2001)]
for video in videos:
    row_key = video
    data = {
        b'content:title': f"视频标题_{video}".encode(),
        b'content:duration': str(random.randint(30, 3600)).encode(),
        b'embedding:feature': ','.join(str(random.random()) for _ in range(128)).encode(),
    }
    table_video_features.put(row_key.encode(), data)
print("Done.")

connection.close()
print("All data inserted.")
