import java.util.*;

// =====================================================
// CO1: OBJECT-ORIENTED PROGRAMMING
// Topic: Class, Object, Variables, Constructor, Methods
// =====================================================

class Transaction {

    String transactionId;
    String sender;
    String receiver;
    double amount;
    int time;

    // CO1: Constructor
    // Initializes transaction object variables
    Transaction(String id, String sender, String receiver,
                double amount, int time) {

        this.transactionId = id;
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.time = time;
    }

    // CO1: Method Overriding
    // Converts transaction object into a readable string
    public String toString() {
        return "ID: " + transactionId +
               " | Sender: " + sender +
               " | Receiver: " + receiver +
               " | Amount: Rs." + amount +
               " | Time: " + time + " min";
    }
}

public class SafePay {

    // =====================================================
    // CO2: DATA STRUCTURES
    // Topics: ArrayList, LinkedList, Queue, Stack,
    // HashMap and Deque
    // =====================================================

    // Dynamic Array - Stores all transactions
    static ArrayList<Transaction> transactions = new ArrayList<>();

    // LinkedList - Stores flagged transactions
    static LinkedList<Transaction> flaggedTransactions = new LinkedList<>();

    // Queue (FIFO) - Stores fraud alerts
    static Queue<String> alertQueue = new LinkedList<>();

    // Stack (LIFO) - Stores action history
    static Stack<String> actionStack = new Stack<>();

    // HashMap - Stores duplicate transaction information
    static HashMap<String, Integer> duplicateMap = new HashMap<>();

    // HashMap and Deque - Used for sliding window detection
    static HashMap<String, Deque<Integer>> timeWindows = new HashMap<>();

    static Scanner sc = new Scanner(System.in);

    // =====================================================
    // CO1: MAIN METHOD AND CONTROL FLOW
    // Topics: Loops, Switch Case and Conditional Statements
    // =====================================================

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

            // CO1: Switch Case - Menu Selection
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

    // =====================================================
    // CO1: ALGORITHMIC THINKING AND INPUT VALIDATION
    // Topics: Input, Conditions, Loops and Validation
    // =====================================================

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

        // CO1: Conditional Statements
        // Validates amount and transaction time
        if (amount <= 0 || time < 0) {
            System.out.println("Invalid amount or time!");
            return;
        }

        // CO3: Linear Search
        // Checks whether transaction ID already exists
        for (Transaction t : transactions) {

            if (t.transactionId.equalsIgnoreCase(id)) {
                System.out.println("Transaction ID already exists!");
                return;
            }
        }

        // CO1: Object Creation
        Transaction t = new Transaction(id, sender, receiver, amount, time);

        // CO2: ArrayList Insertion
        transactions.add(t);

        // CO2: Stack - Push Operation
        actionStack.push("Added Transaction: " + id);

