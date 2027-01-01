package com.copelandos.colognes.repository;

import com.copelandos.colognes.entity.Cologne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface CologneRepository extends JpaRepository<Cologne, UUID>, JpaSpecificationExecutor<Cologne> {
}
