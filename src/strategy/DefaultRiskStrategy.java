package strategy;

import model.Student;

/**
 * Default rule:
 * - at risk if attendance < 75% OR marks < 40
 */
public class DefaultRiskStrategy implements RiskStrategy {

    private final double attendanceThreshold;
    private final double marksThreshold;

    public DefaultRiskStrategy() {
        this(75.0, 40.0);
    }

    public DefaultRiskStrategy(double attendanceThreshold, double marksThreshold) {
        this.attendanceThreshold = attendanceThreshold;
        this.marksThreshold = marksThreshold;
    }

    @Override
    public boolean isAtRisk(Student s) {
        return (s.isAttendanceSet() && s.getAttendancePercent() < attendanceThreshold) ||
               (s.isMarksSet() && s.getMarks() < marksThreshold);
    }
}

