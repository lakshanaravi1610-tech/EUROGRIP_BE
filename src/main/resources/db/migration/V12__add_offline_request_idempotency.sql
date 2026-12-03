ALTER TABLE tyre_sales
    ADD COLUMN offline_request_id uuid;

CREATE UNIQUE INDEX tyre_sales_owner_offline_request_key
    ON tyre_sales (owner_user_id, offline_request_id)
    WHERE offline_request_id IS NOT NULL;

ALTER TABLE tyre_orders
    ADD COLUMN offline_request_id uuid;

CREATE UNIQUE INDEX tyre_orders_owner_offline_request_key
    ON tyre_orders (owner_user_id, offline_request_id)
    WHERE offline_request_id IS NOT NULL;
