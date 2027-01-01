package com.algashop.ordering.infrastructure.persistence.embeddable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingEmbeddable {

    @Embedded
    private RecipientEmbeddable recipient;
    @Embedded
    private AddressEmbeddable address;
    private BigDecimal cost;
    private LocalDate expectedDeliveryDate;
}
