# Eurogrip Connect: budget and rollout

## Program budget model

The admin Program Economics page uses revenue and actual spending for the same reporting period:

- Program budget = business-unit revenue × budget percentage.
- The default is 1.5%; the permitted planning range is 1.5%–2.0%.
- The planning baseline divides the budget equally among subscription discounts, rewards, app hosting, and field activation. This equal split is illustrative, not an approved Eurogrip allocation.
- Admins enter actual spend by category. The page shows remaining budget (which can be negative), utilization, and a Chart.js comparison of planned allocation and actual spend.

The dashboard does not infer actual financial costs from orders, reward points, or hosting invoices. Actual spend must be entered from finance and operations records.

### Illustrative per-shop cost assumptions

These are early planning ranges for sizing a pilot, not vendor quotes or approved program rates. Validate them with procurement, finance, and field teams before committing funds.

| Cost area | Initial planning assumption | Notes |
| --- | ---: | --- |
| App hosting and support | ₹5–₹20 per active shop per month | Amortized over active shops; excludes major integrations and one-time setup. |
| Field activation | ₹250–₹700 per newly activated shop | One-time onboarding, travel, and printed material; remote locations may cost more. |
| Rewards | ₹150–₹600 per fulfilled reward | Use landed purchase, packing, and delivery cost rather than retail value. |
| Premium discounts | Actual discount granted per eligible order | Depends on order volume, approved discount rate, and margin policy. |

Use the admin tracker to replace estimates with actuals and compare actual spend with the period budget.

## Phased national rollout

### Phase 1 — controlled pilot

Start with a small, mixed urban and rural cohort in a few states—for example Tamil Nadu, Karnataka, Maharashtra, and Uttar Pradesh, subject to Eurogrip approval and distributor readiness. Include independent mechanics and puncture shops, not only high-volume outlets.

**Entry checks:** trained support contact per pilot region, confirmed catalogue and fulfilment process, shop consent, and a baseline sales period.

**KPIs to review weekly:**

- Invited shops activated and 30-day active shops.
- Orders per active shop, repeat-order rate, and median order fulfilment time.
- Tyre units sold and shop profit before vs. after joining, using comparable periods.
- Premium request and activation rates; discount spend per incremental unit sold.
- Reward requests, fulfilment time, and reward cost per active shop.
- Login, sales-entry, and sync success on low-bandwidth connections.

### Phase 2 — regional expansion

Expand to additional districts and adjacent states only after the pilot confirms reliable fulfilment, support capacity, and positive incremental economics. Train distributor and field teams, publish regional-language onboarding material, and review results monthly.

**KPIs:** active-shop retention, repeat orders, sales uplift against the pre-join baseline, regional fulfilment SLA, cost per active shop, and reward fulfilment rate.

### Phase 3 — national rollout

Roll out region by region, with a named operations owner and support path for each area. Recheck budget utilization and unit economics quarterly; pause expansion in regions where stock availability, support, or incremental sales are below agreed thresholds.

**KPIs:** active shops by region, repeat-order rate, incremental sales and gross profit, cost per active shop, Premium discount efficiency, reward cost per retained shop, and service availability.

## Measurement definitions and data readiness

- **Active shop:** a mechanic account with a recorded sale or placed order in the latest 30-day period.
- **Before vs. after joining:** compare tyre units and recorded profit in the 30 calendar days before and after the mechanic account was created. Only accounts with a full 30-day post-join window are included; accounts with no recorded sale contribute zero.
- **Repeat-order shop:** a mechanic account with at least two orders to date.
- **Recommendation count:** count a new mechanic account created through another shop's invitation link. Phone numbers are not verified yet, so check them before paying for recommendations. Opening or sharing a link does not count.
- **Economics:** calculate spend from finance-confirmed amounts. Do not treat allocated budget or points issued as cash spend.

The admin Program Analytics page reports these shop, sales, subscription, repeat-order, referral, and cohort metrics. Before/after comparisons are descriptive, not proof that the app caused a sales change; seasonality, incomplete backfilled sales, and other commercial activity can affect the result.
