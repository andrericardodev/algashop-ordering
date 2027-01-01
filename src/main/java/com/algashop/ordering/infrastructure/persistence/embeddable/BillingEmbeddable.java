package com.algashop.ordering.infrastructure.persistence.embeddable;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingEmbeddable {

    @Embedded
    private RecipientEmbeddable recipient;
    private String email;
    @Embedded
    private AddressEmbeddable address;
}
