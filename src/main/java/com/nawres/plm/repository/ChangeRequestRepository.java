package com.nawres.plm.repository;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChangeRequestRepository extends JpaRepository<ChangeRequest, Long> {

    List<ChangeRequest> findByState(ChangeState state);

    List<ChangeRequest> findByPriority(Priority priority);

    List<ChangeRequest> findByStateAndPriority(ChangeState state, Priority priority);
}
