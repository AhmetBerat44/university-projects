/** A registered student together with the treap holding the active schedule. */
public class Student {

    final String id;
    final String name;
    final String surname;
    final String department;
    final int year;
    /** GPA multiplied by 100, e.g. 3.50 -> 350. */
    final int gpa;

    /** Root of the schedule treap, keyed by (day, start time). */
    Application schedule;
    /** Number of applications in the active schedule. */
    int scheduleSize;

    Student(String id, String name, String surname, String department, int year, int gpa) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.department = department;
        this.year = year;
        this.gpa = gpa;
    }
}
