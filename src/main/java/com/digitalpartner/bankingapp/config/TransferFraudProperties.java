package com.digitalpartner.bankingapp.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
@ConfigurationProperties(prefix = "fraud.transfer")
public class TransferFraudProperties {

    /** Threshold for a single large transfer */
    @SuppressWarnings("unused")
	private BigDecimal largeAmountThreshold;
    /** Maximum number of transfers allowed per day */
    @SuppressWarnings("unused")
	private int maxTransfersPerDay;
}