        System.out.println("Transaction added successfully!");
    }

    // =====================================================
    // CO2: ARRAYLIST TRAVERSAL
    // Topic: Displaying Stored Data
    // =====================================================

    static void displayTransactions() {

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        // Traversing ArrayList using enhanced for loop
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    // =====================================================
    // CO1: ALGORITHMIC THINKING
    // CO2: HASHMAP, DEQUE, LINKEDLIST AND QUEUE
    // Topics: Duplicate Detection and Sliding Window
    // =====================================================

    static void detectFraud() {

        // Clears previous analysis results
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

        // CO1: Iteration and Conditional Logic
        for (Transaction t : transactions) {

            int risk = 0;
            String reason = "";

            String key = t.sender + "|" + t.receiver + "|" + t.amount;

            // CO2: HashMap
            // Detects duplicate transactions
            if (duplicateMap.containsKey(key)) {

                int previousTime = duplicateMap.get(key);

                if (t.time - previousTime >= 0 &&
                    t.time - previousTime <= 5) {

                    risk = 3;
                    reason += "Duplicate transaction; ";
                }
            }

            duplicateMap.put(key, t.time);

            // CO1: Conditional Statements
            // Checks transaction amount and risk level
            if (t.amount >= 50000) {

                risk = Math.max(risk, 3);
                reason += "High-value transaction; ";

            } else if (t.amount >= 20000) {

                risk = Math.max(risk, 2);
                reason += "Medium-value transaction; ";
            }

            // CO2: HashMap and Deque
            // CO5: Sliding Window Technique
            Deque<Integer> window = timeWindows.get(t.sender);

            if (window == null) {
                window = new ArrayDeque<>();
                timeWindows.put(t.sender, window);
            }

            // Removes timestamps outside the 10-minute window
            while (!window.isEmpty() &&
                   t.time - window.peekFirst() > 10) {

                window.removeFirst();
            }

            // Adds current transaction time
            window.addLast(t.time);

            // Detects multiple transactions in a short time
            if (window.size() >= 4) {
                risk = 3;
                reason += "Multiple transactions in short time; ";
            }

            // CO1: Risk Classification
            // CO2: LinkedList and Queue Operations

            if (risk == 3) {

                highCount++;

                // LinkedList - Add flagged transaction
                flaggedTransactions.add(t);

                // Queue - Offer fraud alert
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

        // CO1: Result Analysis and Counting
        System.out.println("\nRISK SUMMARY");
        System.out.println("Low Risk: " + lowCount);
        System.out.println("Medium Risk: " + mediumCount);
        System.out.println("High Risk: " + highCount);

        // CO2: Stack - Push Operation
        actionStack.push("Fraud analysis completed");
    }

    // =====================================================
    // CO2: LINKEDLIST TRAVERSAL
    // Topic: Displaying Flagged Transactions
    // =====================================================

    static void displayFlagged() {

        if (flaggedTransactions.isEmpty()) {
            System.out.println("No flagged transactions.");
            return;
        }

        for (Transaction t : flaggedTransactions) {
            System.out.println(t);
        }
    }

    // =====================================================
    // CO3: LINEAR SEARCH
    // Topic: Sequential Searching
    // Time Complexity: O(n)
    // Space Complexity: O(1)
    // =====================================================

    static void linearSearch() {

        System.out.print("Enter Transaction ID: ");
        String id = sc.next();

        // Checks each transaction one by one
        for (Transaction t : transactions) {

            if (t.transactionId.equalsIgnoreCase(id)) {

                System.out.println("Transaction Found!");
                System.out.println(t);
                return;
            }
        }

        System.out.println("Transaction not found.");
    }

    // =====================================================
    // CO3: BINARY SEARCH
    // Topic: Divide and Conquer Searching
    // Sorting: O(n^2) in this implementation
    // Binary Search: O(log n)
    // =====================================================

    static void binarySearch() {

        System.out.print("Enter Transaction ID: ");
        String id = sc.next();

        // Creates a copy of transaction list
        ArrayList<Transaction> list = new ArrayList<>(transactions);

        // CO4: INSERTION SORT
        // Sorts transaction IDs before binary search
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

        // CO3: Binary Search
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

    // =====================================================
    // CO4: SORTING ALGORITHMS
    // Topics: Bubble, Selection, Insertion, Merge, Quick Sort
    // =====================================================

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

        // Creates a copy of original transaction list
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

    // CO4: BUBBLE SORT
    // Compares adjacent elements and swaps them
    // Time Complexity: O(n^2)

    static void bubbleSort(ArrayList<Transaction> list) {

        for (int i = 0; i < list.size() - 1; i++) {

            for (int j = 0; j < list.size() - i - 1; j++) {

                if (list.get(j).amount > list.get(j + 1).amount) {

                    Collections.swap(list, j, j + 1);
                }
            }
        }
    }

    // CO4: SELECTION SORT
    // Finds minimum element and places it correctly
    // Time Complexity: O(n^2)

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

    // CO4: INSERTION SORT
    // Inserts each element into its correct position
    // Time Complexity: O(n^2)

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

    // CO4: MERGE SORT
    // Divide and Conquer Algorithm
    // Time Complexity: O(n log n)

    static void mergeSort(ArrayList<Transaction> list, int left, int right) {

        if (left < right) {

            int mid = left + (right - left) / 2;

            // Divides array into two halves
            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);

            // Combines sorted halves
            merge(list, left, mid, right);
        }
    }

    // CO4: MERGE OPERATION
    // Combines two sorted subarrays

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

    // CO4: QUICK SORT
    // Uses pivot and partitioning
    // Average Time Complexity: O(n log n)
    // Worst Time Complexity: O(n^2)

    static void quickSort(ArrayList<Transaction> list, int low, int high) {

        if (low < high) {

            int pivot = partition(list, low, high);

            quickSort(list, low, pivot - 1);
            quickSort(list, pivot + 1, high);
        }
    }

    // CO4: PARTITION OPERATION
    // Places pivot in its correct sorted position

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

    // =====================================================
    // CO5: PREFIX SUM TECHNIQUE
    // Topic: Cumulative Sum
    // Time Complexity: O(n)
    // Space Complexity: O(n)
    // =====================================================

    static void calculateTotal() {

        int n = transactions.size();

        if (n == 0) {
            System.out.println("No transactions available.");
            return;
        }

        double[] prefixSum = new double[n];

        // First prefix sum
        prefixSum[0] = transactions.get(0).amount;

        // Calculates cumulative transaction amounts
        for (int i = 1; i < n; i++) {

            prefixSum[i] = prefixSum[i - 1] + transactions.get(i).amount;
        }

        System.out.println("Total Transaction Amount: Rs." + prefixSum[n - 1]);
        System.out.println("Number of Transactions: " + n);
    }

    // =====================================================
    // CO2: QUEUE
    // Topic: FIFO - First In First Out
    // =====================================================

    static void displayAlerts() {

        if (alertQueue.isEmpty()) {
            System.out.println("No fraud alerts available.");
            return;
        }

        // Poll removes and displays the first alert
        while (!alertQueue.isEmpty()) {

            System.out.println(alertQueue.poll());
        }
    }

    // =====================================================
    // CO2: STACK
    // Topic: LIFO - Last In First Out
    // =====================================================

    static void displayHistory() {

        if (actionStack.isEmpty()) {
            System.out.println("No action history.");
            return;
        }

        // Displays history from latest to oldest
        for (int i = actionStack.size() - 1; i >= 0; i--) {

            System.out.println(actionStack.get(i));
        }
    }

    // =====================================================
    // CO5: TWO POINTER TECHNIQUE
    // Topics: Sorting, Two Pointers and Searching
    // Time Complexity: O(n log n), including sorting
    // =====================================================

    static void twoPointerSearch() {

        System.out.print("Enter target amount: ");
        double target = sc.nextDouble();

        ArrayList<Transaction> list = new ArrayList<>(transactions);

        // Sorts amounts in ascending order
        list.sort(Comparator.comparingDouble(t -> t.amount));

        // Initializes left and right pointers
        int left = 0;
        int right = list.size() - 1;

        // Searches for two amounts equal to target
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