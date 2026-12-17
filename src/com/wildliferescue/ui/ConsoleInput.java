package com.wildliferescue.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }


    public String readRequired(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("  This field is required. Please enter a value.");
        }
    }


    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int number = Integer.parseInt(text);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  '" + text + "' is not a number. Please enter a number from "
                        + min + " to " + max + ".");
            }
        }
    }


    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("  Please answer y or n.");
        }
    }


    public <T> T chooseOne(String title, T[] options) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        int choice = readInt("Choose 1-" + options.length + ": ", 1, options.length);
        return options[choice - 1];   // the user counts from 1, the array counts from 0
    }

    public <T> List<T> chooseMany(String title, T[] options, boolean atLeastOne) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        String hint;
        if (atLeastOne) {
            hint = "Enter one or more numbers separated by commas (e.g. 1,3): ";
        } else {
            hint = "Enter numbers separated by commas (e.g. 1,3), or press Enter for none: ";
        }

        while (true) {
            String text = readLine(hint);
            if (text.isEmpty()) {
                if (!atLeastOne) {
                    return new ArrayList<>();
                }
                System.out.println("  Please choose at least one option.");
                continue;
            }

            List<T> chosen = new ArrayList<>();
            boolean allValid = true;
            for (String part : text.split(",")) {
                try {
                    int number = Integer.parseInt(part.trim());
                    if (number < 1 || number > options.length) {
                        allValid = false;
                    } else if (!chosen.contains(options[number - 1])) {
                        chosen.add(options[number - 1]);
                    }
                } catch (NumberFormatException e) {
                    allValid = false;
                }
            }

            if (allValid) {
                return chosen;
            }
            System.out.println("  Please use only numbers from 1 to " + options.length
                    + ", separated by commas.");
        }
    }


    public void pause() {
        readLine("\nPress Enter to continue...");
    }
}