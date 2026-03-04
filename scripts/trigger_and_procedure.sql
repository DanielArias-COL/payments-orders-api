-- =====================================================
-- Script SQL para ejecutar manualmente en PostgreSQL
-- Ejecutar después de que JPA cree las tablas
-- =====================================================

-- Hola Mundo: Trigger para auditar cambios de estado en órdenes de pago

-- 1. Función del trigger
CREATE OR REPLACE FUNCTION fn_log_order_status_change()
RETURNS TRIGGER AS $$
DECLARE
    v_user_id BIGINT;
BEGIN
    -- Solo registrar si el estado realmente cambió
    IF NEW.status IS DISTINCT FROM OLD.status THEN
        -- Intentar obtener el user_id de la variable de sesión
        BEGIN
            v_user_id := current_setting('app.current_user_id', true)::BIGINT;
        EXCEPTION WHEN others THEN
            v_user_id := NULL;
        END;

        -- Insertar registro de auditoría
        INSERT INTO order_status_log(order_id, old_status, new_status, changed_at, changed_by_user_id)
        VALUES (NEW.id, OLD.status, NEW.status, NOW(), v_user_id);
    END IF;

    -- Actualizar timestamp de modificación
    NEW.updated_at := NOW();

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 2. Crear trigger
DROP TRIGGER IF EXISTS trg_payment_order_status_log ON payment_order;

CREATE TRIGGER trg_payment_order_status_log
BEFORE UPDATE ON payment_order
FOR EACH ROW
EXECUTE FUNCTION fn_log_order_status_change();

-- =====================================================
-- Hola Mundo: Stored Procedure para archivar órdenes rechazadas
-- =====================================================

CREATE OR REPLACE PROCEDURE sp_archive_rejected_orders(p_cutoff TIMESTAMP)
LANGUAGE plpgsql
AS $$
DECLARE
    v_affected_rows INTEGER;
BEGIN
    -- Actualizar órdenes rechazadas anteriores a la fecha límite
    UPDATE payment_order
    SET archived = TRUE,
        updated_at = NOW()
    WHERE status = 'REJECTED'
      AND created_at < p_cutoff
      AND archived = FALSE;

    -- Obtener número de filas afectadas
    GET DIAGNOSTICS v_affected_rows = ROW_COUNT;

    -- Log informativo
    RAISE NOTICE 'Archived % rejected orders older than %', v_affected_rows, p_cutoff;

EXCEPTION WHEN others THEN
    RAISE EXCEPTION 'Error archiving rejected orders: %', SQLERRM;
END;
$$;

-- =====================================================
-- Ejemplo de uso del stored procedure:
-- CALL sp_archive_rejected_orders('2024-01-01 00:00:00');
-- =====================================================

