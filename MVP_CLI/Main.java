import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String DATA_DIR = "data";

    public static void main(String[] args) {
        new File(DATA_DIR).mkdirs();

        System.out.println("Welcome to the Monthly Review System CLI!");
        
        while (true) {
            System.out.println("\n=== Menu ===");
            System.out.println("1. Add weight");
            System.out.println("2. Add gym status");
            System.out.println("3. Add DSA count");
            System.out.println("4. Add journal");
            System.out.println("5. Weekly summary");
            System.out.println("6. Monthly summary");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": addEntry("weight.txt", "Weight (kg)"); break;
                case "2": addEntry("gym.txt", "Gym status (Yes/No/Rest)"); break;
                case "3": addEntry("dsa.txt", "DSA problems solved"); break;
                case "4": addEntry("journal.txt", "Journal entry"); break;
                case "5": generateSummary(7, "Weekly Summary"); break;
                case "6": generateSummary(30, "Monthly Summary"); break;
                case "7": 
                    System.out.println("Exiting... Stay hard!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static String getDateInput() {
        System.out.print("Date (YYYY-MM-DD) [Press Enter for today]: ");
        String dateStr = scanner.nextLine().trim();
        if (dateStr.isEmpty()) {
            return LocalDate.now().toString();
        }
        try {
            LocalDate.parse(dateStr);
            return dateStr;
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Using today's date.");
            return LocalDate.now().toString();
        }
    }

    private static void addEntry(String filename, String prompt) {
        String date = getDateInput();
        System.out.print("Enter " + prompt + ": ");
        String value = scanner.nextLine().trim();

        try (FileWriter fw = new FileWriter(new File(DATA_DIR, filename), true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(date + "|" + value);
            System.out.println("Saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void generateSummary(int days, String title) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        System.out.println("\n=== " + title + " ===");
        
        // Weight
        List<String[]> weights = readData("weight.txt", startDate, endDate);
        if (weights.isEmpty()) {
            System.out.println("Weight:\nNo data recorded.");
        } else {
            try {
                double startW = Double.parseDouble(weights.get(0)[1]);
                double endW = Double.parseDouble(weights.get(weights.size() - 1)[1]);
                double change = endW - startW;
                System.out.println("Weight:");
                System.out.printf("Start: %.1f kg\n", startW);
                System.out.printf("End: %.1f kg\n", endW);
                System.out.printf("Change: %+.1f kg\n", change);
                
                if (change > 0.5) {
                    System.out.println("- Note: Weight increasing well (Bulking phase?)");
                } else if (change < -0.5) {
                    System.out.println("- Note: Weight dropping (Cutting phase?)");
                }
            } catch (NumberFormatException e) {
                System.out.println("Weight:\nError parsing weight data.");
            }
        }

        // Gym
        List<String[]> gym = readData("gym.txt", startDate, endDate);
        int gymDays = 0;
        for (String[] entry : gym) {
            if (entry[1].equalsIgnoreCase("Yes")) {
                gymDays++;
            }
        }
        System.out.println("\nGym:");
        System.out.println(gymDays + "/" + days + " days completed");
        if (gymDays >= (days * 0.7)) { // 70% consistency
            System.out.println("- Note: Gym consistency maintained!");
        } else {
            System.out.println("- Note: Time to hit the gym more often.");
        }

        // DSA
        List<String[]> dsa = readData("dsa.txt", startDate, endDate);
        int dsaCount = 0;
        for (String[] entry : dsa) {
            try {
                dsaCount += Integer.parseInt(entry[1]);
            } catch (NumberFormatException e) {
                // Ignore malformed numbers
            }
        }
        System.out.println("\nDSA:");
        System.out.println(dsaCount + " problems solved");
        if (dsaCount >= days) {
            System.out.println("- Note: Great consistency with DSA!");
        }

        // Journal
        List<String[]> journal = readData("journal.txt", startDate, endDate);
        System.out.println("\nJournal:");
        System.out.println(journal.size() + " entries recorded");
        
        if (!journal.isEmpty()) {
            Map<String, Integer> keywords = new LinkedHashMap<>();
            keywords.put("gym", 0);
            keywords.put("dsa", 0);
            keywords.put("exam", 0);
            keywords.put("tired", 0);
            keywords.put("motivated", 0);
            keywords.put("study", 0);
            keywords.put("code", 0);

            for (String[] entry : journal) {
                String text = entry[1].toLowerCase();
                for (String key : keywords.keySet()) {
                    int count = (text.length() - text.replace(key, "").length()) / key.length();
                    keywords.put(key, keywords.get(key) + count);
                }
            }

            String mostDiscussed = "";
            int maxCount = 0;
            for (Map.Entry<String, Integer> entry : keywords.entrySet()) {
                if (entry.getValue() > maxCount) {
                    maxCount = entry.getValue();
                    mostDiscussed = entry.getKey();
                }
            }

            if (maxCount > 0) {
                System.out.println("- Most discussed topic: " + mostDiscussed.toUpperCase() + " (" + maxCount + " mentions)");
            } else {
                System.out.println("- Note: No tracked keywords mentioned in this period.");
            }
        }
        System.out.println("======================");
    }

    private static List<String[]> readData(String filename, LocalDate startDate, LocalDate endDate) {
        List<String[]> result = new ArrayList<>();
        File file = new File(DATA_DIR, filename);
        if (!file.exists()) return result;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    try {
                        LocalDate date = LocalDate.parse(parts[0]);
                        if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                            result.add(parts);
                        }
                    } catch (DateTimeParseException e) {
                        // Ignore malformed dates
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading " + filename);
        }
        // Sort chronologically
        result.sort(Comparator.comparing(a -> a[0]));
        return result;
    }
}
