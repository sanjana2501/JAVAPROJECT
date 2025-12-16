package model;

public class Student extends Person {
    private double attendancePercent = 0.0;
    private double marks = 0.0;
    private boolean attendanceSet = false;
    private boolean marksSet = false;

    public Student(String id, String name) {
        super(id, name);
    }

    public void setAttendancePercent(double attendancePercent) {
        this.attendancePercent = attendancePercent;
        this.attendanceSet = true;
    }

    public void setMarks(double marks) {
        this.marks = marks;
        this.marksSet = true;
    }

    public double getAttendancePercent() {
        return attendancePercent;
    }

    public double getMarks() {
        return marks;
    }

    public boolean isAttendanceSet() {
        return attendanceSet;
    }

    public boolean isMarksSet() {
        return marksSet;
    }
}


