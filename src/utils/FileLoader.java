package utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

import exceptions.DataMismatchException;
import model.Student;

/**
 * Loads attendance.csv and marks.csv and merges into a Map<StudentId, Student>.
 *
 * Expected CSV format (header inclusive):
 * attendance.csv: StudentID,Name,AttendancePercent
 * marks.csv:      StudentID,Name,Marks
 *
 * Throws DataMismatchException if marks file has student id not present in attendance file.
 */
public class FileLoader {

    /**
     * Loads files. If attendance file contains students not present in marks, they will still be present
     * but marks won't be set. If marks contains student not found in attendance => throws DataMismatchException.
     */
    public static Map<String, Student> load(String attendanceCsvPath, String marksCsvPath) throws Exception {
        Map<String, Student> students = new HashMap<>();

        // Read attendance.csv
        try (BufferedReader br = new BufferedReader(new FileReader(attendanceCsvPath))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 3) continue; // skip invalid lines
                String id = parts[0].trim();
                String name = parts[1].trim();
                double attendance = Double.parseDouble(parts[2].trim());
                Student s = new Student(id, name);
                s.setAttendancePercent(attendance);
                students.put(id, s);
            }
        }

        // Read marks.csv
        try (BufferedReader br = new BufferedReader(new FileReader(marksCsvPath))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 3) continue; // skip invalid lines
                String id = parts[0].trim();
                String name = parts[1].trim();
                double marks = Double.parseDouble(parts[2].trim());
                if (!students.containsKey(id)) {
                    // We expect join on StudentID — if marks-file has unknown ID we throw
                    throw new DataMismatchException("Marks file contains unknown StudentID: " + id);
                }
                Student s = students.get(id);
                s.setMarks(marks);
            }
        }

        return students;
    }
}
