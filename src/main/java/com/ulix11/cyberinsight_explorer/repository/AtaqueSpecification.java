package com.ulix11.cyberinsight_explorer.repository;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.model.AtaqueCibernetico;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificação JPA dinâmica que combina {@code deletedAt IS NULL} com filtros opcionais.
 */
public final class AtaqueSpecification {

    private AtaqueSpecification() {
    }

    public static Specification<AtaqueCibernetico> comFiltros(AtaqueFiltroDto filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            predicados.add(cb.isNull(root.get("deletedAt")));

            if (filtro == null) {
                return cb.and(predicados.toArray(Predicate[]::new));
            }

            adicionarIgualCaseInsensitive(predicados, cb, root.get("attackType"), filtro.getAttackType());
            adicionarIgualCaseInsensitive(predicados, cb, root.get("severityLevel"), filtro.getSeverityLevel());
            adicionarIgualCaseInsensitive(predicados, cb, root.get("protocol"), filtro.getProtocol());
            adicionarIgualCaseInsensitive(predicados, cb, root.get("actionTaken"), filtro.getActionTaken());

            if (temTexto(filtro.getSourceIp())) {
                predicados.add(cb.equal(root.get("sourceIp"), filtro.getSourceIp().trim()));
            }
            if (temTexto(filtro.getDestinationIp())) {
                predicados.add(cb.equal(root.get("destinationIp"), filtro.getDestinationIp().trim()));
            }
            if (filtro.getDataInicio() != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.get("timestamp"), filtro.getDataInicio()));
            }
            if (filtro.getDataFim() != null) {
                predicados.add(cb.lessThanOrEqualTo(root.get("timestamp"), filtro.getDataFim()));
            }
            if (filtro.getScoreMin() != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.get("anomalyScores"), filtro.getScoreMin()));
            }
            if (filtro.getScoreMax() != null) {
                predicados.add(cb.lessThanOrEqualTo(root.get("anomalyScores"), filtro.getScoreMax()));
            }

            return cb.and(predicados.toArray(Predicate[]::new));
        };
    }

    private static void adicionarIgualCaseInsensitive(
            List<Predicate> predicados,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<String> campo,
            String valor) {
        if (temTexto(valor)) {
            predicados.add(cb.equal(cb.lower(campo), valor.trim().toLowerCase()));
        }
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
