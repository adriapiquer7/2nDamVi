package com.example.agenda;

import java.util.ArrayList;

public class Contact {
    // Lista en memoria (se pierde al cerrar la app)
    public static final ArrayList<Contact> list = new ArrayList<>();

    public String name = "", surname = "", address = "", phone = "", email = "", birth = "";
}
