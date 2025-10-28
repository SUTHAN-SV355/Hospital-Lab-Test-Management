package set;

import java.time.LocalDate;
import java.util.*;

public class HospitalLabTestManagement {
    private static final Scanner sc = new Scanner(System.in);
    private static final Map<Integer, Patient> patients = new HashMap<>();
    private static final Map<Integer, LabTest> labTests = new HashMap<>();
    private static final Map<Integer, TestOrder> orders = new HashMap<>();
    private static final Map<Integer, Sample> samples = new HashMap<>();
    private static final Map<Integer, TestResult> results = new HashMap<>();
    private static final Map<Integer, Invoice> invoices = new HashMap<>();

    private static int patientSeq = 1;
    private static int labTestSeq = 1;
    private static int orderSeq = 1;
    private static int orderItemSeq = 1;
    private static int sampleSeq = 1;
    private static int resultSeq = 1;
    private static int invoiceSeq = 1;
    private static int paymentSeq = 1;

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("=== Hospital Lab Test Management System ===");

        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addPatient(); break;
                case "2": addLabTest(); break;
                case "3": createTestOrder(); break;
                case "4": collectSample(); break;
                case "5": recordResult(); break;
                case "6": generateInvoice(); break;
                case "7": recordPayment(); break;
                case "8": displayOrders(); break;
                case "9": displayResultsByPatient(); break;
                case "0": running = false; System.out.println("Exiting..."); break;
                default: System.out.println("Invalid choice. Try again."); break;
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("Menu:");
        System.out.println("1. Add Patient");
        System.out.println("2. Add Lab Test");
        System.out.println("3. Create Test Order");
        System.out.println("4. Collect Sample");
        System.out.println("5. Record Result");
        System.out.println("6. Generate Invoice");
        System.out.println("7. Record Payment");
        System.out.println("8. Display Orders");
        System.out.println("9. Display Results by Patient");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    // ------------------ PATIENT ------------------
    private static void addPatient() {
        System.out.print("Patient name: ");
        String name = inputNonEmpty();

        System.out.print("DOB (yyyy-MM-dd) or leave empty: ");
        String dobStr = sc.nextLine().trim();
        LocalDate dob = null;
        if (!dobStr.isEmpty()) {
            try {
                dob = LocalDate.parse(dobStr);
            } catch (Exception e) {
                System.out.println("Invalid date format, ignoring DOB.");
            }
        }

        System.out.print("Contact: ");
        String contact = inputNonEmpty();
        Patient p = new Patient(patientSeq++, name, dob, contact);
        patients.put(p.getId(), p);
        System.out.println("Added Patient: " + p.brief());
    }

    // ------------------ LAB TEST ------------------
    private static void addLabTest() {
        System.out.print("Test name (e.g., CBC): ");
        String name = inputNonEmpty();
        System.out.print("Test code (optional): ");
        String code = sc.nextLine().trim();
        System.out.print("Price (positive number): ");
        double price = inputPositiveDouble();

        LabTest t = new LabTest(labTestSeq++, name, code, price);
        labTests.put(t.getId(), t);
        System.out.println("Added LabTest: " + t.brief());
    }

    // ------------------ TEST ORDER ------------------
    private static void createTestOrder() {
        if (patients.isEmpty()) {
            System.out.println("No patients. Add patient first.");
            return;
        }
        if (labTests.isEmpty()) {
            System.out.println("No lab tests. Add lab tests first.");
            return;
        }

        System.out.println("Patients:");
        patients.values().forEach(p -> System.out.println(p.getId() + ": " + p.getName()));
        System.out.print("Enter patient id: ");
        int pid = inputInt();
        Patient p = patients.get(pid);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        TestOrder order = new TestOrder(orderSeq++, p, LocalDate.now());
        boolean adding = true;

        while (adding) {
            System.out.println("Available Lab Tests:");
            labTests.values().forEach(t -> System.out.println(
                    t.getId() + ": " + t.getName() + " (₹" + t.getPrice() + ")"));
            System.out.print("Enter lab test id to add (or 0 to finish): ");
            int tid = inputInt();

            if (tid == 0) {
                adding = false;
                break;
            }

            LabTest lt = labTests.get(tid);
            if (lt == null) {
                System.out.println("Invalid lab test id.");
                continue;
            }

            TestOrderItem item = new TestOrderItem(orderItemSeq++, lt);
            order.addItem(item);
            System.out.println("Added to order: " + lt.getName());
        }

        if (order.getItems().isEmpty()) {
            System.out.println("Order must contain at least one test. Order discarded.");
            return;
        }

        orders.put(order.getId(), order);
        p.addOrder(order);
        System.out.println("Created Test Order: " + order.summary());
    }

