package com.canbey.bankatm.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public final class InputUtil {

    private InputUtil() {
    }

    public static String readRequiredLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Input stream closed.");
            }

            String value = scanner.nextLine();

            if (value != null && !value.isBlank()) {
                return value.trim();
            }

            System.out.println("Input cannot be empty.");
        }
    }

    public static int readMenuChoice(Scanner scanner, String prompt, List<Integer> allowedChoices) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Input stream closed.");
            }

            String raw = scanner.nextLine();

            try {
                int choice = Integer.parseInt(raw.trim());
                if (allowedChoices.contains(choice)) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("Invalid choice. Try again.");
        }
    }

    public static BigDecimal readAmount(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Input stream closed.");
            }

            String raw = scanner.nextLine();

            try {
                return MoneyUtil.parse(raw);
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
}