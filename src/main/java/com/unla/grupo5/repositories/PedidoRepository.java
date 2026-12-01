package com.unla.grupo5.repositories;

import com.unla.grupo5.entities.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUnidadDeVentaIdOrderByFechaDescIdDesc(Long idUnidadVenta);

    @Query("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.listaItems i LEFT JOIN FETCH i.plato WHERE p.unidadDeVenta.id = :idUnidadVenta ORDER BY p.fecha DESC, p.id DESC")
    List<Pedido> findByUnidadDeVentaIdConItems(@Param("idUnidadVenta") Long idUnidadVenta);

    @Query("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.unidadDeVenta u LEFT JOIN FETCH u.festival LEFT JOIN FETCH p.listaItems i LEFT JOIN FETCH i.plato WHERE p.id = :idPedido")
    Optional<Pedido> buscarDetallePorId(@Param("idPedido") Long idPedido);

    @Query("""
    SELECT DISTINCT p
    FROM Pedido p
    LEFT JOIN FETCH p.listaItems i
    LEFT JOIN FETCH i.plato
    WHERE (:fechaDesde IS NULL OR p.fecha >= :fechaDesde)
    AND (:fechaHasta IS NULL OR p.fecha <= :fechaHasta)
    AND (:idFestival IS NULL OR p.unidadDeVenta.festival.id = :idFestival)
    AND (:idUnidadDeVenta IS NULL OR p.unidadDeVenta.id = :idUnidadDeVenta)
    AND (:importeMinimo IS NULL OR p.total >= :importeMinimo)
    AND (:importeMaximo IS NULL OR p.total <= :importeMaximo)
    ORDER BY
        CASE WHEN :ordenTotal = 'ASC'
            THEN p.total END ASC,
    
        CASE WHEN :ordenTotal = 'DESC'
            THEN p.total END DESC,
    
        CASE WHEN :ordenTotal IS NULL OR :ordenTotal = ''
            THEN p.fecha END DESC,
    
        p.id DESC""")
    List<Pedido> buscarConFiltros(
            @Param("fechaDesde") LocalDate fechaDesde,
            @Param("fechaHasta") LocalDate fechaHasta,
            @Param("idFestival") Long idFestival,
            @Param("idUnidadDeVenta") Long idUnidadDeVenta,
            @Param("importeMinimo") Double importeMinimo,
            @Param("importeMaximo") Double importeMaximo,
            @Param("ordenTotal") String ordenTotal
    );
}