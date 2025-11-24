package com.jeje.policycompass.domain.policy.infrastructure;

import com.jeje.policycompass.domain.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {

}

