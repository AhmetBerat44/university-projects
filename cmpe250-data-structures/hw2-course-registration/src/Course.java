/** A course with its single weekly session and its two priority queues. */
public class Course {

    final String code;
    /** Leading letters of the code, e.g. CMPE205 -> CMPE. */
    final String department;
    final int capacity;
    /** Minimum GPA multiplied by 100. */
    final int minGpa;
    /** 0 = Mon ... 4 = Fri. */
    final int day;
    /** Start and end of the session in minutes after midnight. */
    final int start;
    final int end;
    final String startText;
    final String endText;
    final String building;
    /** Index of the building inside the campus graph, -1 when unknown. */
    int buildingNode = -1;

    /** Enrolled applications, weakest on top so a full course can be challenged. */
    final AppHeap enrolled;
    /** Waiting applications, strongest on top so promotion is O(log n). */
    final AppHeap waiting;

    Course(String code, String department, int capacity, int minGpa, int day,
           int start, int end, String startText, String endText, String building) {
        this.code = code;
        this.department = department;
        this.capacity = capacity;
        this.minGpa = minGpa;
        this.day = day;
        this.start = start;
        this.end = end;
        this.startText = startText;
        this.endText = endText;
        this.building = building;
        this.enrolled = new AppHeap(false);
        this.waiting = new AppHeap(true);
    }
}
