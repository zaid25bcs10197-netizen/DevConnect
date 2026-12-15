package com.devconnect.DevConnectB.repository;

import com.devconnect.DevConnectB.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByPhoneAndIdNot(String phone, Long id);
    @Query("select distinct d from Developer d join d.skills s where lower(s) = lower(:skill)")
    List<Developer> findBySkill(@Param("skill") String skill);
}
