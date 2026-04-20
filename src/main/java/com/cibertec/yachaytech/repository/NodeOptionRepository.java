package com.cibertec.yachaytech.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.yachaytech.entity.NodeOption;

public interface NodeOptionRepository extends JpaRepository<NodeOption, Long> {

    List<NodeOption> findByNodeIdOrderByDisplayOrderAsc(Long nodeId);

    List<NodeOption> findByNodeIdAndIsActiveTrueOrderByDisplayOrderAsc(Long nodeId);

    Optional<NodeOption> findByNodeIdAndOptionCode(Long nodeId, String optionCode);
}