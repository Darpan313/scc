# Challenge 2: Shipping Cost Calculator

**Time Limit: 60 minutes | 3 Parts | Language: Any**

---

## Background

You are building the cost calculation engine for an online hardware store that partners with Stripe for payments. Merchants use your system to compute shipping costs for customer orders. The system must handle different pricing models, quantity tiers, and promotional rules.

All prices are in **cents** (USD). An order consists of items, each with a product type and quantity.

---

## Part 1 of 3 -- Flat Rate Shipping

### Problem Statement

You are given a shipping price table that maps each product type to a **flat per-unit** shipping cost. Given a list of orders, compute the total shipping cost for each order.

Each order has a unique order ID and contains one or more line items. Each line item specifies a product type and quantity.

### Input Format

```
P
product_type,cost_per_unit
...
O
order_id,L
product_type,quantity
...
order_id,L
product_type,quantity
...
```

- Line 1: Integer `P`, the number of product types in the price table.
- Lines 2..P+1: `product_type,cost_per_unit` (cost in cents).
- Line P+2: Integer `O`, the number of orders.
- For each order:
  - First line: `order_id,L` where `L` is the number of line items.
  - Next `L` lines: `product_type,quantity`

### Output Format

For each order, print one line: `order_id,total_shipping_cost`

Orders should be printed in the same order they appear in the input.

### Constraints

- 1 <= P <= 100
- 1 <= O <= 10,000
- 1 <= L <= 50 (line items per order)
- 1 <= quantity <= 10,000
- 1 <= cost_per_unit <= 100,000
- All product types in orders are guaranteed to exist in the price table
- Product type names: lowercase letters and underscores, 1-30 characters

### Examples

**Example 1**

Input:
```
3
small_parcel,500
medium_box,1200
large_crate,3500
2
ORD001,2
small_parcel,3
medium_box,1
ORD002,1
large_crate,2
```

Step-by-step:
- ORD001: (3 x 500) + (1 x 1200) = 1500 + 1200 = **2700**
- ORD002: (2 x 3500) = **7000**

Output:
```
ORD001,2700
ORD002,7000
```

**Example 2**

Input:
```
1
envelope,150
3
ORD100,1
envelope,1
ORD101,1
envelope,100
ORD102,1
envelope,10000
```

Output:
```
ORD100,150
ORD101,15000
ORD102,1500000
```

### Watch Out For
- Very large quantities: `quantity * cost_per_unit` can reach 10^9, and summing across line items can reach 10^12. Use 64-bit integers.
- Single line item with quantity 1
- Order with many different product types (up to 50)

---

## Part 2 of 3 -- Tiered Pricing

### Problem Statement

Replace the flat per-unit pricing with **tiered pricing**. Each product type now has multiple pricing tiers. Tiers are applied **incrementally** (like tax brackets): the first N units use tier 1's price, the next M units use tier 2's price, and so on.

Tier definition for each product type:

```
product_type,num_tiers
min1,max1,cost1
min2,max2,cost2
...
```

- `min` and `max` define the unit range (inclusive on both ends)
- `min` of the first tier is always `1`
- `max` of the last tier is always `*` (meaning unlimited)
- Tiers are contiguous and non-overlapping

**Important change:** If a single order contains multiple line items of the **same product type**, their quantities are **combined** before applying tiers. This is a key difference from Part 1.

**Example calculation:** If tiers are [1-5 at 500, 6-10 at 400, 11-* at 300] and quantity is 12:
- First 5 units: 5 x 500 = 2500
- Next 5 units: 5 x 400 = 2000
- Remaining 2 units: 2 x 300 = 600
- **Total: 5100**

### Input Format

```
P
product_type,T
min,max,cost_per_unit
...
product_type,T
min,max,cost_per_unit
...
O
order_id,L
product_type,quantity
...
```

- Line 1: Integer `P`, the number of product types.
- For each product type:
  - Line: `product_type,T` where `T` is the number of tiers.
  - Next `T` lines: `min,max,cost_per_unit` (max is an integer or `*`).
- After all product types: Integer `O`, the number of orders.
- For each order: same format as Part 1.

