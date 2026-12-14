package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

/** RF-10: consumo mensual de un miembro. */
public record ConsumptionResponse(Long memberId, String mes, BigDecimal includedHours, BigDecimal usedHours,
                                  BigDecimal remainingHours, BigDecimal overageHours) {
}
