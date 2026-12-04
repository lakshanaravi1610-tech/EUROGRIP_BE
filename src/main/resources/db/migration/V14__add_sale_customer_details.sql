-- Optional details of the rider a shop sold to. The API only returns them to the shop that recorded the sale.
ALTER TABLE tyre_sales
    ADD COLUMN customer_name varchar(80),
    ADD COLUMN customer_phone varchar(20),
    ADD COLUMN vehicle_number varchar(12);
