package com.wildliferescue.model;


public abstract class Person {

    private final String name;
    private final String phone;
    private final String email;   // optional: may be empty


    protected Person(String name, String phone, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        // Remove spaces and dashes, then check: optional + followed by 9-15 digits
        String cleanedPhone = phone.trim().replace(" ", "").replace("-", "");
        if (!cleanedPhone.matches("\\+?\\d{9,15}")) {
            throw new IllegalArgumentException("Invalid phone number: '" + phone.trim()
                    + "'. Use 9 to 15 digits, e.g. 0771234567 or +94771234567.");
        }

        if (email == null || email.isBlank()) {
            this.email = "";
        } else if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Invalid email address: '" + email.trim() + "'.");
        } else {
            this.email = email.trim();
        }

        this.name = name.trim();
        this.phone = cleanedPhone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }


    public abstract String getRole();


    @Override
    public String toString() {
        return getRole() + ": " + name + " (" + phone + ")";
    }
}