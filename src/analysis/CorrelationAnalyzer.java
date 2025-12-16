package analysis;

import java.util.Map;
import model.Student;

public class CorrelationAnalyzer implements Analyzer {

    @Override
    public double computeCorrelation(Map<String, Student> students) {
        // collect paired values only for students having both attendance and marks
        int n = 0;
        for (Student s : students.values()) {
            if (s.isAttendanceSet() && s.isMarksSet()) n++;
        }

        if (n < 2) {
            // not enough data to compute meaningful correlation
            return Double.NaN;
        }

        double[] x = new double[n];
        double[] y = new double[n];
        int idx = 0;
        for (Student s : students.values()) {
            if (s.isAttendanceSet() && s.isMarksSet()) {
                x[idx] = s.getAttendancePercent();
                y[idx] = s.getMarks();
                idx++;
            }
        }

        double meanX = mean(x);
        double meanY = mean(y);

        double numerator = 0.0;
        double sumSqX = 0.0;
        double sumSqY = 0.0;

        for (int i = 0; i < n; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            numerator += dx * dy;
            sumSqX += dx * dx;
            sumSqY += dy * dy;
        }

        double denom = Math.sqrt(sumSqX * sumSqY);
        if (denom == 0.0) {
            return Double.NaN; // no variance in one of the series
        }
        return numerator / denom;
    }

    private double mean(double[] arr) {
        double s = 0.0;
        for (double v : arr) s += v;
        return s / arr.length;
    }
}

