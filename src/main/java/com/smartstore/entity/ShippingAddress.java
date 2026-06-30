package com.smartstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/**
 * ============================================================
 *  SHIPPING ADDRESS — @Embeddable Value Object
 * ============================================================
 *
 *  @Embeddable = not a separate table; its columns are embedded
 *  directly into the owning entity's table (orders table here).
 *
 *  Value Objects are immutable and have no identity of their own.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingAddress {

    @Column(name = "shipping_street", length = 255)
    private String street;

    @Column(name = "shipping_city", length = 100)
    private String city;

    @Column(name = "shipping_state", length = 100)
    private String state;

    @Column(name = "shipping_zip_code", length = 20)
    private String zipCode;

    @Column(name = "shipping_country", length = 100)
    private String country;
}
