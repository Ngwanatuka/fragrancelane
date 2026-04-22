import re
import os

files_to_merge = [
    "restored_backup.sql",
    "backup_feb24.sql",
    "backup_20260422_122009.sql"
]

raw_users = []
raw_orders = []
raw_order_items = []

new_order_id = 1000
new_order_item_id = 1000

def parse_sql_values_string(sql_str):
    val_str = sql_str.split("VALUES ")[1].strip()
    if val_str.endswith(";"):
        val_str = val_str[:-1]
    
    tuples = []
    in_string = False
    escape = False
    current_tuple = ""
    depth = 0
    
    for char in val_str:
        if escape:
            current_tuple += char
            escape = False
            continue
        if char == "'":
            in_string = not in_string
            current_tuple += char
            continue
        if char == '\\':
            escape = True
            current_tuple += char
            continue
        
        if not in_string:
            if char == '(':
                if depth == 0:
                    current_tuple = ""
                else:
                    current_tuple += char
                depth += 1
            elif char == ')':
                depth -= 1
                if depth == 0:
                    tuples.append(current_tuple)
                else:
                    current_tuple += char
            else:
                if depth > 0:
                    current_tuple += char
        else:
            current_tuple += char
    return tuples

def split_tuple(t_str):
    fields = []
    in_quote = False
    escape = False
    current = ""
    for char in t_str:
        if escape:
            current += char
            escape = False
        elif char == "'":
            in_quote = not in_quote
            current += char
        elif char == '\\':
            escape = True
            current += char
        elif char == ',' and not in_quote:
            fields.append(current)
            current = ""
        else:
            current += char
    fields.append(current)
    return fields

def process_file(filename):
    if not os.path.exists(filename):
        return
    with open(filename, 'r', encoding='utf-8') as f:
        content = f.read()
        
    for match in re.finditer(r"INSERT INTO `users` VALUES (.*?);", content, re.DOTALL):
        for t in parse_sql_values_string(match.group(0)):
            raw_users.append((filename, split_tuple(t)))
            
    for match in re.finditer(r"INSERT INTO `orders` VALUES (.*?);", content, re.DOTALL):
        for t in parse_sql_values_string(match.group(0)):
            raw_orders.append((filename, split_tuple(t)))
            
    for match in re.finditer(r"INSERT INTO `order_items` VALUES (.*?);", content, re.DOTALL):
        for t in parse_sql_values_string(match.group(0)):
            raw_order_items.append((filename, split_tuple(t)))

for f in files_to_merge:
    process_file(f)

max_user_len = max([len(t) for _, t in raw_users]) if raw_users else 0
max_order_len = max([len(t) for _, t in raw_orders]) if raw_orders else 0
max_item_len = max([len(t) for _, t in raw_order_items]) if raw_order_items else 0

order_map = {}

final_users = []
final_orders = []
final_items = []

# Process Users (Keep original IDs to preserve relations with existing DB)
for filename, t in raw_users:
    while len(t) < max_user_len:
        t.append('NULL')
    final_users.append("(" + ",".join(t) + ")")

# Process Orders (Remap order IDs to prevent collision)
for filename, t in raw_orders:
    old_id = t[0].strip()
    # t[1] is user_id, keep it the same!
    
    order_map[f"{filename}_{old_id}"] = str(new_order_id)
    t[0] = str(new_order_id)
    
    while len(t) < max_order_len:
        t.append('NULL')
    final_orders.append("(" + ",".join(t) + ")")
    new_order_id += 1

# Process Order Items (Remap item IDs and order IDs)
for filename, t in raw_order_items:
    old_id = t[0].strip()
    old_order_id = t[1].strip()
    
    t[0] = str(new_order_item_id)
    t[1] = order_map.get(f"{filename}_{old_order_id}", old_order_id)
    
    while len(t) < max_item_len:
        t.append('NULL')
    final_items.append("(" + ",".join(t) + ")")
    new_order_item_id += 1

with open('merged_historical_sales.sql', 'w', encoding='utf-8') as f:
    f.write("/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;\n")
    if final_users:
        f.write("INSERT IGNORE INTO `users` VALUES\n" + ",\n".join(final_users) + ";\n\n")
    if final_orders:
        f.write("INSERT IGNORE INTO `orders` VALUES\n" + ",\n".join(final_orders) + ";\n\n")
    if final_items:
        f.write("INSERT IGNORE INTO `order_items` VALUES\n" + ",\n".join(final_items) + ";\n\n")
    f.write("/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;\n")

print(f"Merged {len(final_users)} users, {len(final_orders)} orders, {len(final_items)} order items.")
