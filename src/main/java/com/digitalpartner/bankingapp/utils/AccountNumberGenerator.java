package com.digitalpartner.bankingapp.utils;

import java.security.SecureRandom;

public class AccountNumberGenerator {
	 private static final SecureRandom random = new SecureRandom();

	    public static String generate16Digits() {
	        StringBuilder sb = new StringBuilder(14);
	        for (int i = 0; i < 14; i++) {
	            sb.append(random.nextInt(10)); // 0–9
	        }
	        //	 CI93 01010 0123456789012345

	        return "CI93" + "01010" + sb.toString();
	    }

	    public static void main(String[] args) {
	        System.out.println(generate16Digits());
	    }
	}

