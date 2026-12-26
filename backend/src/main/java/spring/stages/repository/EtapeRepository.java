package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findByStageIdOrderById(Long stageId);
}