    // ------------------ SAMPLE COLLECTION ------------------
    private static void collectSample() {
        if (orders.isEmpty()) {
            System.out.println("No orders exist.");
            return;
        }

        System.out.println("Orders (not fully sampled):");
        orders.values().forEach(o -> {
            if (!o.isAllSamplesCollected())
                System.out.println(o.getId() + ": " + o.brief());
        });

        System.out.print("Enter order id to collect sample for: ");
        int oid = inputInt();
        TestOrder order = orders.get(oid);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println("Order items:");
        order.getItems().forEach(item ->
                System.out.println(item.getId() + ": " + item.getTest().getName()
                        + " | SampleCollected: " + (item.getSample() != null)));

        System.out.print("Enter order item id to collect sample for: ");
        int itemId = inputInt();
        TestOrderItem chosen = order.findItemById(itemId);

        if (chosen == null) {
            System.out.println("Order item not part of this order.");
            return;
        }
        if (chosen.getSample() != null) {
            System.out.println("Sample already collected for this item.");
            return;
        }

        System.out.print("Sample type (e.g., Blood, Urine): ");
        String sampleType = inputNonEmpty();

        Sample s = new Sample(sampleSeq++, chosen, sampleType, LocalDate.now());
        samples.put(s.getId(), s);
        chosen.setSample(s);
        System.out.println("Collected sample: " + s.brief());
    }

    // ------------------ RECORD RESULT ------------------
    private static void recordResult() {
        if (samples.isEmpty()) {
            System.out.println("No samples collected.");
            return;
        }

        System.out.println("Samples collected (without results):");
        samples.values().stream()
                .filter(s -> !s.hasResult())
                .forEach(s -> System.out.println(
                        s.getId() + ": for OrderItem " + s.getOrderItem().getId()
                                + " (" + s.getOrderItem().getTest().getName() + ")"));

        System.out.print("Enter sample id to record result for: ");
        int sid = inputInt();
        Sample s = samples.get(sid);
        if (s == null) {
            System.out.println("Sample not found.");
            return;
        }
        if (s.hasResult()) {
            System.out.println("Result already recorded for this sample.");
            return;
        }

        System.out.print("Enter result text / observation: ");
        String text = inputNonEmpty();
        System.out.print("Is the result NORMAL? (y/n): ");
        boolean normal = sc.nextLine().trim().equalsIgnoreCase("y");

        TestResult tr = new TestResult(resultSeq++, s, s.getOrderItem(), text, normal, LocalDate.now());
        results.put(tr.getId(), tr);
        s.setResult(tr);
        s.getOrderItem().setResult(tr);
        System.out.println("Recorded Result: " + tr.brief());
    }

    // ------------------ INVOICE ------------------
    private static void generateInvoice() {
        if (orders.isEmpty()) {
            System.out.println("No orders.");
            return;
        }

        System.out.println("Orders (without invoices):");
        orders.values().forEach(o -> {
            if (o.getInvoice() == null)
                System.out.println(o.getId() + ": " + o.brief());
        });

        System.out.print("Enter order id to generate invoice for: ");
        int oid = inputInt();
        TestOrder order = orders.get(oid);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        if (order.getInvoice() != null) {
            System.out.println("Invoice already exists for this order.");
            return;
        }

        double subtotal = order.totalTestCharges();
        double taxPercent = 18.0;
        Invoice inv = new Invoice(invoiceSeq++, order, subtotal, taxPercent);
        invoices.put(inv.getId(), inv);
        order.setInvoice(inv);
        System.out.println("Generated Invoice:\n" + inv);
    }

    // ------------------ PAYMENT ------------------
    private static void recordPayment() {
        if (invoices.isEmpty()) {
            System.out.println("No invoices.");
            return;
        }

        System.out.println("Unpaid invoices:");
        invoices.values().stream()
                .filter(i -> !i.isPaid())
                .forEach(i -> System.out.println(
                        i.getId() + ": Order " + i.getOrder().getId()
                                + " | Total ₹" + i.getTotal()));

        System.out.print("Enter invoice id to pay: ");
        int iid = inputInt();
        Invoice inv = invoices.get(iid);
        if (inv == null) {
            System.out.println("Invoice not found.");
            return;
        }
        if (inv.isPaid()) {
            System.out.println("Invoice already paid.");
            return;
        }

        System.out.print("Payment method (1=Cash, 2=Card): ");
        int m = inputOption(1, 2);
        Payment p;
        System.out.print("Enter amount to pay (full payment required): ");
        double amount = inputPositiveDouble();

        if (Math.abs(amount - inv.getTotal()) > 0.01) {
            System.out.println("Please pay the full invoice total. Payment aborted.");
            return;
        }

        if (m == 1) {
            p = new CashPayment(paymentSeq++, amount, LocalDate.now());
        } else {
            System.out.print("Card last 4 digits: ");
            String last4 = sc.nextLine().trim();
            while (!last4.matches("\\d{4}")) {
                System.out.print("Enter exactly 4 digits: ");
                last4 = sc.nextLine().trim();
            }
            p = new CardPayment(paymentSeq++, amount, LocalDate.now(), last4);
        }

        inv.recordPayment(p);
        System.out.println("Payment recorded:\n" + p);
    }

