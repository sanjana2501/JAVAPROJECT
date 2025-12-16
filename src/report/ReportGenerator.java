package report;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import model.Student;
import strategy.DefaultRiskStrategy;
import strategy.RiskStrategy;

/**
 * Concrete report generator using Builder pattern to configure file names.
 */
public class ReportGenerator extends AbstractReport {

    private final String correlationFile;
    private final String defaulterFile;
    private RiskStrategy riskStrategy;

    public ReportGenerator(String correlationFile, String defaulterFile) {
        this.correlationFile = correlationFile;
        this.defaulterFile = defaulterFile;
        this.riskStrategy = new DefaultRiskStrategy(); // default
    }

    public void setRiskStrategy1(RiskStrategy strategy) {
        this.riskStrategy = strategy;
    }

    @Override
    public void generateCorrelationReport(double value) throws IOException {
        try (FileWriter fw = new FileWriter(correlationFile)) {
            if (Double.isNaN(value)) {
                fw.write("Correlation (Attendance vs Marks): NaN (insufficient data or zero variance)\n");
            } else {
                fw.write(String.format("Correlation (Attendance vs Marks): %.6f%n", value));
            }
        }
    }

    @Override
    public void generateDefaulterReport(Map<String, Student> students) throws IOException {
        try (FileWriter fw = new FileWriter(defaulterFile)) {
            fw.write("StudentID,Name,AttendancePercent,Marks\n");
            for (Student s : students.values()) {
                if (riskStrategy.isAtRisk(s)) {
                    String line = String.format("%s,%s,%.2f,%.2f%n",
                            s.getStudentId(),
                            s.getName(),
                            s.isAttendanceSet() ? s.getAttendancePercent() : Double.NaN,
                            s.isMarksSet() ? s.getMarks() : Double.NaN);
                    fw.write(line);
                }
            }
        }
    }

	public void setRiskStrategy(RiskStrategy currentRiskStrategy) {
		// TODO Auto-generated method stub
		
	}
}

