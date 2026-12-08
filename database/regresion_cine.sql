-- ============================================================
-- regresion_cine.sql
-- Verifica la integridad de la base de datos Cine Kinal.
--
-- Uso:
--   mysql -h 127.0.0.1 -P 3306 -u IN4AV -p < database/regresion_cine.sql
--
-- Resultado:
--   - Si todas las verificaciones pasan: exit code 0.
--   - Si alguna falla: error SQLSTATE 45000 y exit code distinto de 0.
-- ============================================================

use cine_db_gb2026256_in4av;

drop procedure if exists sp_regresion_assert;

delimiter //

create procedure sp_regresion_assert()
begin
    declare v_fallos int default 0;
    declare v_detalle varchar(1000) default '';
    declare v_mensaje varchar(1000) default '';

    -- 1. Boletos con funcion inexistente (huerfanos)
    set @n = (select count(*) from Boletos b
              left join Funciones f on f.id_funcion = b.id_funcion
              where f.id_funcion is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[boletos->funcion huerfanos=', @n, '] ');
    end if;

    -- 2. Boletos con asiento inexistente
    set @n = (select count(*) from Boletos b
              left join Asientos a on a.id_asiento = b.id_asiento
              where a.id_asiento is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[boletos->asiento huerfanos=', @n, '] ');
    end if;

    -- 3. Boletos con cliente inexistente
    set @n = (select count(*) from Boletos b
              left join Clientes c on c.id_cliente = b.id_cliente
              where c.id_cliente is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[boletos->cliente huerfanos=', @n, '] ');
    end if;

    -- 4. Asiento vendido dos veces para la misma funcion
    set @n = (select count(*) from (
                  select id_funcion, id_asiento
                  from Boletos
                  group by id_funcion, id_asiento
                  having count(*) > 1
              ) duplicados);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[asientos duplicados por funcion=', @n, '] ');
    end if;

    -- 5. Asientos por sala distintos de filas * columnas
    set @n = (select count(*) from (
                  select s.id_sala, s.filas * s.columnas as esperados, count(a.id_asiento) as reales
                  from Salas s
                  left join Asientos a on a.id_sala = s.id_sala
                  group by s.id_sala, s.filas, s.columnas
                  having reales <> esperados
              ) desajustes);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[salas con asientos incompletos=', @n, '] ');
    end if;

    -- 6. Funciones con pelicula o sala inexistente
    set @n = (select count(*) from Funciones f
              left join Peliculas p on p.id_pelicula = f.id_pelicula
              left join Salas s on s.id_sala = f.id_sala
              where p.id_pelicula is null or s.id_sala is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[funciones huerfanas=', @n, '] ');
    end if;

    -- 7. Precios base o finales no positivos
    set @n = (select count(*) from Funciones where precio_base <= 0);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[funciones con precio invalido=', @n, '] ');
    end if;

    set @n = (select count(*) from Boletos where precio_final <= 0);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[boletos con precio invalido=', @n, '] ');
    end if;

    -- 8. Cortes de caja con total general inconsistente
    set @n = (select count(*) from CortesCaja
              where abs(total_general - (total_entradas + total_dulceria)) > 0.009);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[cortes con total inconsistente=', @n, '] ');
    end if;

    -- 9. Detalles de corte con subtotal inconsistente
    set @n = (select count(*) from CorteDetalles
              where abs(subtotal - (cantidad * precio_unitario)) > 0.009);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[detalles con subtotal inconsistente=', @n, '] ');
    end if;

    -- 10. Detalles de corte huerfanos
    set @n = (select count(*) from CorteDetalles d
              left join CortesCaja c on c.id_corte = d.id_corte
              where c.id_corte is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[detalles de corte huerfanos=', @n, '] ');
    end if;

    -- 11. Empleados con puesto inexistente
    set @n = (select count(*) from Empleados e
              left join Puestos p on p.id_puesto = e.id_puesto
              where p.id_puesto is null);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[empleados sin puesto=', @n, '] ');
    end if;

    -- 12. Solicitudes con estado invalido
    set @n = (select count(*) from Solicitudes
              where estado not in ('PENDIENTE', 'APROBADA', 'RECHAZADA'));
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[solicitudes con estado invalido=', @n, '] ');
    end if;

    -- 13. Peliculas activas con duracion no positiva
    set @n = (select count(*) from Peliculas where activa = true and duracion_min <= 0);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[peliculas activas sin duracion valida=', @n, '] ');
    end if;

    -- 14. Puestos con nivel jerarquico fuera de rango
    set @n = (select count(*) from Puestos where nivel_jerarquico < 1 or nivel_jerarquico > 4);
    if @n > 0 then
        set v_fallos = v_fallos + 1;
        set v_detalle = concat(v_detalle, '[puestos con nivel fuera de rango=', @n, '] ');
    end if;

    if v_fallos > 0 then
        set v_mensaje = concat('REGRESION FALLIDA (', v_fallos, ' verificaciones): ', v_detalle);
        signal sqlstate '45000' set message_text = v_mensaje;
    end if;
end//

delimiter ;

call sp_regresion_assert();

select 'REGRESION OK: 14 verificaciones de integridad pasaron' as resultado;

drop procedure sp_regresion_assert;
