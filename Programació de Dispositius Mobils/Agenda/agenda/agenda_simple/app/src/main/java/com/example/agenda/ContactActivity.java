package com.example.agenda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class ContactActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        int index = getIntent().getIntExtra("index", -1);
        boolean edit = getIntent().getBooleanExtra("edit", true);
        Contact c = index >= 0 ? Contact.list.get(index) : new Contact();

        EditText name = findViewById(R.id.etName);
        EditText surname = findViewById(R.id.etSurname);
        EditText address = findViewById(R.id.etAddress);
        EditText phone = findViewById(R.id.etPhone);
        EditText email = findViewById(R.id.etEmail);
        EditText birth = findViewById(R.id.etBirth);
        EditText[] all = {name, surname, address, phone, email, birth};

        name.setText(c.name);
        surname.setText(c.surname);
        address.setText(c.address);
        phone.setText(c.phone);
        email.setText(c.email);
        birth.setText(c.birth);
        for (EditText e : all) e.setEnabled(edit);

        ((android.widget.TextView) findViewById(R.id.tvTitle)).setText(
                index < 0 ? R.string.title_new : edit ? R.string.title_edit : R.string.title_view);

        findViewById(R.id.btnCall).setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.getText()))));
        findViewById(R.id.btnMail).setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email.getText()))));

        View accept = findViewById(R.id.btnAccept);
        View delete = findViewById(R.id.btnDelete);
        if (!edit) accept.setVisibility(View.GONE);
        if (index < 0) delete.setVisibility(View.GONE);

        accept.setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()) {
                name.setError(getString(R.string.error_name_required));
                return;
            }
            c.name = name.getText().toString().trim();
            c.surname = surname.getText().toString().trim();
            c.address = address.getText().toString().trim();
            c.phone = phone.getText().toString().trim();
            c.email = email.getText().toString().trim();
            c.birth = birth.getText().toString().trim();
            if (index < 0) Contact.list.add(c);
            finish();
        });
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        delete.setOnClickListener(v -> {
            Contact.list.remove(index);
            finish();
        });
    }
}