### Output Format

Same as Part 1: `order_id,total_shipping_cost`

### Examples

**Example 1**

Input:
```
2
small_parcel,3
1,10,500
11,50,400
51,*,300
medium_box,2
1,5,1200
6,*,1000
2
ORD001,3
small_parcel,8
medium_box,3
small_parcel,5
ORD002,1
small_parcel,60
```

Step-by-step for ORD001:
- small_parcel: quantity 8 + 5 = **13** (combined!)
  - Tier 1 (1-10): 10 x 500 = 5000
  - Tier 2 (11-50): 3 x 400 = 1200
  - Subtotal: **6200**
- medium_box: quantity 3
  - Tier 1 (1-5): 3 x 1200 = 3600
  - Subtotal: **3600**
- **Total: 9800**

Step-by-step for ORD002:
- small_parcel: quantity 60
  - Tier 1 (1-10): 10 x 500 = 5000
  - Tier 2 (11-50): 40 x 400 = 16000
  - Tier 3 (51-*): 10 x 300 = 3000
  - **Total: 24000**

Output:
```
ORD001,9800
ORD002,24000
```

**Example 2**

Input:
```
1
widget,2
1,100,200
101,*,150
1
ORD999,2
widget,50
widget,51
```

Step-by-step:
- widget: quantity 50 + 51 = **101** (combined)
  - Tier 1 (1-100): 100 x 200 = 20000
  - Tier 2 (101-*): 1 x 150 = 150
  - **Total: 20150**

Output:
```
ORD999,20150
```

### Watch Out For
- **Multiple line items of the same product type** -- must combine quantities before applying tiers. This is the most commonly missed requirement.
- Quantity exactly at a tier boundary (e.g., exactly 10 when tier 1 covers 1-10). All 10 units use tier 1 pricing.
- Quantity of 1 (should use the first tier only)
- Product type with only 1 tier (`1,*,cost`)
- Large quantities hitting the unbounded final tier
- Order mixing products with different numbers of tiers

---

## Part 3 of 3 -- Promotional Discounts and Combined Shipping

### Problem Statement

Extend the system with two new features:

### Feature A -- Promotional Discounts

Promotions can apply to specific product types or to the entire order. Each promotion has a code, a type, and parameters:

| Promo Type | Format | Description |
|---|---|---|
| `PERCENT` | `promo_code,PERCENT,product_type,percentage` | Apply a percentage discount to a specific product type's shipping cost |
| `FLAT` | `promo_code,FLAT,product_type,amount` | Subtract a flat amount from a specific product type's shipping cost |
| `ORDER_PERCENT` | `promo_code,ORDER_PERCENT,percentage` | Apply a percentage discount to the total order shipping cost |

- An order can have **at most one** promotion code applied.
- If a promotion references a product type not in the order, it has no effect.
- Percentage discounts use **floor division** (round down):
  ```
  discounted_cost = cost - floor(cost * percentage / 100)
  ```

### Feature B -- Combined Shipping Discount

If an order contains **3 or more distinct product types**, a combined shipping discount of **10%** is applied to the total order cost.

**Application order:**
1. Calculate tiered shipping cost per product type
2. Apply product-level promotional discounts (PERCENT or FLAT)
3. Sum all product costs for order subtotal
4. Apply order-level promotional discount (ORDER_PERCENT) if applicable
5. Apply combined shipping discount (10%) if 3+ distinct product types
6. Final cost cannot go below zero

### Input Format

```
P
<product types and tiers -- same as Part 2>
R
promo_code,<promo_definition>
...
O
order_id,L[,promo_code]
product_type,quantity
...
```

- Product types and tiers: same format as Part 2
- Line after products: Integer `R`, the number of promotions
- Next `R` lines: promotion definitions
- Line after promotions: Integer `O`, the number of orders
- For each order: `order_id,L[,promo_code]` (promo_code is optional), followed by `L` line items

### Output Format

Same as before: `order_id,total_shipping_cost`

### Examples

**Example 1**

