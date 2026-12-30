package com.ahmedalmaini.leadergym;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahmedalmaini.leadergym.data.DataStore;
import com.ahmedalmaini.leadergym.model.Member;
import com.ahmedalmaini.leadergym.ui.MemberAdapter;
import com.ahmedalmaini.leadergym.util.Validation;

import java.util.List;
import java.util.Locale;


public class ReportActivity extends AppCompatActivity {

    private DataStore dataStore;
    private MemberAdapter adapter;
    private TextView tvSummary;
    private SearchView svSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        dataStore = new DataStore(this);
        tvSummary = findViewById(R.id.tvReportSummary);
        svSearch = findViewById(R.id.svSearch);
        RecyclerView rvMembers = findViewById(R.id.rvMembers);
        Button btnRefresh = findViewById(R.id.btnRefreshReport);
        Button btnBack = findViewById(R.id.btnBackReport);

        adapter = new MemberAdapter(member -> {
            Intent intent = new Intent(ReportActivity.this, TransactionActivity.class);
            intent.putExtra("member_id", member.getId());
            startActivity(intent);
        });
        rvMembers.setLayoutManager(new LinearLayoutManager(this));
        rvMembers.setAdapter(adapter);

        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });

        btnRefresh.setOnClickListener(v -> loadReport());
        btnBack.setOnClickListener(v -> finish());
        loadReport();
    }

    private void loadReport() {
        tvSummary.setText("Loading records...");
        dataStore.getAllMembers(new DataStore.MembersCallback() {
            @Override
            public void onSuccess(List<Member> members) {
                adapter.setMembers(members);
                double totalFees = 0;
                double outstanding = 0;
                for (Member member : members) {
                    totalFees += member.getTotal();
                    outstanding += member.getRemaining();
                }
                tvSummary.setText(String.format(Locale.US,
                        "%d members  •  Total fees %s  •  Outstanding %s",
                        members.size(),
                        Validation.formatMoney(totalFees),
                        Validation.formatMoney(outstanding)));
                if (members.isEmpty()) {
                    tvSummary.setText("No member records yet. "
                            + "Use Transaction > NEW RECORD to add the first member.");
                }
            }

            @Override
            public void onError(String message) {
                tvSummary.setText("Could not load the report.");
                Toast.makeText(ReportActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            loadReport();
        }
    }
}
