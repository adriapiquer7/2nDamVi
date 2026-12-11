package com.example.agenda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ArrayAdapter<Contact> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView lv = findViewById(R.id.listContacts);
        lv.setEmptyView(findViewById(R.id.tvEmpty));

        adapter = new ArrayAdapter<Contact>(this, R.layout.item_contact, Contact.list) {
            @Override
            public View getView(int pos, View v, ViewGroup parent) {
                if (v == null) v = LayoutInflater.from(getContext()).inflate(R.layout.item_contact, parent, false);
                Contact c = getItem(pos);
                ((TextView) v.findViewById(R.id.tvName)).setText((c.name + " " + c.surname).trim());
                ((TextView) v.findViewById(R.id.tvPhone)).setText(c.phone);
                ((TextView) v.findViewById(R.id.tvEmail)).setText(c.email);
                v.setOnClickListener(x -> open(pos, false));
                v.findViewById(R.id.btnEdit).setOnClickListener(x -> open(pos, true));
                v.findViewById(R.id.btnDelete).setOnClickListener(x -> {
                    Contact.list.remove(pos);
                    notifyDataSetChanged();
                });
                v.findViewById(R.id.btnCall).setOnClickListener(x ->
                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c.phone))));
                v.findViewById(R.id.btnMail).setOnClickListener(x ->
                        startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + c.email))));
                return v;
            }
        };
        lv.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> open(-1, true));
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
    }

    private void open(int index, boolean edit) {
        Intent i = new Intent(this, ContactActivity.class);
        i.putExtra("index", index);   // -1 = contacto nuevo
        i.putExtra("edit", edit);     // false = solo ver
        startActivity(i);
    }
}
