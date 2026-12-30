package com.ahmedalmaini.leadergym.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ahmedalmaini.leadergym.R;
import com.ahmedalmaini.leadergym.model.Member;
import com.ahmedalmaini.leadergym.util.Validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    public interface OnMemberClickListener {
        void onMemberClick(Member member);
    }

    private final List<Member> allMembers = new ArrayList<>();
    private final List<Member> visibleMembers = new ArrayList<>();
    private final OnMemberClickListener clickListener;

    public MemberAdapter(OnMemberClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setMembers(List<Member> members) {
        allMembers.clear();
        if (members != null) {
            allMembers.addAll(members);
        }
        visibleMembers.clear();
        visibleMembers.addAll(allMembers);
        notifyDataSetChanged();
    }


    public void filter(String query) {
        visibleMembers.clear();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        if (q.isEmpty()) {
            visibleMembers.addAll(allMembers);
        } else {
            for (Member member : allMembers) {
                if (contains(member.getFullName(), q)
                        || contains(member.getPhone(), q)
                        || contains(member.getPlan(), q)) {
                    visibleMembers.add(member);
                }
            }
        }
        notifyDataSetChanged();
    }

    private boolean contains(String value, String queryLower) {
        return value != null && value.toLowerCase(Locale.US).contains(queryLower);
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        final Member member = visibleMembers.get(position);
        holder.tvName.setText(member.getFullName());
        holder.tvDetail.setText(member.getPhone() + "  •  " + member.getPlan()
                + "  •  " + member.getGender());
        holder.tvMeta.setText("Total " + Validation.formatMoney(member.getTotal())
                + "  •  Remaining " + Validation.formatMoney(member.getRemaining())
                + "  •  Renews " + member.getRenewalDate());
        holder.tvStatus.setText(member.isPaidInFull() ? "PAID" : "BALANCE DUE");
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onMemberClick(member);
            }
        });
    }

    @Override
    public int getItemCount() {
        return visibleMembers.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDetail;
        final TextView tvMeta;
        final TextView tvStatus;

        MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDetail = itemView.findViewById(R.id.tvItemDetail);
            tvMeta = itemView.findViewById(R.id.tvItemMeta);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
        }
    }
}
