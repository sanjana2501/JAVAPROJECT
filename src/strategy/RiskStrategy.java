package strategy;

import model.Student;

public interface RiskStrategy {
    /**
     * Return true if the student is considered "at risk"
     */
    boolean isAtRisk(Student s);
}
