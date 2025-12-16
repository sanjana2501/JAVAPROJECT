package analysis;

import java.util.Map;
import model.Student;

public interface Analyzer {
    /**
     * Compute correlation (Pearson r) between attendance% and marks.
     * Returns Double.NaN if correlation cannot be computed.
     */
    double computeCorrelation(Map<String, Student> students);
}
