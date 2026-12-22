package com.boardguild.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtil {
	// SHA-256 단방향 암호화 처리하는 메소드
	public static String hashPassword(String pwd) {
		String hashStr = "";
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			md.update(pwd.getBytes());  // String --> byte[]
			byte[] bytes = md.digest(); // 암호화하고 결과는 바이트 스트림
			StringBuilder sb = new StringBuilder(); 
			for (byte b : bytes) // 1 byte -> 16진수 문자 1개로 변환
				sb.append(String.format("%02x", b)); 
			hashStr = sb.toString();  // 16진수 암호화 문자열 
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		}
		
		return hashStr;
	}
}
