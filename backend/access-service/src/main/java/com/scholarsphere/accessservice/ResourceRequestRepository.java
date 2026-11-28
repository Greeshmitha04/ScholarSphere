package com.scholarsphere.accessservice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ResourceRequestRepository extends JpaRepository<ResourceRequestEntity,Long> { List<ResourceRequestEntity> findByUserId(String userId); }
