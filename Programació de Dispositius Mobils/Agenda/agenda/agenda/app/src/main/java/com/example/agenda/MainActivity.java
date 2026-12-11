package com.example.agenda;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private DBHelper db;
    private ListView listContacts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.title_contacts);

        db = new DBHelper(this);
        listContacts = findViewById(R.id.listContacts);
        listContacts.setEmptyView(findViewById(R.id.tvEmpty));

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent i = new Intent(this, ContactActivity.class);
            i.putExtra(ContactActivity.EXTRA_MODE, ContactActivity.MODE_NEW);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    public void reload() {
        listContacts.setAdapter(new ContactAdapter(this, db.getAll(), db));
    }
}
