package com.ahmedalmaini.leadergym.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class MemberCalculator {

    public static final double VAT_PERCENT = 5.0;

    public static class Result {
        public double basePrice;
        public double discountAmount;
        public double vatAmount;
        public double total;
        public double remaining;
        public int effectiveMonths;
        public String renewalDate;
    }

    private MemberCalculator() {
    }

    public static Result calculate(PlanCatalog.Plan plan, int monthsEntered,
                                   double discountPercent, double paid,
                                   String startDate) {
        if (plan == null) {
            throw new IllegalArgumentException("Please select a membership plan.");
        }
        if (discountPercent < 0 || discountPercent > 50) {
            throw new IllegalArgumentException("Discount must be between 0% and 50%.");
        }
        if (paid < 0) {
            throw new IllegalArgumentException("Amount paid cannot be negative.");
        }

        Result result = new Result();
        if (plan.isMonthly()) {
            if (monthsEntered <= 0) {
                throw new IllegalArgumentException("Months must be at least 1 for the Monthly plan.");
            }
            result.effectiveMonths = monthsEntered;
            result.basePrice = plan.price * monthsEntered;
        } else {
            result.effectiveMonths = plan.months;
            result.basePrice = plan.price;
        }

        result.discountAmount = round2(result.basePrice * discountPercent / 100.0);
        double afterDiscount = result.basePrice - result.discountAmount;
        result.vatAmount = round2(afterDiscount * VAT_PERCENT / 100.0);
        result.total = round2(afterDiscount + result.vatAmount);

        if (paid > result.total) {
            throw new IllegalArgumentException(
                    "Amount paid (OMR " + String.format(Locale.US, "%.2f", paid)
                            + ") is more than the total (OMR "
                            + String.format(Locale.US, "%.2f", result.total) + ").");
        }
        result.remaining = round2(result.total - paid);
        result.renewalDate = addMonths(startDate, result.effectiveMonths);
        return result;
    }


    public static String addMonths(String startDate, int months) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar calendar = Calendar.getInstance();
        Date parsed = null;
        try {
            parsed = format.parse(startDate == null ? "" : startDate);
        } catch (Exception ignored) {
            // Keep today's date as the start.
        }
        if (parsed != null) {
            calendar.setTime(parsed);
        }
        calendar.add(Calendar.MONTH, months);
        return format.format(calendar.getTime());
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
