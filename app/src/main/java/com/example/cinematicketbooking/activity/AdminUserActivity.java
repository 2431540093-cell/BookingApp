package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.UserAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.User;

import java.util.List;

public class AdminUserActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user);

        dbHelper = DatabaseHelper.getInstance(this);
        rvUsers = findViewById(R.id.rvAdminUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        loadUsers();
    }

    private void loadUsers() {
        List<User> list = dbHelper.getAllUsers();
        adapter = new UserAdapter(list, user -> {
            Intent intent = new Intent(this, UserDetailActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
        rvUsers.setAdapter(adapter);
    }
}
