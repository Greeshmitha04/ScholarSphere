package com.scholarsphere.usageservice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface UsageEventRepository extends JpaRepository<UsageEventEntity,Long>{List<UsageEventEntity> findByUserId(String userId);}