    // ------------------ DISPLAY ------------------
    private static void displayOrders() {
        if (orders.isEmpty()) {
            System.out.println("No orders.");
            return;
        }
        System.out.println("Orders:");
        orders.values().forEach(o -> System.out.println(o.summary()));
    }

    private static void displayResultsByPatient() {
        if (patients.isEmpty()) {
            System.out.println("No patients.");
            return;
        }

        System.out.println("Patients:");
        patients.values().forEach(p -> System.out.println(p.getId() + ": " + p.getName()));
        System.out.print("Enter patient id: ");
        int pid = inputInt();
        Patient p = patients.get(pid);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println("Results for patient: " + p.getName());
        p.getOrders().forEach(o -> {
            System.out.println("Order " + o.getId() + " (" + o.getOrderDate() + "):");
            o.getItems().forEach(item -> {
                System.out.print(" - " + item.getTest().getName());
                if (item.getResult() != null)
                    System.out.println(" => " + item.getResult().getShortSummary());
                else if (item.getSample() != null)
                    System.out.println(" => Sample collected, result pending");
                else
                    System.out.println(" => Sample not collected");
            });
        });
    }

    // ------------------ INPUT HELPERS ------------------
    private static String inputNonEmpty() {
        while (true) {
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.print("Input cannot be empty. Try again: ");
        }
    }