Input:
```
3
small_parcel,1
1,*,500
medium_box,1
1,*,1200
large_crate,1
1,*,3500
2
SAVE20,PERCENT,small_parcel,20
BIGORDER,ORDER_PERCENT,15
3
ORD001,2,SAVE20
small_parcel,10
medium_box,2
ORD002,3,BIGORDER
small_parcel,1
medium_box,1
large_crate,1
ORD003,1
small_parcel,5
```

**ORD001** (promo: SAVE20):
1. small_parcel: 10 x 500 = 5000. Apply SAVE20 (20% off): 5000 - floor(5000 x 20/100) = 5000 - 1000 = **4000**
2. medium_box: 2 x 1200 = **2400** (SAVE20 doesn't apply to medium_box)
3. Subtotal: 4000 + 2400 = 6400
4. Only 2 distinct product types -- no combined shipping discount
5. **Total: 6400**

**ORD002** (promo: BIGORDER):
1. small_parcel: 1 x 500 = 500
2. medium_box: 1 x 1200 = 1200
3. large_crate: 1 x 3500 = 3500
4. Subtotal: 500 + 1200 + 3500 = 5200
5. Apply BIGORDER (15% off order): 5200 - floor(5200 x 15/100) = 5200 - 780 = 4420
6. 3 distinct product types -- apply 10% combined discount: 4420 - floor(4420 x 10/100) = 4420 - 442 = **3978**
7. **Total: 3978**

**ORD003** (no promo):
1. small_parcel: 5 x 500 = 2500
2. Only 1 product type, no combined discount
3. **Total: 2500**

Output:
```
ORD001,6400
ORD002,3978
ORD003,2500
```

**Example 2 (FLAT discount exceeds cost)**

Input:
```
1
envelope,1
1,*,100
1
FREEMAIL,FLAT,envelope,99999
1
ORD050,1,FREEMAIL
envelope,3
```

Step-by-step:
- envelope: 3 x 100 = 300
- Apply FREEMAIL (flat 99999 off): max(0, 300 - 99999) = **0**

Output:
```
ORD050,0
```

**Example 3 (Tiered pricing + promo + combined discount)**

Input:
```
3
bolts,2
1,100,50
101,*,30
nuts,1
1,*,25
washers,1
1,*,10
1
BULK,PERCENT,bolts,25
1
ORD777,3,BULK
bolts,150
nuts,200
washers,500
```

Step-by-step:
- bolts (150 units):
  - Tier 1: 100 x 50 = 5000
  - Tier 2: 50 x 30 = 1500
  - Subtotal: 6500
  - Apply BULK (25% off bolts): 6500 - floor(6500 x 25/100) = 6500 - 1625 = **4875**
- nuts (200 units): 200 x 25 = **5000**
- washers (500 units): 500 x 10 = **5000**
- Subtotal: 4875 + 5000 + 5000 = 14875
- No ORDER_PERCENT promo (BULK is a PERCENT type for bolts only)
- 3 distinct product types -- apply 10% combined: 14875 - floor(14875 x 10/100) = 14875 - 1487 = **13388**

Output:
```
ORD777,13388
```

### Watch Out For
- **FLAT discount larger than product cost** -- result should be zero, not negative
- **ORDER_PERCENT combined with combined shipping discount** -- both apply sequentially (promo first, then combined)
- **Promo references a product type not in the order** -- no discount applied, no error
- **No promo code but 3+ product types** -- combined shipping discount still applies
- **Floor division consistency**: 15% of 5201 = floor(780.15) = 780, not 781
- **Exactly 2 distinct product types** -- combined shipping discount does NOT apply
- **Discount application order matters** -- product-level before order-level before combined

---

## Tips for This Challenge

1. **Design a `calculate_tiered_cost(quantity, tiers)` function early.** You'll reuse it across Parts 2 and 3.
2. **Aggregate same-product quantities before cost calculation** in Parts 2 and 3.
3. **Keep discount application sequential and explicit.** Don't try to combine discounts in one step.
4. **Use integer arithmetic throughout.** Floor division with integers avoids floating-point precision issues.
5. **Parse the input carefully.** The optional promo code in Part 3's order header is easy to miss.
