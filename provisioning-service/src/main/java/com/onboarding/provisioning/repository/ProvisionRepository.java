package com.onboarding.provisioning.repository;

import com.onboarding.provisioning.model.Provision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProvisionRepository extends JpaRepository<Provision, UUID> {
    List<Provision> findByEmployeeId(String employeeId);
    List<Provision> findByStatus(String status);
    List<Provision> findByEmployeeIdAndStatus(String employeeId, String status);
    List<Provision> findByEmployeeIdAndStatusIn(String employeeId, List<String> statuses);
    Optional<Provision> findByEmployeeIdAndTool(String employeeId, String tool);
}
