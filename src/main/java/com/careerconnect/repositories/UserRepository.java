package com.careerconnect.repositories;
import com.careerconnect.entities.Role;
import com.careerconnect.entities.User;
import com.careerconnect.enums.RoleType;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByIdAndIsActiveTrue(Long id);

    @Query("select u from User u join u.userRoles r where r.name = :roleName and r.isActive = true")
    List<User> findAllByRoleName(@Param("roleName") RoleType roleName);

    @Query("SELECT u FROM User u JOIN FETCH u.userRoles WHERE u.email = :email")
    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    @Modifying
    @Transactional
    @Query(value = "UPDATE users SET password = :password WHERE email = :email", nativeQuery = true)
    void updatePassword(@Param("email") String email, @Param("password") String password);

    Page<User> findByUserRolesIn(List<Role> roles, Pageable pageable);

        @Transactional
        @Modifying
        @Query(value = "update User set isActive=false where id=:id")
        void deActive(Long id);
}
