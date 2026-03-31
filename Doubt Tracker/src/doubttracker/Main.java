package doubttracker;

import doubttracker.model.Doubt;
import doubttracker.model.Doubt.Priority;
import doubttracker.service.DoubtService;
import doubttracker.util.DisplayUtil;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final DoubtService service = new DoubtService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printWelcome();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":  addDoubt();       break;
                case "2":  viewDoubts();     break;
                case "3":  resolveDoubt();   break;
                case "4":  searchDoubts();   break;
                case "5":  filterDoubts();   break;
                case "6":  viewDetail();     break;
                case "7":  updatePriority(); break;
                case "8":  deleteDoubt();    break;
                case "9":  summaryReport();  break;
                case "0":
                    System.out.println("\n  Goodbye! Keep learning. :)");
                    running = false;
                    break;
                default:
                    DisplayUtil.printError("Invalid option. Please enter a number 0-9.");
            }
        }
        scanner.close();
    }

    // ── 1. ADD ────────────────────────────────────────────────────────────────
    private static void addDoubt() {
        DisplayUtil.printHeader("Add New Doubt");

        String subject = promptNonEmpty("  Enter Subject (e.g. Mathematics, Physics): ");
        String topic   = promptNonEmpty("  Enter Topic   (e.g. Integration, Optics) : ");
        String question = promptNonEmpty("  Enter Question                            : ");
        Priority priority = promptPriority();

        Doubt d = service.addDoubt(subject, topic, question, priority);
        DisplayUtil.printSuccess("Doubt #" + d.getId() + " added successfully!");
    }

    // ── 2. VIEW ALL ───────────────────────────────────────────────────────────
    private static void viewDoubts() {
        DisplayUtil.printHeader("All Doubts");
        DisplayUtil.printDoubtList(service.getAllDoubts(), "no doubts logged yet");
    }

    // ── 3. RESOLVE ────────────────────────────────────────────────────────────
    private static void resolveDoubt() {
        DisplayUtil.printHeader("Resolve a Doubt");
        DisplayUtil.printDoubtList(service.getPendingDoubts(), "all doubts resolved!");

        if (service.getPendingDoubts().isEmpty()) return;

        int id = promptId("  Enter Doubt ID to resolve: ");
        Optional<Doubt> opt = service.findById(id);

        if (opt.isEmpty()) {
            DisplayUtil.printError("No doubt found with ID " + id);
            return;
        }
        if (opt.get().getStatus() == Doubt.Status.RESOLVED) {
            DisplayUtil.printError("Doubt #" + id + " is already resolved.");
            return;
        }

        System.out.print("  Enter resolution notes (optional, press Enter to skip): ");
        String notes = scanner.nextLine().trim();

        if (service.resolveDoubt(id, notes)) {
            DisplayUtil.printSuccess("Doubt #" + id + " marked as RESOLVED!");
        }
    }

    // ── 4. SEARCH ─────────────────────────────────────────────────────────────
    private static void searchDoubts() {
        DisplayUtil.printHeader("Search Doubts");
        System.out.print("  Enter keyword to search: ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            DisplayUtil.printError("Keyword cannot be empty.");
            return;
        }
        List<Doubt> results = service.searchDoubts(keyword);
        DisplayUtil.printSection("Results for \"" + keyword + "\"");
        DisplayUtil.printDoubtList(results, "no matches found");
    }

    // ── 5. FILTER ─────────────────────────────────────────────────────────────
    private static void filterDoubts() {
        DisplayUtil.printHeader("Filter Doubts");
        System.out.println("  1. By Subject");
        System.out.println("  2. By Priority");
        System.out.println("  3. Pending only");
        System.out.println("  4. Resolved only");
        System.out.print("  Choose filter: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                System.out.print("  Enter subject name: ");
                String subject = scanner.nextLine().trim();
                DisplayUtil.printDoubtList(service.getDoubtsBySubject(subject),
                        "no doubts for subject \"" + subject + "\"");
                break;
            case "2":
                Priority p = promptPriority();
                DisplayUtil.printDoubtList(service.getDoubtsByPriority(p),
                        "no " + p + " priority doubts");
                break;
            case "3":
                DisplayUtil.printSection("Pending Doubts");
                DisplayUtil.printDoubtList(service.getPendingDoubts(), "none pending");
                break;
            case "4":
                DisplayUtil.printSection("Resolved Doubts");
                DisplayUtil.printDoubtList(service.getResolvedDoubts(), "none resolved yet");
                break;
            default:
                DisplayUtil.printError("Invalid filter choice.");
        }
    }

    // ── 6. DETAIL VIEW ────────────────────────────────────────────────────────
    private static void viewDetail() {
        DisplayUtil.printHeader("View Doubt Details");
        int id = promptId("  Enter Doubt ID: ");
        Optional<Doubt> opt = service.findById(id);
        if (opt.isPresent()) {
            DisplayUtil.printDoubtCard(opt.get());
        } else {
            DisplayUtil.printError("No doubt found with ID " + id);
        }
    }

    // ── 7. UPDATE PRIORITY ────────────────────────────────────────────────────
    private static void updatePriority() {
        DisplayUtil.printHeader("Update Priority");
        int id = promptId("  Enter Doubt ID: ");
        if (service.findById(id).isEmpty()) {
            DisplayUtil.printError("No doubt found with ID " + id);
            return;
        }
        Priority p = promptPriority();
        if (service.updatePriority(id, p)) {
            DisplayUtil.printSuccess("Priority updated to " + p + " for Doubt #" + id);
        }
    }

    // ── 8. DELETE ─────────────────────────────────────────────────────────────
    private static void deleteDoubt() {
        DisplayUtil.printHeader("Delete a Doubt");
        int id = promptId("  Enter Doubt ID to delete: ");
        System.out.print("  Are you sure you want to delete Doubt #" + id + "? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes")) {
            if (service.deleteDoubt(id)) {
                DisplayUtil.printSuccess("Doubt #" + id + " deleted.");
            } else {
                DisplayUtil.printError("No doubt found with ID " + id);
            }
        } else {
            DisplayUtil.printInfo("Delete cancelled.");
        }
    }

    // ── 9. SUMMARY ────────────────────────────────────────────────────────────
    private static void summaryReport() {
        DisplayUtil.printSummaryReport(
                service.getTotalCount(),
                service.getPendingCount(),
                service.getResolvedCount(),
                service.getSummaryBySubject()
        );
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private static void printWelcome() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║           STUDENT DOUBT TRACKER              ║");
        System.out.println("  ║    Track, Resolve, and Learn — Every Day     ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │            MAIN MENU            │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. Add New Doubt               │");
        System.out.println("  │  2. View All Doubts             │");
        System.out.println("  │  3. Resolve a Doubt             │");
        System.out.println("  │  4. Search Doubts               │");
        System.out.println("  │  5. Filter Doubts               │");
        System.out.println("  │  6. View Doubt Details          │");
        System.out.println("  │  7. Update Priority             │");
        System.out.println("  │  8. Delete a Doubt              │");
        System.out.println("  │  9. Summary Report              │");
        System.out.println("  │  0. Exit                        │");
        System.out.println("  └─────────────────────────────────┘");
        System.out.print("  Enter choice: ");
    }

    private static String promptNonEmpty(String prompt) {
        String value;
        do {
            System.out.print(prompt);
            value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                DisplayUtil.printError("This field cannot be empty. Please try again.");
            }
        } while (value.isEmpty());
        return value;
    }

    private static int promptId(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                DisplayUtil.printError("Please enter a valid numeric ID.");
            }
        }
    }

    private static Priority promptPriority() {
        while (true) {
            System.out.print("  Enter Priority (1=LOW, 2=MEDIUM, 3=HIGH): ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1": return Priority.LOW;
                case "2": return Priority.MEDIUM;
                case "3": return Priority.HIGH;
                default: DisplayUtil.printError("Please enter 1, 2, or 3.");
            }
        }
    }
}
