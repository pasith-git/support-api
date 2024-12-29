package com.pinpype.batman.models.projectors;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class MyWalletProjector {
    private Long id;
    private String name;
    private BigDecimal amount;
    private Set<MyWalletTransactionProjector> histories = new LinkedHashSet<>();
}
