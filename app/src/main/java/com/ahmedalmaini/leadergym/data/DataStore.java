package com.ahmedalmaini.leadergym.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.ahmedalmaini.leadergym.model.AppUser;
import com.ahmedalmaini.leadergym.model.Member;
import com.ahmedalmaini.leadergym.util.MemberCalculator;
import com.ahmedalmaini.leadergym.util.PlanCatalog;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;


public class DataStore {

    public interface AuthCallback {
        void onSuccess(AppUser user);
        void onError(String message);
    }

    public interface MembersCallback {
        void onSuccess(List<Member> members);
        void onError(String message);
    }

    public interface SingleCallback {
        void onSuccess();
        void onError(String message);
    }

    private final Context context;
    private final LocalDatabase localDb;
    private final boolean useFirebase;

    public DataStore(Context context) {
        this.context = context.getApplicationContext();
        this.localDb = new LocalDatabase(this.context);
        boolean firebaseReady = false;
        try {
            FirebaseApp app = FirebaseApp.initializeApp(this.context);
            firebaseReady = app != null;
        } catch (Throwable t) {
            firebaseReady = false;
        }
        this.useFirebase = firebaseReady;
        if (!useFirebase) {
            seedLocalDemoDataIfNeeded();
        }
    }

    public boolean isFirebaseMode() {
        return useFirebase;
    }

    public String getModeLabel() {
        return useFirebase
                ? "Data mode: Firebase cloud (Authentication + Firestore)"
                : "Data mode: Local demo database (add google-services.json for Firebase)";
    }


