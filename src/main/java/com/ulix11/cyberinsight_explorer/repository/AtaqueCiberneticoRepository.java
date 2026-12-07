package com.ulix11.cyberinsight_explorer.repository;

import com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/**
 * Repositório JPA da tabela compartilhada {@code ataque_cibernetico}.
 */
public interface AtaqueCiberneticoRepository
        extends JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {

    @Query("SELECT COUNT(a) FROM AtaqueCibernetico a")
    long countTotalFisico();

    Optional<AtaqueCibernetico> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByHash(String hash);

    boolean existsByHashAndIdNot(String hash, Long id);

    @Query("""
            SELECT new com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto(
                a.attackType,
                COUNT(a),
                COALESCE(AVG(a.anomalyScores), 0.0)
            )
            FROM AtaqueCibernetico a
            WHERE a.deletedAt IS NULL
            GROUP BY a.attackType
            ORDER BY COUNT(a) DESC, a.attackType ASC
            """)
    List<EstatisticaAtaqueDto> buscarEstatisticasPorTipoAtaque();
}