    private static int inputInt() {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (Exception e) {
                System.out.print("Invalid integer. Try again: ");
            }
        }
    }

    private static int inputOption(int min, int max) {
        while (true) {
            int v = inputInt();
            if (v >= min && v <= max) return v;
            System.out.print("Option out of range. Try again: ");
        }
    }

    private static double inputPositiveDouble() {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                double d = Double.parseDouble(s);
                if (d > 0) return d;
                System.out.print("Value must be > 0. Try again: ");
            } catch (Exception e) {
                System.out.print("Invalid number. Try again: ");
            }
        }
    }

    // ------------------ DATA CLASSES ------------------
    static class Patient {
        private final int id;
        private final String name;
        private final LocalDate dob;
        private final String contact;
        private final List<TestOrder> orders = new ArrayList<>();

        public Patient(int id, String name, LocalDate dob, String contact) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.contact = contact;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public void addOrder(TestOrder o) { orders.add(o); }
        public List<TestOrder> getOrders() { return Collections.unmodifiableList(orders); }

        public String brief() {
            return id + " - " + name + " | Contact: " + contact;
        }
    }

    static class LabTest {
        private final int id;
        private final String name;
        private final String code;
        private final double price;

        public LabTest(int id, String name, String code, double price) {
            this.id = id;
            this.name = name;
            this.code = code;
            this.price = price;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }

        public String brief() {
            return id + " - " + name + (code.isEmpty() ? "" : " [" + code + "]") + " - ₹" + price;
        }
    }

    static class TestOrder {
        private final int id;
        private final Patient patient;
        private final LocalDate orderDate;
        private final List<TestOrderItem> items = new ArrayList<>();
        private Invoice invoice;

        public TestOrder(int id, Patient patient, LocalDate date) {
            this.id = id;
            this.patient = patient;
            this.orderDate = date;
        }

        public int getId() { return id; }
        public Patient getPatient() { return patient; }
        public LocalDate getOrderDate() { return orderDate; }
        public List<TestOrderItem> getItems() { return Collections.unmodifiableList(items); }

        public void addItem(TestOrderItem item) { items.add(item); }
        public TestOrderItem findItemById(int itemId) {
            return items.stream().filter(i -> i.getId() == itemId).findFirst().orElse(null);
        }

        public double totalTestCharges() {
            return items.stream().mapToDouble(i -> i.getTest().getPrice()).sum();
        }

        public String brief() {
            return id + " - Patient: " + patient.getName() +
                    " | Items: " + items.size() +
                    " | Date: " + orderDate;
        }

        public String summary() {
            StringBuilder sb = new StringBuilder();
            sb.append("Order ").append(id)
                    .append(" | Patient: ").append(patient.getName())
                    .append(" | Date: ").append(orderDate).append("\n");
            for (TestOrderItem it : items) {
                sb.append(" - Item ").append(it.getId())
                        .append(": ").append(it.getTest().getName())
                        .append(" | SampleCollected: ").append(it.getSample() != null)
                        .append(" | ResultRecorded: ").append(it.getResult() != null)
                        .append("\n");
            }
            if (invoice != null)
                sb.append("Invoice: ").append(invoice.getId())
                        .append(" | Paid: ").append(invoice.isPaid()).append("\n");
            return sb.toString();
        }

        public boolean isAllSamplesCollected() {
            return items.stream().allMatch(i -> i.getSample() != null);
        }

        public void setInvoice(Invoice inv) { this.invoice = inv; }
        public Invoice getInvoice() { return invoice; }
    }

    static class TestOrderItem {
        private final int id;
        private final LabTest test;
        private Sample sample;
        private TestResult result;

        public TestOrderItem(int id, LabTest t) {
            this.id = id;
            this.test = t;
        }

        public int getId() { return id; }
        public LabTest getTest() { return test; }
        public Sample getSample() { return sample; }
        public void setSample(Sample s) { this.sample = s; }
        public TestResult getResult() { return result; }
        public void setResult(TestResult r) { this.result = r; }
    }

    static class Sample {
        private final int id;
        private final TestOrderItem orderItem;
        private final String type;
        private final LocalDate collectedOn;
        private TestResult result;

        public Sample(int id, TestOrderItem orderItem, String type, LocalDate collectedOn) {
            this.id = id;
            this.orderItem = orderItem;
            this.type = type;
            this.collectedOn = collectedOn;
        }

        public int getId() { return id; }
        public TestOrderItem getOrderItem() { return orderItem; }
        public boolean hasResult() { return result != null; }
        public void setResult(TestResult r) { this.result = r; }

        public String brief() {
            return "Sample " + id + " | Test: " + orderItem.getTest().getName() +
                    " | Type: " + type + " | Collected: " + collectedOn;
        }
    }

    static class TestResult {
        private final int id;
        private final Sample sample;
        private final TestOrderItem orderItem;
        private final String observation;
        private final boolean normal;
        private final LocalDate recordedOn;

        public TestResult(int id, Sample sample, TestOrderItem orderItem, String observation, boolean normal, LocalDate recordedOn) {
            this.id = id;
            this.sample = sample;
            this.orderItem = orderItem;
            this.observation = observation;
            this.normal = normal;
            this.recordedOn = recordedOn;
        }

        public int getId() { return id; }

        public String brief() {
            return "Result " + id + " | " + orderItem.getTest().getName() + " | " + (normal ? "NORMAL" : "ABNORMAL");
        }

        public String getShortSummary() {
            return (normal ? "NORMAL" : "ABNORMAL") + " (" + observation + ")";
        }
    }

    static class Invoice {
        private final int id;
        private final TestOrder order;
        private final double subtotal;
        private final double taxPercent;
        private final double taxAmount;
        private final double total;
        private boolean paid = false;
        private Payment payment;

        public Invoice(int id, TestOrder order, double subtotal, double taxPercent) {
            this.id = id;
            this.order = order;
            this.subtotal = subtotal;
            this.taxPercent = taxPercent;
            this.taxAmount = Math.round((taxPercent / 100.0) * subtotal * 100.0) / 100.0;
            this.total = Math.round((subtotal + taxAmount) * 100.0) / 100.0;
        }

        public int getId() { return id; }
        public TestOrder getOrder() { return order; }
        public double getTotal() { return total; }
        public boolean isPaid() { return paid; }

        public void recordPayment(Payment p) { this.payment = p; this.paid = true; }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Invoice ").append(id).append(" | Order ").append(order.getId()).append("\n");
            sb.append("Subtotal: ₹").append(subtotal).append("\n");
            sb.append("Tax (").append(taxPercent).append("%): ₹").append(taxAmount).append("\n");
            sb.append("Total: ₹").append(total).append("\n");
            sb.append("Status: ").append(paid ? "PAID" : "UNPAID").append("\n");
            if (paid) sb.append("Payment: ").append(payment).append("\n");
            return sb.toString();
        }
    }

    static abstract class Payment {
        protected final int id;
        protected final double amount;
        protected final LocalDate paidOn;

        public Payment(int id, double amount, LocalDate paidOn) {
            this.id = id;
            this.amount = amount;
            this.paidOn = paidOn;
        }

        @Override
        public abstract String toString();
    }

    static class CashPayment extends Payment {
        public CashPayment(int id, double amount, LocalDate paidOn) {
            super(id, amount, paidOn);
        }

        @Override
        public String toString() {
            return "CashPayment[id=" + id + ", amount=₹" + amount + ", date=" + paidOn + "]";
        }
    }

    static class CardPayment extends Payment {
        private final String cardLast4;

        public CardPayment(int id, double amount, LocalDate paidOn, String cardLast4) {
            super(id, amount, paidOn);
            this.cardLast4 = cardLast4;
        }

        @Override
        public String toString() {
            return "CardPayment[id=" + id + ", amount=₹" + amount + ", date=" + paidOn + ", card=" + cardLast4 + "]";
        }
    }
}