    public void register(final String fullName, final String email, final String phone,
                         final String password, final String role,
                         final AuthCallback callback) {
        if (useFirebase) {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful() || task.getResult().getUser() == null) {
                            callback.onError(errorMessage(task.getException(),
                                    "Registration failed. The email may already exist."));
                            return;
                        }
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        final AppUser user = new AppUser(firebaseUser.getUid(),
                                fullName, email, phone, role);
                        FirebaseFirestore.getInstance()
                                .collection("users").document(firebaseUser.getUid())
                                .set(user)
                                .addOnSuccessListener(unused -> callback.onSuccess(user))
                                .addOnFailureListener(e -> callback.onError(
                                        "Account created but profile save failed: " + e.getMessage()));
                    });
        } else {
            AppUser user = new AppUser("local-" + System.currentTimeMillis(),
                    fullName, email, phone, role);
            boolean inserted = localDb.insertUser(user, password);
            if (inserted) {
                callback.onSuccess(user);
            } else {
                callback.onError("This email is already registered. Please login instead.");
            }
        }
    }

    public void login(final String email, final String password,
                      final AuthCallback callback) {
        if (useFirebase) {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful() || task.getResult().getUser() == null) {
                            callback.onError(errorMessage(task.getException(),
                                    "Invalid email or password."));
                            return;
                        }
                        final FirebaseUser firebaseUser = task.getResult().getUser();
                        FirebaseFirestore.getInstance()
                                .collection("users").document(firebaseUser.getUid())
                                .get()
                                .addOnSuccessListener(snapshot -> {
                                    AppUser user = snapshot.toObject(AppUser.class);
                                    if (user == null) {
                                        user = new AppUser(firebaseUser.getUid(), "",
                                                email, "", "Member");
                                    }
                                    if (user.getRole() == null) {
                                        user.setRole("Member");
                                    }
                                    callback.onSuccess(user);
                                })
                                .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    });
        } else {
            AppUser user = localDb.findUserByCredentials(email, password);
            if (user != null) {
                callback.onSuccess(user);
            } else {
                callback.onError("Invalid email or password. "
                        + "If you have not registered yet, create an account first.");
            }
        }
    }

    public void logout() {
        if (useFirebase) {
            try {
                FirebaseAuth.getInstance().signOut();
            } catch (Throwable ignored) {
                // Nothing to sign out of.
            }
        }
    }


    public void getAllMembers(final MembersCallback callback) {
        if (useFirebase) {
            FirebaseFirestore.getInstance().collection("members")
                    .orderBy("createdAt")
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<Member> members = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Member member = doc.toObject(Member.class);
                            if (member != null) {
                                if (member.getId() == null) {
                                    member.setId(doc.getId());
                                }
                                members.add(member);
                            }
                        }
                        callback.onSuccess(members);
                    })
                    .addOnFailureListener(e -> callback.onError(
                            "Could not load members: " + e.getMessage()));
        } else {
            callback.onSuccess(localDb.getAllMembers());
        }
    }

    public void insertMember(final Member member, final SingleCallback callback) {
        if (member.getCreatedAt() == 0) {
            member.setCreatedAt(System.currentTimeMillis());
        }
        if (useFirebase) {
            DocumentReference ref = FirebaseFirestore.getInstance()
                    .collection("members").document();
            member.setId(ref.getId());
            ref.set(member)
                    .addOnSuccessListener(unused -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError(
                            "Insert failed: " + e.getMessage()));
        } else {
            if (member.getId() == null || member.getId().isEmpty()) {
                member.setId("L" + System.currentTimeMillis());
            }
            if (localDb.insertMember(member)) {
                callback.onSuccess();
            } else {
                callback.onError("Insert failed: a record with the same ID already exists.");
            }
        }
    }

    public void updateMember(final Member member, final SingleCallback callback) {
        if (useFirebase) {
            if (member.getId() == null || member.getId().isEmpty()) {
                callback.onError("No member selected to update.");
                return;
            }
            FirebaseFirestore.getInstance().collection("members")
                    .document(member.getId())
                    .set(member)
                    .addOnSuccessListener(unused -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError(
                            "Update failed: " + e.getMessage()));
        } else {
            if (localDb.updateMember(member)) {
                callback.onSuccess();
            } else {
                callback.onError("Update failed: record not found in the local database.");
            }
        }
    }

    public void deleteMember(final String id, final SingleCallback callback) {
        if (useFirebase) {
            if (id == null || id.isEmpty()) {
                callback.onError("No member selected to delete.");
                return;
            }
            FirebaseFirestore.getInstance().collection("members")
                    .document(id)
                    .delete()
                    .addOnSuccessListener(unused -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError(
                            "Delete failed: " + e.getMessage()));
        } else {
            if (localDb.deleteMember(id)) {
                callback.onSuccess();
            } else {
                callback.onError("Delete failed: record not found in the local database.");
            }
        }
    }


    private void seedLocalDemoDataIfNeeded() {
        SharedPreferences prefs = context.getSharedPreferences(
                "leadergym_prefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("seeded_v1", false)) {
            return;
        }
        try {
            insertSeed("Khalid Al Balushi", "92224455", "khalid@mail.com", "Male",
                    "Monthly", 2, 0, 52.50, "2026-11-01", "");
            insertSeed("Sara Al Amri", "96667788", "sara@mail.com", "Female",
                    "Annual", 12, 10, 100.00, "2026-10-15", "Coach Ahmed");
            insertSeed("Mohammed Al Hinai", "91112233", "mohammed@mail.com", "Male",
                    "Quarterly", 3, 0, 40.00, "2026-12-01", "Coach Salim");
            prefs.edit().putBoolean("seeded_v1", true).apply();
        } catch (Exception ignored) {

        }
    }

    private void insertSeed(String name, String phone, String email, String gender,
                            String planName, int months, double discountPercent,
                            double paid, String startDate, String trainer) {
        PlanCatalog.Plan plan = PlanCatalog.findByName(planName);
        MemberCalculator.Result calc = MemberCalculator.calculate(
                plan, months, discountPercent, paid, startDate);
        Member member = new Member();
        member.setId("LSEED-" + phone);
        member.setFullName(name);
        member.setPhone(phone);
        member.setEmail(email);
        member.setGender(gender);
        member.setPlan(planName);
        member.setTrainer(trainer);
        member.setStartDate(startDate);
        member.setMonths(calc.effectiveMonths);
        member.setPlanPrice(calc.basePrice);
        member.setDiscountPercent(discountPercent);
        member.setDiscountAmount(calc.discountAmount);
        member.setVatAmount(calc.vatAmount);
        member.setTotal(calc.total);
        member.setPaid(paid);
        member.setRemaining(calc.remaining);
        member.setRenewalDate(calc.renewalDate);
        member.setCreatedAt(System.currentTimeMillis() + membersSeedOrder++);
        localDb.insertMember(member);
    }

    private int membersSeedOrder = 0;

    private static String errorMessage(Exception exception, String fallback) {
        if (exception != null && exception.getMessage() != null
                && !exception.getMessage().trim().isEmpty()) {
            return exception.getMessage();
        }
        return fallback;
    }
}
