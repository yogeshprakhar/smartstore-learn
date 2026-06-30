package com.smartstore.repository;

import com.smartstore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ============================================================
 *  USER REPOSITORY
 * ============================================================
 *
 *  Demonstrates:
 *  1. JpaRepository<T, ID>         → gives CRUD + Pagination out of the box
 *  2. JpaSpecificationExecutor<T>  → enables dynamic queries via Specification API
 *  3. Derived Query Methods        → Spring generates SQL from method name
 *  4. @Query (JPQL)                → custom JPQL query
 *  5. @Query (nativeQuery = true)  → raw SQL query
 *  6. @Modifying + @Transactional  → for UPDATE/DELETE queries
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    // Derived query — Spring generates: SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);

    // Derived query — exists check (efficient, no full entity load)
    boolean existsByEmail(String email);

    // Custom JPQL query — operates on Java entity names, not table names
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.enabled = true")
    Optional<User> findActiveUserByEmail(@Param("email") String email);

    // Native SQL query — use when JPQL can't express something
    @Query(value = "SELECT COUNT(*) FROM users WHERE DATE(created_at) = CURRENT_DATE", nativeQuery = true)
    long countUsersRegisteredToday();

    // @Modifying marks this as a DML (UPDATE/DELETE) statement
    // Must be inside a @Transactional method
    @Modifying
    @Query("UPDATE User u SET u.enabled = false WHERE u.id = :id")
    void disableUserById(@Param("id") Long id);
}
