package com.ahmedalmaini.leadergym.util;

import java.util.ArrayList;
import java.util.List;


public final class PlanCatalog {

    public static class Plan {
        public final String name;
        public final double price;   // OMR (per month for Monthly, fixed total otherwise)
        public final int months;     // membership length in months

        public Plan(String name, double price, int months) {
            this.name = name;
            this.price = price;
            this.months = months;
        }

        public boolean isMonthly() {
            return months == 1 && name.toLowerCase().contains("monthly");
        }

        @Override
        public String toString() {
            return name + " — OMR " + String.format("%.2f", price)
                    + (isMonthly() ? "/month" : " (" + months + " months)");
        }
    }

    private PlanCatalog() {
    }

    public static List<Plan> getPlans() {
        List<Plan> plans = new ArrayList<>();
        plans.add(new Plan("Monthly", 25.00, 1));
        plans.add(new Plan("Quarterly", 65.00, 3));
        plans.add(new Plan("Half-Yearly", 120.00, 6));
        plans.add(new Plan("Annual", 200.00, 12));
        return plans;
    }

    public static Plan findByName(String name) {
        if (name == null) {
            return getPlans().get(0);
        }
        for (Plan plan : getPlans()) {
            if (plan.name.equalsIgnoreCase(name)) {
                return plan;
            }
        }
        return getPlans().get(0);
    }
}
