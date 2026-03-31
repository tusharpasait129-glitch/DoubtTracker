package doubttracker.util;

import doubttracker.model.Doubt;
import doubttracker.model.Doubt.Status;
import doubttracker.model.Doubt.Priority;

import java.util.List;
import java.util.Map;

public class DisplayUtil {

    private static final String LINE   = "─".repeat(72);
    private static final String DLINE  = "═".repeat(72);

    public static void printHeader(String title) {
        System.out.println();
        System.out.println(DLINE);
        System.out.println("  " + title.toUpperCase());
        System.out.println(DLINE);
    }

    public static void printSection(String title) {
        System.out.println();
        System.out.println("  ── " + title + " " + "─".repeat(Math.max(0, 65 - title.length())));
    }

    public static void printDoubtCard(Doubt d) {
        System.out.println();
        System.out.println("  " + LINE);
        System.out.printf("  #%-4d  %-10s  Priority: %-6s  Date: %s%n",
                d.getId(),
                statusBadge(d.getStatus()),
                priorityBadge(d.getPriority()),
                d.getCreatedAtFormatted());
        System.out.println("  " + LINE);
        System.out.printf("  Subject : %s%n", d.getSubject());
        System.out.printf("  Topic   : %s%n", d.getTopic());
        System.out.printf("  Question: %s%n", d.getQuestionText());
        if (!d.getNotes().isEmpty()) {
            System.out.printf("  Notes   : %s%n", d.getNotes());
        }
        if (d.getStatus() == Status.RESOLVED) {
            System.out.printf("  Resolved: %s%n", d.getResolvedAtFormatted());
        }
    }

    public static void printDoubtList(List<Doubt> doubts, String emptyMessage) {
        if (doubts.isEmpty()) {
            System.out.println("\n  (No doubts found: " + emptyMessage + ")");
            return;
        }
        System.out.println();
        System.out.printf("  %-5s %-12s %-8s %-16s %-16s %s%n",
                "ID", "STATUS", "PRIORITY", "SUBJECT", "TOPIC", "QUESTION");
        System.out.println("  " + LINE);
        for (Doubt d : doubts) {
            System.out.printf("  %-5d %-12s %-8s %-16s %-16s %s%n",
                    d.getId(),
                    statusBadge(d.getStatus()),
                    d.getPriority(),
                    truncate(d.getSubject(), 15),
                    truncate(d.getTopic(), 15),
                    truncate(d.getQuestionText(), 28));
        }
        System.out.println("  " + LINE);
        System.out.printf("  Total: %d doubt(s)%n", doubts.size());
    }

    public static void printSummaryReport(
            int total, int pending, int resolved,
            Map<String, long[]> bySubject) {

        printHeader("Summary Report");

        System.out.println();
        System.out.printf("  %-20s %d%n", "Total Doubts:",   total);
        System.out.printf("  %-20s %d%n", "Pending:",        pending);
        System.out.printf("  %-20s %d%n", "Resolved:",       resolved);
        if (total > 0) {
            double pct = (resolved * 100.0) / total;
            System.out.printf("  %-20s %.1f%%%n", "Resolution Rate:", pct);
        }

        if (!bySubject.isEmpty()) {
            printSection("Breakdown by Subject");
            System.out.printf("  %-20s %8s %8s %8s%n", "SUBJECT", "TOTAL", "PENDING", "RESOLVED");
            System.out.println("  " + "─".repeat(50));
            for (Map.Entry<String, long[]> entry : bySubject.entrySet()) {
                long[] counts = entry.getValue();
                System.out.printf("  %-20s %8d %8d %8d%n",
                        truncate(entry.getKey(), 19), counts[0], counts[1], counts[2]);
            }
        }
        System.out.println();
    }

    public static void printSuccess(String message) {
        System.out.println("\n  [OK] " + message);
    }

    public static void printError(String message) {
        System.out.println("\n  [!]  " + message);
    }

    public static void printInfo(String message) {
        System.out.println("       " + message);
    }

    private static String statusBadge(Status s) {
        return s == Status.RESOLVED ? "[RESOLVED]" : "[PENDING] ";
    }

    private static String priorityBadge(Priority p) {
        switch (p) {
            case HIGH:   return "HIGH  ";
            case MEDIUM: return "MEDIUM";
            default:     return "LOW   ";
        }
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
