package com.canbey.bankatm.ui;

import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.service.AuthService;
import com.canbey.bankatm.util.InputUtil;

import java.util.Arrays;
import java.util.Scanner;

public class LoginMenu {

    private final Scanner scanner;
    private final AuthService authService;

    public LoginMenu(Scanner scanner, AuthService authService) {
        this.scanner = scanner;
        this.authService = authService;
    }

    public Customer show() {
        while (true) {
            System.out.println("\n==== BANK ATM V2 ====");
            System.out.println("1. Login");
            System.out.println("0. Exit");

            int choice = InputUtil.readMenuChoice(scanner, "Choose: ", Arrays.asList(0, 1));

            if (choice == 0) {
                return null;
            }

            String customerNumber = InputUtil.readRequiredLine(scanner, "Customer number: ");
            String pin = InputUtil.readRequiredLine(scanner, "PIN (4 digits): ");

            try {
                Customer customer = authService.login(customerNumber, pin);
                System.out.println("Login successful. Welcome, " + customer.getFullName() + ".");
                return customer;
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
}