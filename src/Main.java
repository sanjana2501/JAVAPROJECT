import java.io.File;
import java.util.Map;
import java.util.Scanner;

import analysis.CorrelationAnalyzer;
import analysis.Analyzer;
import exceptions.DataMismatchException;
import model.Student;
import report.ReportBuilder;
import report.ReportGenerator;
import strategy.DefaultRiskStrategy;
import strategy.RiskStrategy;
import utils.FileLoader;

public class Main {

    private static Map<String, Student> students = null;
    private static double lastCorrelation = Double.NaN;
    private static RiskStrategy currentRiskStrategy = new DefaultRiskStrategy(); // default thresholds

    public static void main(String[] args) {
        System.out.println("=== Digital Attendance & Performance Dashboard (Menu CLI) ===");
        Scanner sc = new Scanner(System.in);

        // If user provided files as args, attempt to load immediately
        if (args.length >= 2) {
            try {
                loadFiles(args[0], args[1]);
            } catch (Exception e) {
                System.err.println("Could not load files from args: " + e.getMessage());
            }
        }

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Choose option (1-7): ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.print("Path to attendance.csv: ");
                    String att = sc.nextLine().trim();
                    System.out.print("Path to marks.csv: ");
                    String marks = sc.nextLine().trim();
                    try {
                        loadFiles(att, marks);
                    } catch (DataMismatchException dme) {
                        System.err.println("Data mismatch: " + dme.getMessage());
                    } catch (NumberFormatException nfe) {
                        System.err.println("Number format error: ensure numeric values in CSV.");
                    } catch (Exception e) {
                        System.err.println("Error loading files: " + e.getMessage());
                    }
                    break;

                case "2":
                    if (ensureLoaded()) {
                        printStudentSummary();
                    }
                    break;

                case "3":
                    if (ensureLoaded()) {
                        computeAndShowCorrelation();
                    }
                    break;

                case "4":
                    if (ensureLoaded()) {
                        generateReportsInteractive(sc);
                    }
                    break;

                case "5":
                    changeRiskThresholdsInteractive(sc);
                    break;

                case "6":
                    printLastResults();
                    break;

                case "7":
                    running = false;
                    break;

                default:
                    System.out.println("Unknown option. Enter a number between 1 and 7.");
            }
            System.out.println();
        }

        System.out.println("Exiting. Goodbye!");
        sc.close();
    }

    private static void printMenu() {
        System.out.println("--------------------------------------------------");
        System.out.println("1) Load CSV files (attendance & marks)");
        System.out.println("2) Show students summary");
        System.out.println("3) Compute correlation (attendance vs marks)");
        System.out.println("4) Generate reports (correlation.txt, defaulters.csv)");
        System.out.println("5) Change risk thresholds (attendance%, marks)");
        System.out.println("6) Show last computed results");
        System.out.println("7) Exit");
        System.out.println("--------------------------------------------------");
    }

    private static void loadFiles(String attendancePath, String marksPath) throws Exception {
        File f1 = new File(attendancePath);
        File f2 = new File(marksPath);
        if (!f1.exists()) {
            throw new Exception("Attendance file not found: " + attendancePath);
        }
        if (!f2.exists()) {
            throw new Exception("Marks file not found: " + marksPath);
        }
        students = FileLoader.load(attendancePath, marksPath);
        lastCorrelation = Double.NaN;
        System.out.println("Loaded " + students.size() + " students.");
    }

    private static boolean ensureLoaded() {
        if (students == null) {
            System.out.println("No data loaded yet. Use menu option 1 to load CSV files (or run with file paths as args).");
            return false;
        }
        return true;
    }

    private static void printStudentSummary() {
        System.out.printf("%-10s %-15s %-10s %-10s%n", "StudentID", "Name", "Attendance", "Marks");
        System.out.println("--------------------------------------------------------");
        for (Student s : students.values()) {
            String att = s.isAttendanceSet() ? String.format("%.2f", s.getAttendancePercent()) : "N/A";
            String mk = s.isMarksSet() ? String.format("%.2f", s.getMarks()) : "N/A";
            System.out.printf("%-10s %-15s %-10s %-10s%n", s.getStudentId(), s.getName(), att, mk);
        }
    }

    private static void computeAndShowCorrelation() {
        Analyzer analyzer = new CorrelationAnalyzer();
        lastCorrelation = analyzer.computeCorrelation(students);
        if (Double.isNaN(lastCorrelation)) {
            System.out.println("Correlation could not be computed (insufficient data or zero variance).");
        } else {
            System.out.printf("Computed correlation (attendance vs marks): %.6f%n", lastCorrelation);
        }
    }

    private static void generateReportsInteractive(Scanner sc) {
        System.out.print("Enter output file for correlation (default: correlation.txt): ");
        String corrFile = sc.nextLine().trim();
        if (corrFile.isEmpty()) corrFile = "correlation.txt";

        System.out.print("Enter output file for defaulters (default: defaulters.csv): ");
        String defFile = sc.nextLine().trim();
        if (defFile.isEmpty()) defFile = "defaulters.csv";

        ReportGenerator generator = new ReportBuilder()
                .setCorrelationFile(corrFile)
                .setDefaulterFile(defFile)
                .build();

        generator.setRiskStrategy(currentRiskStrategy); // use currently configured thresholds

        try {
            // Ensure we have correlation computed (compute if not)
            if (Double.isNaN(lastCorrelation)) {
                computeAndShowCorrelation();
            }
            generator.generateCorrelationReport(lastCorrelation);
            generator.generateDefaulterReport(students);
            System.out.println("Reports generated:");
            System.out.println(" - " + corrFile);
            System.out.println(" - " + defFile);
        } catch (Exception e) {
            System.err.println("Error generating reports: " + e.getMessage());
        }
    }

    private static void changeRiskThresholdsInteractive(Scanner sc) {
        System.out.println("Current strategy: DefaultRiskStrategy");
        System.out.print("Enter attendance threshold percent (current default is 75.0): ");
        String aIn = sc.nextLine().trim();
        System.out.print("Enter marks threshold (current default is 40.0): ");
        String mIn = sc.nextLine().trim();

        try {
            double a = aIn.isEmpty() ? 75.0 : Double.parseDouble(aIn);
            double m = mIn.isEmpty() ? 40.0 : Double.parseDouble(mIn);
            currentRiskStrategy = new DefaultRiskStrategy(a, m);
            System.out.printf("Updated thresholds — attendance < %.2f%% OR marks < %.2f considered at risk.%n", a, m);
        } catch (NumberFormatException nfe) {
            System.err.println("Invalid number entered. Thresholds unchanged.");
        }
    }

    private static void printLastResults() {
        System.out.println("=== Last Results ===");
        if (students == null) {
            System.out.println("No data loaded.");
            return;
        }
        if (Double.isNaN(lastCorrelation)) {
            System.out.println("Correlation: not computed yet.");
        } else {
            System.out.printf("Correlation (attendance vs marks): %.6f%n", lastCorrelation);
        }
        System.out.println("Active risk thresholds: (use menu 5 to change)");
        if (currentRiskStrategy instanceof DefaultRiskStrategy) {
            // DefaultRiskStrategy does not expose getters, but we can print generic info
            System.out.println(" - Strategy: DefaultRiskStrategy (attendance threshold & marks threshold)");
        } else {
            System.out.println(" - Strategy: custom");
        }
    }
}
