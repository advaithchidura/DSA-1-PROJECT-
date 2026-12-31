
import java.util.*;

class Transaction {
    String transactionId;
    String sender;
    String receiver;
    double amount;
    int time;

    Transaction(String id, String sender, String receiver,
                double amount, int time) {
        this.transactionId = id;
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.time = time;
    }

    public String toString() {
        return "ID: " + transactionId +
               " | Sender: " + sender +
               " | Receiver: " + receiver +
               " | Amount: Rs." + amount +
               " | Time: " + time + " min";
    }
}

public class SafePay {

    static ArrayList<Transaction> transactions = new ArrayList<>();
    static LinkedList<Transaction> flaggedTransactions = new LinkedList<>();
    static Queue<String> alertQueue = new LinkedList<>();
    static Stack<String> actionStack = new Stack<>();
    static HashMap<String, Integer> duplicateMap = new HashMap<>();
    static HashMap<String, Deque<Integer>> timeWindows = new HashMap<>();

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("       SAFEPAY - UPI MONITOR");
            System.out.println("================================");
            System.out.println("1. Add Transaction");
            System.out.println("2. Display Transactions");
            System.out.println("3. Detect Fraud");
            System.out.println("4. Display Flagged Transactions");
            System.out.println("5. Linear Search");
            System.out.println("6. Binary Search");
            System.out.println("7. Sort Transactions");
            System.out.println("8. Display Fraud Alerts");
            System.out.println("9. Calculate Total Amount");
            System.out.println("10. Display Action History");
            System.out.println("11. Find Two Transactions with Target Amount");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    addTransaction();
                    break;
                case 2:
                    displayTransactions();
                    break;
                case 3:
                    detectFraud();
                    break;
                case 4:
                    displayFlagged();
                    break;
                case 5:
                    linearSearch();
                    break;
                case 6:
                    binarySearch();
                    break;
                case 7:
                    sortTransactions();
                    break;
                case 8:
                    displayAlerts();
                    break;
                case 9:
                    calculateTotal();
                    break;
                case 10:
                    displayHistory();
                    break;
                case 11:
                    twoPointerSearch();
                    break;
                case 0:
                    System.out.println("Thank you for using SafePay!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);

        sc.close();
    }

    static void addTransaction() {

        System.out.print("Enter Transaction ID: ");
        String id = sc.next();

        System.out.print("Enter Sender Name: ");
        String sender = sc.next();

        System.out.print("Enter Receiver Name: ");
        String receiver = sc.next();

        System.out.print("Enter Amount: ");
        double amount = sc.nextDouble();

        System.out.print("Enter Time in Minutes: ");
        int time = sc.nextInt();

        if (amount <= 0 || time < 0) {
            System.out.println("Invalid amount or time!");
            return;
        }

        for (Transaction t : transactions) {
            if (t.transactionId.equalsIgnoreCase(id)) {
                System.out.println("Transaction ID already exists!");
                return;
            }
        }

        Transaction t = new Transaction(id, sender, receiver, amount, time);
        transactions.add(t);
        actionStack.push("Added Transaction: " + id);

        System.out.println("Transaction added successfully!");
    }

