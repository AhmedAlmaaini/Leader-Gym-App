package com.ahmedalmaini.leadergym;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ahmedalmaini.leadergym.data.DataStore;
import com.ahmedalmaini.leadergym.model.Member;
import com.ahmedalmaini.leadergym.util.ConfirmDialog;
import com.ahmedalmaini.leadergym.util.Validation;

import java.util.List;
import java.util.Locale;


public class AdminActivity extends AppCompatActivity {

    private TextView tvTotalMembers, tvTotalRevenue, tvActiveMembers, tvNote;
    private DataStore dataStore;
    private String userRole = "Member";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dataStore = new DataStore(this);

        String userName = getIntent().getStringExtra("user_name");
        String userEmail = getIntent().getStringExtra("user_email");
        userRole = getIntent().getStringExtra("user_role");
        if (userRole == null) {
            userRole = "Member";
        }

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvUserRole = findViewById(R.id.tvUserRole);
        tvTotalMembers = findViewById(R.id.tvTotalMembers);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvActiveMembers = findViewById(R.id.tvActiveMembers);
        tvNote = findViewById(R.id.tvAdminNote);

        tvWelcome.setText("Welcome, " + (userName == null || userName.isEmpty()
                ? "Member" : userName) + "!");
        tvUserRole.setText("Role: " + userRole
                + (userEmail == null ? "" : "  •  " + userEmail));
        tvNote.setText(dataStore.getModeLabel());

        Button btnGoTransaction = findViewById(R.id.btnGoTransaction);
        Button btnGoReport = findViewById(R.id.btnGoReport);
        Button btnCloseApp = findViewById(R.id.btnCloseApp);

        btnGoTransaction.setOnClickListener(v ->
                startActivity(new Intent(AdminActivity.this, TransactionActivity.class)));
        btnGoReport.setOnClickListener(v ->
                startActivity(new Intent(AdminActivity.this, ReportActivity.class)));
        btnCloseApp.setOnClickListener(v -> ConfirmDialog.show(this,
                "Logout / Close",
                "Are you sure you want to logout and close the application?",
                "LOGOUT",
                () -> {
                    dataStore.logout();
                    Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK
                            | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        dataStore.getAllMembers(new DataStore.MembersCallback() {
            @Override
            public void onSuccess(List<Member> members) {
                double revenue = 0;
                int paidInFull = 0;
                for (Member member : members) {
                    revenue += member.getPaid();
                    if (member.isPaidInFull()) {
                        paidInFull++;
                    }
                }
                tvTotalMembers.setText(String.valueOf(members.size()));
                tvTotalRevenue.setText(String.format(Locale.US, "%.2f", revenue));
                tvActiveMembers.setText(String.valueOf(paidInFull));
            }

            @Override
            public void onError(String message) {
                Toast.makeText(AdminActivity.this, message, Toast.LENGTH_LONG).show();
                tvNote.setText(Validation.formatMoney(0) + " — " + dataStore.getModeLabel());
            }
        });
    }
}
