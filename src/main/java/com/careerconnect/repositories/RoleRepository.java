package com.careerconnect.repositories;

import com.careerconnect.entities.Role;
import com.careerconnect.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {


    Optional<Role> findByNameAndIsActiveTrue(RoleType name);


    List<Role> findAllByNameInAndIsActiveTrue(List<String> names);

}
