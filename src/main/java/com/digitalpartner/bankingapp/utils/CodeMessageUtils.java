package com.digitalpartner.bankingapp.utils;

import java.time.LocalDate;

public class CodeMessageUtils {
	
	public static final String DATA_EXIST_CODE = "001";
	public static final String DATA_EXIST_MESSAGE = "The dada already registered!";
	public static final String UNSUCCESSFUL_CREATION_CODE = "002";
	public static final String UNSUCCESSFUL_CREATION_MESSAGE = "Unable to perform this opperation!";
	public static final String SUCCESSFUL_CREATION_CODE = "003";
	public static final String SUCCESSFUL_CREATION_MESSAGE = "Created successfully!";
	public static final String SUCCESSFUL_DELETION_CODE = "004";
	public static final String SUCCESSFUL_DELETION_MESSAGE = "Data deleted successfully!";
	public static final String SUCCESSFUL_UPDATE_CODE = "005";
	public static final String SUCCESSFUL_UPDATE_MESSAGE = "Data updated successfully!";
	
	public static final String SUCCESSFUL_FOUND_CODE = "006";
	public static final String SUCCESSFUL_FOUND_MESSAGE = "Object found successfully!";
	
	public static final String BALLANCE_CODE = "007";
	public static final String BALLANCE_CODE_MESSAGE = "Le reste a payer ne peut pas etre inferieur a zero";
	//GENERATION CODE FOR PATIENT
	public static String generatePatientNumber() {
		LocalDate curentDate = LocalDate.now();
		String year = String.valueOf(curentDate);
		StringBuilder patientNumber = new StringBuilder();		
		return patientNumber.append(year)+ "-";
	}
}
