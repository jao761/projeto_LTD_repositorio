package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.AnomalyAnalysisHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AnomalyAnalysisHistoryRepository extends JpaRepository<AnomalyAnalysisHistory, Long> {

    List<AnomalyAnalysisHistory> findByMetricIdIn(Collection<Long> metricIds);
}
