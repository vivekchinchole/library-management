package com.example.librarymanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LibrarymanagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibrarymanagementApplication.class, args);

		System.out.println("\n===========================================");
		System.out.println("Library Management System Started Successfully!");
		System.out.println("API Base URL: http://localhost:6565/api");
		System.out.println("===========================================\n");
	}
}
