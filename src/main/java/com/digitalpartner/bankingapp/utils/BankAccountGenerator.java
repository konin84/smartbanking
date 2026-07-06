package com.digitalpartner.bankingapp.utils;

import java.math.BigInteger;

import org.springframework.stereotype.Component;

@Component
public class BankAccountGenerator {

    private static final String BANK_CODE = "CI260";
    private static final String BRANCH_CODE = "01005";
    private static final String COUNTRY_CODE = "CI";

    // Generate Account Number
    public String generateAccountNumber(Long sequence) {
        return String.format("%012d", sequence);
    }

    // Generate RIB
    public BankAccountDetails generateRib(Long sequence) {

        String accountNumber = generateAccountNumber(sequence);

        String ribWithoutKey = BANK_CODE + BRANCH_CODE + accountNumber;

        String ribKey = generateRibKey(ribWithoutKey);

        String iban = generateIBAN(accountNumber, ribKey);

        return new BankAccountDetails(
                BANK_CODE,
                BRANCH_CODE,
                accountNumber,
                ribKey,
                iban
        );
    }

    // Generate RIB Key
    private String generateRibKey(String rib) {

        int sum = 0;

        for (char c : rib.toCharArray()) {
            if (Character.isDigit(c)) {
                sum += Character.getNumericValue(c);
            }
        }

        int key = 97 - (sum % 97);

        return String.format("%02d", key);
    }

    // Generate IBAN
    private String generateIBAN(String accountNumber, String key) {

        String bban = BANK_CODE + BRANCH_CODE + accountNumber + key;

        String ibanWithoutCheck = bban + COUNTRY_CODE + "00";

        String numericIban = convertLettersToNumbers(ibanWithoutCheck);

        int mod = new BigInteger(numericIban).mod(BigInteger.valueOf(97)).intValue();

        int checkDigit = 98 - mod;

        return COUNTRY_CODE + String.format("%02d", checkDigit) + bban;
    }

    // Convert letters to numbers
    private String convertLettersToNumbers(String input) {

        StringBuilder result = new StringBuilder();

        for (char ch : input.toCharArray()) {

            if (Character.isLetter(ch)) {
                result.append((int) ch - 55);
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }
}