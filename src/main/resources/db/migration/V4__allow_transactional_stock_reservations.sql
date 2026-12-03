CREATE POLICY tyre_products_mechanic_reserve ON tyre_products
    FOR UPDATE
    USING (
        active = true
        AND current_setting('app.user_role', true) = 'MECHANIC'
    )
    WITH CHECK (
        active = true
        AND stock_quantity >= 0
        AND current_setting('app.user_role', true) = 'MECHANIC'
    );

CREATE FUNCTION prevent_mechanic_product_edits() RETURNS trigger
    LANGUAGE plpgsql
AS $$
BEGIN
    IF current_setting('app.user_role', true) = 'MECHANIC'
       AND (
           NEW.sku IS DISTINCT FROM OLD.sku
           OR NEW.model IS DISTINCT FROM OLD.model
           OR NEW.tyre_size IS DISTINCT FROM OLD.tyre_size
           OR NEW.price IS DISTINCT FROM OLD.price
           OR NEW.active IS DISTINCT FROM OLD.active
           OR NEW.stock_quantity > OLD.stock_quantity
       ) THEN
        RAISE EXCEPTION 'Mechanics may only reserve available stock';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER tyre_products_mechanic_update_guard
    BEFORE UPDATE ON tyre_products
    FOR EACH ROW
    EXECUTE FUNCTION prevent_mechanic_product_edits();
