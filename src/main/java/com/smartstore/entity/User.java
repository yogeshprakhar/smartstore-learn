package com.smartstore.entity;

import com.smartstore.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * ============================================================
 *  USER ENTITY
 * ============================================================
 *
 *  Demonstrates:
 *  1. @Entity / @Table                → JPA entity mapping
 *  2. @Column constraints             → DB-level validation
 *  3. @Enumerated                     → mapping Java enum to DB
 *  4. @OneToMany                      → relationship (User → Orders)
 *  5. Soft Delete via @SQLDelete +    → override DELETE with UPDATE
 *     @Where                          → filter deleted records on SELECT
 *  6. Lombok (@Data, @Builder, etc.)  → boilerplate reduction
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// Soft Delete — instead of deleting, set deleted = true
@SQLDelete(sql = "UPDATE users SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)        // stored as "ROLE_USER" not "0"
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Builder.Default
    private Set<Role> roles = Set.of(Role.ROLE_USER);

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    // Soft delete flag
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;

    // Bidirectional: User has many Orders
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
}
