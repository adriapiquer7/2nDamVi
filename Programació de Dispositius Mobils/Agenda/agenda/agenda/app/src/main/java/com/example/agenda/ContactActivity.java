package com.example.agenda;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class ContactActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_MODE = "mode";
    public static final int MODE_NEW = 0;
    public static final int MODE_VIEW = 1;
    public static final int MODE_EDIT = 2;

    private EditText etName, etSurname, etAddress, etPhone, etEmail, etBirth;
    private DBHelper db;
    private Contact contact;
    private int mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        db = new DBHelper(this);
        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etBirth = findViewById(R.id.etBirth);
        Button btnAccept = findViewById(R.id.btnAccept);
        Button btnCancel = findViewById(R.id.btnCancel);
        Button btnDelete = findViewById(R.id.btnDelete);

        mode = getIntent().getIntExtra(EXTRA_MODE, MODE_NEW);
        long id = getIntent().getLongExtra(EXTRA_ID, 0);
        contact = id != 0 ? db.get(id) : null;
        if (contact == null) {
            contact = new Contact();
            mode = MODE_NEW;
        }

        // Rellenar campos
        etName.setText(contact.name);
        etSurname.setText(contact.surname);
        etAddress.setText(contact.address);
        etPhone.setText(contact.phone);
        etEmail.setText(contact.email);
        etBirth.setText(contact.birthDate);

        boolean editable = mode != MODE_VIEW;
        for (EditText e : new EditText[]{etName, etSurname, etAddress, etPhone, etEmail, etBirth}) {
            e.setEnabled(editable);
        }

        switch (mode) {
            case MODE_NEW:  setTitle(R.string.title_new);  break;
            case MODE_EDIT: setTitle(R.string.title_edit); break;
            default:        setTitle(R.string.title_view); break;
        }

        // Fecha de nacimiento con selector
        etBirth.setFocusable(false);
        etBirth.setOnClickListener(v -> showDatePicker());

        // Llamar / mail
        findViewById(R.id.btnCall).setOnClickListener(v ->
                Utils.call(this, etPhone.getText().toString()));
        findViewById(R.id.btnMail).setOnClickListener(v ->
                Utils.mail(this, etEmail.getText().toString()));

        // Botones
        if (editable) {
            btnAccept.setOnClickListener(v -> save());
        } else {
            btnAccept.setVisibility(View.GONE);
            btnCancel.setText(R.string.close);
        }
        btnCancel.setOnClickListener(v -> finish());

        if (mode == MODE_NEW) {
            btnDelete.setVisibility(View.GONE);
        } else {
            btnDelete.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.delete)
                            .setMessage(getString(R.string.confirm_delete_msg, contact.getFullName()))
                            .setPositiveButton(R.string.yes, (d, w) -> {
                                db.delete(contact.id);
                                finish();
                            })
                            .setNegativeButton(R.string.no, null)
                            .show());
        }
    }

    private void showDatePicker() {
        if (mode == MODE_VIEW) return;
        int y = 2000, m = 0, d = 1;
        String[] p = etBirth.getText().toString().split("/");
        if (p.length == 3) {
            try {
                d = Integer.parseInt(p[0]);
                m = Integer.parseInt(p[1]) - 1;
                y = Integer.parseInt(p[2]);
            } catch (NumberFormatException ignored) { }
        } else {
            Calendar c = Calendar.getInstance();
            y = c.get(Calendar.YEAR) - 20;
        }
        new DatePickerDialog(this, (view, yy, mm, dd) ->
                etBirth.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dd, mm + 1, yy)),
                y, m, d).show();
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name_required));
            return;
        }
        contact.name = name;
        contact.surname = etSurname.getText().toString().trim();
        contact.address = etAddress.getText().toString().trim();
        contact.phone = etPhone.getText().toString().trim();
        contact.email = etEmail.getText().toString().trim();
        contact.birthDate = etBirth.getText().toString().trim();
        db.save(contact);
        finish();
    }
}
