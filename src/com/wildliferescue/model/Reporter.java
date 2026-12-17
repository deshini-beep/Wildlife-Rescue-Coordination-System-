package com.wildliferescue.model;


public class Reporter extends Person {

    private final boolean staffMember;   // true = organisation staff, false = member of the public


    public Reporter(String name, String phone, String email, boolean staffMember) {
        super(name, phone, email);   // let Person validate and store the shared details
        this.staffMember = staffMember;
    }

    public boolean isStaffMember() {
        return staffMember;
    }


    @Override
    public String getRole() {
        if (staffMember) {
            return "Reporter (Staff)";
        } else {
            return "Reporter (Public)";
        }
    }
}