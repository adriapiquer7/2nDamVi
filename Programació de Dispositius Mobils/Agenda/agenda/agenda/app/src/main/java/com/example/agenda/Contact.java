package com.example.agenda;

import java.io.Serializable;

public class Contact implements Serializable {
    public long id;
    public String name = "";
    public String surname = "";
    public String address = "";
    public String phone = "";
    public String email = "";
    public String birthDate = "";

    public String getFullName() {
        return (name + " " + surname).trim();
    }
}
