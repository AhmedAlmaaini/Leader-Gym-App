package com.ahmedalmaini.leadergym;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.ahmedalmaini.leadergym.data.DataStore;
import com.ahmedalmaini.leadergym.model.Member;
import com.ahmedalmaini.leadergym.util.ConfirmDialog;
import com.ahmedalmaini.leadergym.util.MemberCalculator;
import com.ahmedalmaini.leadergym.util.PlanCatalog;
import com.ahmedalmaini.leadergym.util.Validation;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TransactionActivity extends AppCompatActivity {

    private enum Mode { NONE, NEW, EDIT }

    private Mode mode = Mode.NONE;
    private boolean formActive = false;
    private Member selectedMember = null;
    private final List<Member> members = new ArrayList<>();
    private final List<PlanCatalog.Plan> plans = PlanCatalog.getPlans();

    private DataStore dataStore;
    private TextView tvModeHint, tvPlanPrice, tvDiscountAmount, tvVatAmount,
            tvTotalAmount, tvRemaining, tvRenewal;
    private TextInputLayout tilName, tilPhone, tilEmail;
    private TextInputEditText etName, etPhone, etEmail, etTrainer,
            etStartDate, etMonths, etDiscount, etPaid;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private Spinner spinnerSelectMember, spinnerPlan;
    private Button btnNew, btnCalculate, btnInsert, btnUpdate, btnDelete;

    private static final String HINT_LOCKED =
            "Fields are locked. Tap NEW RECORD to add a member, or select an existing member below to update / delete.";
    private static final String HINT_NEW =
            "New record mode: fill the fields, tap CALCULATE to price it, then INSERT to save to the database.";
    private static final String HINT_EDIT =
            "Edit mode: the selected member is loaded and unlocked. Change what you need, then tap UPDATE (or DELETE to remove).";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        dataStore = new DataStore(this);
        bindViews();
        setupPlanSpinner();
        setupSelectMemberSpinner();
        setupButtons();
        setupStartDatePicker();

        // Opening the UI: every field stays disabled until New/Select.
        clearForm();
        setFormEnabled(false);
        mode = Mode.NONE;
        loadMembers();


        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmClose();
            }
        });
    }



    private void bindViews() {
        tvModeHint = findViewById(R.id.tvModeHint);
        tvPlanPrice = findViewById(R.id.tvPlanPrice);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);
        tvVatAmount = findViewById(R.id.tvVatAmount);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvRemaining = findViewById(R.id.tvRemaining);
        tvRenewal = findViewById(R.id.tvRenewal);

        tilName = findViewById(R.id.tilName);
        tilPhone = findViewById(R.id.tilPhone);
        tilEmail = findViewById(R.id.tilEmail);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etTrainer = findViewById(R.id.etTrainer);
        etStartDate = findViewById(R.id.etStartDate);
        etMonths = findViewById(R.id.etMonths);
        etDiscount = findViewById(R.id.etDiscount);
        etPaid = findViewById(R.id.etPaid);

        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);

        spinnerSelectMember = findViewById(R.id.spinnerSelectMember);
        spinnerPlan = findViewById(R.id.spinnerPlan);

        btnNew = findViewById(R.id.btnNewRecord);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnInsert = findViewById(R.id.btnInsert);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupPlanSpinner() {
        ArrayAdapter<PlanCatalog.Plan> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, plans);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPlan.setAdapter(adapter);
        spinnerPlan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PlanCatalog.Plan plan = plans.get(position);
                if (!plan.isMonthly()) {

                    etMonths.setText(String.valueOf(plan.months));
                    etMonths.setEnabled(false);
                } else if (formActive) {
                    etMonths.setEnabled(true);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSelectMemberSpinner() {
        spinnerSelectMember.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position <= 0) {
                    if (mode == Mode.EDIT) {
                        clearForm();
                        setFormEnabled(false);
                        mode = Mode.NONE;
                        selectedMember = null;
                        tvModeHint.setText(HINT_LOCKED);
                        updateActionButtons();
                    }
                    return;
                }
                Member member = members.get(position - 1);
                selectedMember = member;
                populateForm(member);
                mode = Mode.EDIT;
                setFormEnabled(true);
                tvModeHint.setText(HINT_EDIT);
                updateActionButtons();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupStartDatePicker() {
        etStartDate.setOnClickListener(v -> {
            if (!formActive) {
                return;
            }
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, dayOfMonth);
                        etStartDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                                .format(picked.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });
    }

    private void setupButtons() {
        btnNew.setOnClickListener(v -> {
            clearForm();
            selectedMember = null;
            mode = Mode.NEW;
            setFormEnabled(true);
            etStartDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .format(Calendar.getInstance().getTime()));
            etDiscount.setText("0");
            etPaid.setText("0");
            etMonths.setText("1");
            spinnerPlan.setSelection(0);
            tvModeHint.setText(HINT_NEW);
            updateActionButtons();
            etName.requestFocus();
        });

        btnCalculate.setOnClickListener(v -> runCalculation());
        btnInsert.setOnClickListener(v -> insertRecord());
        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());

        findViewById(R.id.btnReset).setOnClickListener(v -> resetToLocked());
        findViewById(R.id.btnClose).setOnClickListener(v -> confirmClose());
    }



    private void setFormEnabled(boolean enabled) {
        formActive = enabled;
        etName.setEnabled(enabled);
        etPhone.setEnabled(enabled);
        etEmail.setEnabled(enabled);
        etTrainer.setEnabled(enabled);
        etStartDate.setEnabled(enabled);
        etDiscount.setEnabled(enabled);
        etPaid.setEnabled(enabled);
        rbMale.setEnabled(enabled);
        rbFemale.setEnabled(enabled);
        spinnerPlan.setEnabled(enabled);
        PlanCatalog.Plan plan = plans.get(Math.max(0, spinnerPlan.getSelectedItemPosition()));
        etMonths.setEnabled(enabled && plan.isMonthly());
        updateActionButtons();
    }

    private void updateActionButtons() {
        btnCalculate.setEnabled(formActive);
        btnInsert.setEnabled(formActive && mode == Mode.NEW);
        btnUpdate.setEnabled(formActive && mode == Mode.EDIT);
        btnDelete.setEnabled(mode == Mode.EDIT);
    }

    private void resetToLocked() {
        clearForm();
        setFormEnabled(false);
        mode = Mode.NONE;
        selectedMember = null;
        if (spinnerSelectMember.getSelectedItemPosition() != 0) {
            spinnerSelectMember.setSelection(0);
        }
        tvModeHint.setText(HINT_LOCKED);
        updateActionButtons();
        Toast.makeText(this, "Form reset. All fields are locked.", Toast.LENGTH_SHORT).show();
    }



    private void loadMembers() {
        dataStore.getAllMembers(new DataStore.MembersCallback() {
            @Override
            public void onSuccess(List<Member> loaded) {
                members.clear();
                members.addAll(loaded);

                List<String> labels = new ArrayList<>();
                labels.add("— Select a member to update / delete —");
                for (Member member : members) {
                    labels.add(member.getFullName() + " (" + member.getPhone() + ")");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        TransactionActivity.this,
                        android.R.layout.simple_spinner_item, labels);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerSelectMember.setAdapter(adapter);


                String wantedId = getIntent().getStringExtra("member_id");
                if (wantedId != null) {
                    getIntent().removeExtra("member_id");
                    for (int i = 0; i < members.size(); i++) {
                        if (wantedId.equals(members.get(i).getId())) {
                            spinnerSelectMember.setSelection(i + 1);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(TransactionActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }



    private void clearForm() {
        etName.setText("");
        etPhone.setText("");
        etEmail.setText("");
        etTrainer.setText("");
        etStartDate.setText("");
        etMonths.setText("");
        etDiscount.setText("0");
        etPaid.setText("0");
        rgGender.clearCheck();
        if (spinnerPlan.getAdapter() != null) {
            spinnerPlan.setSelection(0);
        }
        tilName.setError(null);
        tilPhone.setError(null);
        tilEmail.setError(null);
        tvPlanPrice.setText("Plan price: —");
        tvDiscountAmount.setText("Discount: —");
        tvVatAmount.setText("VAT (5%): —");
        tvTotalAmount.setText("Total: —");
        tvRemaining.setText("Remaining: —");
        tvRenewal.setText("Renewal date: —");
    }

    private void populateForm(Member member) {
        etName.setText(member.getFullName());
        etPhone.setText(member.getPhone());
        etEmail.setText(member.getEmail());
        etTrainer.setText(member.getTrainer());
        etStartDate.setText(member.getStartDate());
        etMonths.setText(String.valueOf(member.getMonths()));
        etDiscount.setText(String.valueOf(member.getDiscountPercent()));
        etPaid.setText(String.valueOf(member.getPaid()));

        if ("Female".equalsIgnoreCase(member.getGender())) {
            rbFemale.setChecked(true);
        } else {
            rbMale.setChecked(true);
        }
        for (int i = 0; i < plans.size(); i++) {
            if (plans.get(i).name.equalsIgnoreCase(member.getPlan())) {
                spinnerPlan.setSelection(i);
                break;
            }
        }
        tvPlanPrice.setText("Plan price: " + Validation.formatMoney(member.getPlanPrice()));
        tvDiscountAmount.setText("Discount: "
                + Validation.formatMoney(member.getDiscountAmount()));
        tvVatAmount.setText("VAT (5%): " + Validation.formatMoney(member.getVatAmount()));
        tvTotalAmount.setText("Total: " + Validation.formatMoney(member.getTotal()));
        tvRemaining.setText("Remaining: " + Validation.formatMoney(member.getRemaining()));
        tvRenewal.setText("Renewal date: " + member.getRenewalDate());
    }

    private String textOf(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }



    private void runCalculation() {
        if (!formActive) {
            Toast.makeText(this,
                    "Tap NEW RECORD or select a member first.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            PlanCatalog.Plan plan = plans.get(spinnerPlan.getSelectedItemPosition());
            int months = parseIntOr(etMonths, 1);
            double discount = parseDoubleOr(etDiscount, 0);
            double paid = parseDoubleOr(etPaid, 0);
            String startDate = textOf(etStartDate);
            if (startDate.isEmpty()) {
                startDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .format(Calendar.getInstance().getTime());
            }
            MemberCalculator.Result calc = MemberCalculator.calculate(
                    plan, months, discount, paid, startDate);
            showCalculation(calc);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showCalculation(MemberCalculator.Result calc) {
        tvPlanPrice.setText("Plan price: " + Validation.formatMoney(calc.basePrice));
        tvDiscountAmount.setText("Discount: "
                + Validation.formatMoney(calc.discountAmount));
        tvVatAmount.setText("VAT (5%): " + Validation.formatMoney(calc.vatAmount));
        tvTotalAmount.setText("Total: " + Validation.formatMoney(calc.total));
        tvRemaining.setText("Remaining: " + Validation.formatMoney(calc.remaining));
        tvRenewal.setText("Renewal date: " + calc.renewalDate);
    }




    private Member buildValidatedMember() {
        String name = textOf(etName);
        String phone = textOf(etPhone);
        String email = textOf(etEmail);
        String trainer = textOf(etTrainer);
        String startDate = textOf(etStartDate);

        tilName.setError(null);
        tilPhone.setError(null);
        tilEmail.setError(null);

        boolean valid = true;
        if (Validation.isEmptyField(name)) {
            tilName.setError("Full name is required.");
            valid = false;
        }
        if (!Validation.isValidPhone(phone)) {
            tilPhone.setError("Enter a valid 8-digit phone number.");
            valid = false;
        }
        if (!Validation.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address.");
            valid = false;
        }
        if (Validation.isEmptyField(startDate)) {
            Toast.makeText(this, "Please pick a start date.", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (rgGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select the gender.", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) {
            return null;
        }

        try {
            PlanCatalog.Plan plan = plans.get(spinnerPlan.getSelectedItemPosition());
            int months = parseIntOr(etMonths, 1);
            double discount = parseDoubleOr(etDiscount, 0);
            double paid = parseDoubleOr(etPaid, 0);
            MemberCalculator.Result calc = MemberCalculator.calculate(
                    plan, months, discount, paid, startDate);
            showCalculation(calc);

            Member member = new Member();
            member.setFullName(name);
            member.setPhone(phone);
            member.setEmail(email);
            member.setGender(rbFemale.isChecked() ? "Female" : "Male");
            member.setPlan(plan.name);
            member.setTrainer(trainer);
            member.setStartDate(startDate);
            member.setMonths(calc.effectiveMonths);
            member.setPlanPrice(calc.basePrice);
            member.setDiscountPercent(discount);
            member.setDiscountAmount(calc.discountAmount);
            member.setVatAmount(calc.vatAmount);
            member.setTotal(calc.total);
            member.setPaid(paid);
            member.setRemaining(calc.remaining);
            member.setRenewalDate(calc.renewalDate);
            return member;
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }

    private int parseIntOr(EditText editText, int fallback) {
        try {
            return Integer.parseInt(textOf(editText));
        } catch (Exception e) {
            return fallback;
        }
    }

    private double parseDoubleOr(EditText editText, double fallback) {
        double value = Validation.parseAmount(textOf(editText));
        return value < 0 ? fallback : value;
    }


    private void insertRecord() {
        if (mode != Mode.NEW) {
            Toast.makeText(this,
                    "Tap NEW RECORD first to add a new member.", Toast.LENGTH_SHORT).show();
            return;
        }
        Member member = buildValidatedMember();
        if (member == null) {
            return;
        }

        String digits = member.getPhone().replace(" ", "").replace("-", "");
        for (Member existing : members) {
            String existingDigits = existing.getPhone() == null ? ""
                    : existing.getPhone().replace(" ", "").replace("-", "");
            if (existingDigits.equals(digits)) {
                tilPhone.setError("This phone number already has a membership.");
                Toast.makeText(this,
                        "Duplicate phone: " + member.getPhone()
                                + " is already registered. Select that member to update it.",
                        Toast.LENGTH_LONG).show();
                return;
            }
        }
        dataStore.insertMember(member, new DataStore.SingleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(TransactionActivity.this,
                        "Member inserted successfully.", Toast.LENGTH_SHORT).show();
                resetToLocked();
                loadMembers();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(TransactionActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateRecord() {
        if (mode != Mode.EDIT || selectedMember == null) {
            Toast.makeText(this,
                    "Select a member from the list first, then tap UPDATE.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Member member = buildValidatedMember();
        if (member == null) {
            return;
        }
        member.setId(selectedMember.getId());
        member.setCreatedAt(selectedMember.getCreatedAt());
        dataStore.updateMember(member, new DataStore.SingleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(TransactionActivity.this,
                        "Member updated successfully.", Toast.LENGTH_SHORT).show();
                resetToLocked();
                loadMembers();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(TransactionActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteRecord() {
        if (mode != Mode.EDIT || selectedMember == null) {
            Toast.makeText(this,
                    "Select a member first, then tap DELETE.", Toast.LENGTH_SHORT).show();
            return;
        }
        final Member target = selectedMember;
        ConfirmDialog.show(this, "Delete member",
                "Delete " + target.getFullName() + " (" + target.getPhone()
                        + ")? This removes the record from the database and cannot be undone.",
                "DELETE",
                () -> dataStore.deleteMember(target.getId(), new DataStore.SingleCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(TransactionActivity.this,
                                "Member deleted.", Toast.LENGTH_SHORT).show();
                        resetToLocked();
                        loadMembers();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(TransactionActivity.this,
                                message, Toast.LENGTH_LONG).show();
                    }
                }));
    }

    private void confirmClose() {
        ConfirmDialog.show(this, "Close screen",
                "Close this transaction screen and return?",
                "CLOSE",
                () -> finish());
    }
}
