package report;

import java.io.IOException;
import java.util.Map;
import model.Student;

public abstract class AbstractReport {
    public abstract void generateCorrelationReport(double value) throws IOException;
    public abstract void generateDefaulterReport(Map<String, Student> students) throws IOException;
}
