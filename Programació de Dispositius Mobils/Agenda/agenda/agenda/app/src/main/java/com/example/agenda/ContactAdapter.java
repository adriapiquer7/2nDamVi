package com.example.agenda;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.util.List;

public class ContactAdapter extends ArrayAdapter<Contact> {

    private final MainActivity activity;
    private final DBHelper db;

    public ContactAdapter(MainActivity activity, List<Contact> list, DBHelper db) {
        super(activity, 0, list);
        this.activity = activity;
        this.db = db;
    }

    @Override
    public View getView(int position, View v, ViewGroup parent) {
        if (v == null) {
            v = LayoutInflater.from(getContext()).inflate(R.layout.item_contact, parent, false);
        }
        final Contact c = getItem(position);

        ((TextView) v.findViewById(R.id.tvName)).setText(c.getFullName());
        ((TextView) v.findViewById(R.id.tvPhone)).setText(c.phone);
        ((TextView) v.findViewById(R.id.tvEmail)).setText(c.email);

        // Llamar / enviar mail (solo visibles si hay dato)
        ImageButton btnCall = v.findViewById(R.id.btnCall);
        ImageButton btnMail = v.findViewById(R.id.btnMail);
        boolean hasPhone = c.phone != null && !c.phone.trim().isEmpty();
        boolean hasMail = c.email != null && !c.email.trim().isEmpty();
        btnCall.setVisibility(hasPhone ? View.VISIBLE : View.INVISIBLE);
        btnMail.setVisibility(hasMail ? View.VISIBLE : View.INVISIBLE);
        btnCall.setOnClickListener(x -> Utils.call(activity, c.phone));
        btnMail.setOnClickListener(x -> Utils.mail(activity, c.email));

        // Ver / Modificar / Borrar
        v.setOnClickListener(x -> open(c, ContactActivity.MODE_VIEW));
        v.findViewById(R.id.btnView).setOnClickListener(x -> open(c, ContactActivity.MODE_VIEW));
        v.findViewById(R.id.btnEdit).setOnClickListener(x -> open(c, ContactActivity.MODE_EDIT));
        v.findViewById(R.id.btnDelete).setOnClickListener(x ->
                new AlertDialog.Builder(activity)
                        .setTitle(R.string.delete)
                        .setMessage(activity.getString(R.string.confirm_delete_msg, c.getFullName()))
                        .setPositiveButton(R.string.yes, (d, w) -> {
                            db.delete(c.id);
                            activity.reload();
                        })
                        .setNegativeButton(R.string.no, null)
                        .show());
        return v;
    }

    private void open(Contact c, int mode) {
        Intent i = new Intent(activity, ContactActivity.class);
        i.putExtra(ContactActivity.EXTRA_ID, c.id);
        i.putExtra(ContactActivity.EXTRA_MODE, mode);
        activity.startActivity(i);
    }
}