    static void displayTransactions() {

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    static void detectFraud() {

        flaggedTransactions.clear();
        alertQueue.clear();
        duplicateMap.clear();
        timeWindows.clear();

        int highCount = 0;
        int mediumCount = 0;
        int lowCount = 0;

        if (transactions.isEmpty()) {
            System.out.println("No transactions to analyse.");
            return;
        }

        for (Transaction t : transactions) {

            int risk = 0;
            String reason = "";

            String key = t.sender + "|" + t.receiver + "|" + t.amount;

            if (duplicateMap.containsKey(key)) {

                int previousTime = duplicateMap.get(key);

                if (t.time - previousTime >= 0 &&
                    t.time - previousTime <= 5) {

                    risk = 3;
                    reason += "Duplicate transaction; ";
                }
            }

            duplicateMap.put(key, t.time);

            if (t.amount >= 50000) {
                risk = Math.max(risk, 3);
                reason += "High-value transaction; ";
            } else if (t.amount >= 20000) {
                risk = Math.max(risk, 2);
                reason += "Medium-value transaction; ";
            }

            Deque<Integer> window = timeWindows.get(t.sender);

            if (window == null) {
                window = new ArrayDeque<>();
                timeWindows.put(t.sender, window);
            }

            while (!window.isEmpty() &&
                   t.time - window.peekFirst() > 10) {
                window.removeFirst();
            }

            window.addLast(t.time);

            if (window.size() >= 4) {
                risk = 3;
                reason += "Multiple transactions in short time; ";
            }

            if (risk == 3) {
                highCount++;
                flaggedTransactions.add(t);
                alertQueue.offer("HIGH RISK: " + t.transactionId + " - " + reason);
                System.out.println("HIGH RISK: " + t.transactionId + " - " + reason);

            } else if (risk == 2) {
                mediumCount++;
                flaggedTransactions.add(t);
                alertQueue.offer("MEDIUM RISK: " + t.transactionId + " - " + reason);
                System.out.println("MEDIUM RISK: " + t.transactionId + " - " + reason);

            } else {
                lowCount++;
                System.out.println("LOW RISK: " + t.transactionId);
            }
        }

        System.out.println("\nRISK SUMMARY");
        System.out.println("Low Risk: " + lowCount);
        System.out.println("Medium Risk: " + mediumCount);
        System.out.println("High Risk: " + highCount);

        actionStack.push("Fraud analysis completed");
    }

    static void displayFlagged() {

        if (flaggedTransactions.isEmpty()) {
            System.out.println("No flagged transactions.");
            return;
        }

        for (Transaction t : flaggedTransactions) {
            System.out.println(t);
        }
    }

    static void linearSearch() {

        System.out.print("Enter Transaction ID: ");
        String id = sc.next();

        for (Transaction t : transactions) {
            if (t.transactionId.equalsIgnoreCase(id)) {
                System.out.println("Transaction Found!");
                System.out.println(t);
                return;
            }
        }

        System.out.println("Transaction not found.");
    }

    static void binarySearch() {

        System.out.print("Enter Transaction ID: ");
        String id = sc.next();

        ArrayList<Transaction> list = new ArrayList<>(transactions);

        for (int i = 1; i < list.size(); i++) {

            Transaction current = list.get(i);
            int j = i - 1;

            while (j >= 0 &&
                   list.get(j).transactionId.compareToIgnoreCase(
                           current.transactionId) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }

            list.set(j + 1, current);
        }

        int low = 0;
        int high = list.size() - 1;

        while (low <= high) {

            int mid = low + (high - low) / 2;

            int result = list.get(mid).transactionId.compareToIgnoreCase(id);

            if (result == 0) {
                System.out.println("Transaction Found!");
                System.out.println(list.get(mid));
                return;
            } else if (result < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        System.out.println("Transaction not found.");
    }

    static void sortTransactions() {

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        System.out.println("1. Bubble Sort");
        System.out.println("2. Selection Sort");
        System.out.println("3. Insertion Sort");
        System.out.println("4. Merge Sort");
        System.out.println("5. Quick Sort");

        System.out.print("Choose sorting method: ");
        int choice = sc.nextInt();

        ArrayList<Transaction> list = new ArrayList<>(transactions);

        switch (choice) {
            case 1:
                bubbleSort(list);
                break;
            case 2:
                selectionSort(list);
                break;
            case 3:
                insertionSort(list);
                break;
            case 4:
                mergeSort(list, 0, list.size() - 1);
                break;
            case 5:
                quickSort(list, 0, list.size() - 1);
                break;
            default:
                System.out.println("Invalid sorting choice.");
                return;
        }

        for (Transaction t : list) {
            System.out.println(t);
        }
    }

    static void bubbleSort(ArrayList<Transaction> list) {

        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).amount > list.get(j + 1).amount) {
                    Collections.swap(list, j, j + 1);
                }
            }
        }
    }

    static void selectionSort(ArrayList<Transaction> list) {

        for (int i = 0; i < list.size() - 1; i++) {

            int min = i;

            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).amount < list.get(min).amount) {
                    min = j;
                }
            }

            Collections.swap(list, i, min);
        }
    }

    static void insertionSort(ArrayList<Transaction> list) {

        for (int i = 1; i < list.size(); i++) {

            Transaction current = list.get(i);
            int j = i - 1;

            while (j >= 0 && list.get(j).amount > current.amount) {
                list.set(j + 1, list.get(j));
                j--;
            }

            list.set(j + 1, current);
        }
    }

    static void mergeSort(ArrayList<Transaction> list, int left, int right) {

        if (left < right) {

            int mid = left + (right - left) / 2;

            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);

            merge(list, left, mid, right);
        }
    }

    static void merge(ArrayList<Transaction> list, int left, int mid, int right) {

        ArrayList<Transaction> temp = new ArrayList<>();

        int i = left;
        int j = mid + 1;

        while (i <= mid && j <= right) {

            if (list.get(i).amount <= list.get(j).amount) {
                temp.add(list.get(i++));
            } else {
                temp.add(list.get(j++));
            }
        }

        while (i <= mid) {
            temp.add(list.get(i++));
        }

        while (j <= right) {
            temp.add(list.get(j++));
        }

        for (int k = 0; k < temp.size(); k++) {
            list.set(left + k, temp.get(k));
        }
    }

    static void quickSort(ArrayList<Transaction> list, int low, int high) {

        if (low < high) {

            int pivot = partition(list, low, high);

            quickSort(list, low, pivot - 1);
            quickSort(list, pivot + 1, high);
        }
    }

    static int partition(ArrayList<Transaction> list, int low, int high) {

        double pivot = list.get(high).amount;
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (list.get(j).amount <= pivot) {
                i++;
                Collections.swap(list, i, j);
            }
        }

        Collections.swap(list, i + 1, high);

        return i + 1;
    }

    static void calculateTotal() {

        int n = transactions.size();

        if (n == 0) {
            System.out.println("No transactions available.");
            return;
        }

        double[] prefixSum = new double[n];

        prefixSum[0] = transactions.get(0).amount;

        for (int i = 1; i < n; i++) {
            prefixSum[i] = prefixSum[i - 1] + transactions.get(i).amount;
        }

        System.out.println("Total Transaction Amount: Rs." + prefixSum[n - 1]);
        System.out.println("Number of Transactions: " + n);
    }

    static void displayAlerts() {

        if (alertQueue.isEmpty()) {
            System.out.println("No fraud alerts available.");
            return;
        }

        while (!alertQueue.isEmpty()) {
            System.out.println(alertQueue.poll());
        }
    }

    static void displayHistory() {

        if (actionStack.isEmpty()) {
            System.out.println("No action history.");
            return;
        }

        for (int i = actionStack.size() - 1; i >= 0; i--) {
            System.out.println(actionStack.get(i));
        }
    }

    static void twoPointerSearch() {

        System.out.print("Enter target amount: ");
        double target = sc.nextDouble();

        ArrayList<Transaction> list = new ArrayList<>(transactions);

        list.sort(Comparator.comparingDouble(t -> t.amount));

        int left = 0;
        int right = list.size() - 1;

        while (left < right) {

            double sum = list.get(left).amount + list.get(right).amount;

            if (Math.abs(sum - target) < 0.000001) {
                System.out.println("Matching transactions found:");
                System.out.println(list.get(left));
                System.out.println(list.get(right));
                return;
            } else if (sum < target) {
                left++;
            } else {
                right--;
            }
        }

        System.out.println("No matching pair found.");
    }
}
