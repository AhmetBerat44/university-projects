import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * CMPE250 Project 2 - Course Registration System.
 *
 * Phase 1: java -cp src Main 1 <input_file> <output_file>
 * Phase 2: java -cp src Main 2 <graph_file> <input_file> <output_file>
 *
 * Only java.util.ArrayList is used; every other data structure (hash map, heaps,
 * balanced tree, sorting, graph) is implemented in this project.
 */
public class Main {

    private static final String[] DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    /** phase 1 or 2; in phase 1 there is no campus map and Route is an error. */
    static int phase = 1;

    static final StringMap students = new StringMap(1 << 20);
    static final StringMap courses = new StringMap(1 << 15);

    /** All courses in insertion order, for CourseOccupancy. */
    static final ArrayList<Course> courseList = new ArrayList<Course>();

    /** Students already sorted by id, plus the ones added since the last report. */
    static Student[] sortedStudents = new Student[0];
    static int sortedCount;
    static Student[] pendingStudents = new Student[64];
    static int pendingCount;

    static Graph graph;

    /** Creation counter giving every application a unique, increasing timestamp. */
    static int applicationClock;

    /* ------------------------------------------------------------ plumbing */

    private static final StringBuilder out = new StringBuilder(1 << 17);
    private static BufferedWriter writer;

    /** Reusable token array for the line splitter. */
    private static String[] token = new String[16];

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Usage: java Main 1 <input> <output>  |  java Main 2 <graph> <input> <output>");
            return;
        }

        phase = Integer.parseInt(args[0].trim());
        String inputFile;
        String outputFile;

        if (phase == 2) {
            if (args.length < 4) {
                System.err.println("Usage: java Main 2 <graph> <input> <output>");
                return;
            }
            String graphFile = args[1];
            inputFile = args[2];
            outputFile = args[3];
            readGraph(graphFile);
        } else {
            inputFile = args[1];
            outputFile = args[2];
        }

        BufferedReader reader = new BufferedReader(new FileReader(inputFile), 1 << 16);
        writer = new BufferedWriter(new FileWriter(outputFile), 1 << 16);

        String line;
        while ((line = reader.readLine()) != null) {
            int count = split(line);
            if (count == 0) {
                continue;
            }
            String command = token[0];
            if (command.equals("Apply") && count >= 3) {
                apply(token[1], token[2]);
            } else if (command.equals("AddStudent") && count >= 7) {
                addStudent(token[1], token[2], token[3], token[4], token[5], token[6]);
            } else if (command.equals("AddCourse") && count >= 8) {
                addCourse(token[1], token[2], token[3], token[4], token[5], token[6], token[7]);
            } else if (command.equals("Drop") && count >= 3) {
                drop(token[1], token[2]);
            } else if (command.equals("GetRegistrationStatus") && count >= 3) {
                getRegistrationStatus(token[1], token[2]);
            } else if (command.equals("GetStudent") && count >= 2) {
                getStudent(token[1]);
            } else if (command.equals("GetCourse") && count >= 2) {
                getCourse(token[1]);
            } else if (command.equals("CourseOccupancy")) {
                courseOccupancy();
            } else if (command.equals("StudentRegistration")) {
                studentRegistration();
            } else if (command.equals("Route") && count >= 3) {
                route(token[1], token[2]);
            } else {
                out.append("ERROR").append('\n');
            }
            if (out.length() > (1 << 16)) {
                flush();
            }
        }

        flush();
        reader.close();
        writer.close();
    }

    private static void flush() throws IOException {
        writer.write(out.toString());
        out.setLength(0);
    }

    /** Splits a line on runs of whitespace without using a regular expression. */
    private static int split(String line) {
        int n = 0;
        int length = line.length();
        int i = 0;
        while (i < length) {
            while (i < length && line.charAt(i) <= ' ') {
                i++;
            }
            if (i >= length) {
                break;
            }
            int j = i;
            while (j < length && line.charAt(j) > ' ') {
                j++;
            }
            if (n == token.length) {
                String[] bigger = new String[n << 1];
                System.arraycopy(token, 0, bigger, 0, n);
                token = bigger;
            }
            token[n++] = line.substring(i, j);
            i = j;
        }
        return n;
    }

    // ------------------------------------------------------------ Phase 2 input

    /** Reads the campus map. Every line of the file is "<NodeA> <NodeB> <Minutes>". */
    static void readGraph(String graphFile) throws IOException {
        graph = new Graph();
        BufferedReader reader = new BufferedReader(new FileReader(graphFile), 1 << 16);
        String line;
        while ((line = reader.readLine()) != null) {
            int count = split(line);
            if (count < 3) {
                continue;
            }
            graph.addEdge(token[0], token[1], parseInt(token[2]));
        }
        reader.close();
        graph.build();
    }

    // ------------------------------------------------------------ parsing helpers

    private static int parseInt(String s) {
        int value = 0;
        int i = 0;
        boolean negative = false;
        if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) {
            negative = s.charAt(i) == '-';
            i++;
        }
        for (; i < s.length(); i++) {
            value = value * 10 + (s.charAt(i) - '0');
        }
        return negative ? -value : value;
    }

    /** Parses a GPA such as 3.50 into hundredths (350). */
    private static int parseGpa(String s) {
        int whole = 0;
        int i = 0;
        for (; i < s.length() && s.charAt(i) != '.'; i++) {
            whole = whole * 10 + (s.charAt(i) - '0');
        }
        int fraction = 0;
        int digits = 0;
        if (i < s.length()) {
            i++;
            for (; i < s.length() && digits < 2; i++, digits++) {
                fraction = fraction * 10 + (s.charAt(i) - '0');
            }
        }
        while (digits < 2) {
            fraction *= 10;
            digits++;
        }
        return whole * 100 + fraction;
    }

    /** Parses HH:MM into minutes after midnight. */
    private static int parseTime(String s) {
        int hours = 0;
        int i = 0;
        for (; i < s.length() && s.charAt(i) != ':'; i++) {
            hours = hours * 10 + (s.charAt(i) - '0');
        }
        int minutes = 0;
        if (i < s.length()) {
            for (i++; i < s.length(); i++) {
                minutes = minutes * 10 + (s.charAt(i) - '0');
            }
        }
        return hours * 60 + minutes;
    }

    /** Day name to index, -1 when the name is not one of Mon..Fri. */
    private static int parseDay(String s) {
        for (int i = 0; i < DAY_NAMES.length; i++) {
            if (DAY_NAMES[i].equals(s)) {
                return i;
            }
        }
        return -1;
    }

    /** Leading letters of a course code, e.g. CMPE205 -> CMPE. */
    private static String departmentOf(String code) {
        int i = 0;
        while (i < code.length() && (code.charAt(i) < '0' || code.charAt(i) > '9')) {
            i++;
        }
        return code.substring(0, i);
    }

    // ------------------------------------------------------------ commands

    static void addStudent(String id, String name, String surname, String department,
                           String year, String gpa) {
        if (students.get(id) != null) {
            out.append("Student ").append(id).append(" already exists.").append('\n');
            return;
        }
        Student student = new Student(id, name, surname, department, parseInt(year), parseGpa(gpa));
        students.put(id, student);
        if (pendingCount == pendingStudents.length) {
            Student[] bigger = new Student[pendingCount << 1];
            System.arraycopy(pendingStudents, 0, bigger, 0, pendingCount);
            pendingStudents = bigger;
        }
        pendingStudents[pendingCount++] = student;
        out.append("Student ").append(name).append(' ').append(surname)
                .append(" (").append(id).append(") added.").append('\n');
    }

    static void addCourse(String code, String capacity, String minGpa, String day,
                          String start, String end, String building) {
        if (courses.get(code) != null) {
            out.append("Course ").append(code).append(" already exists.").append('\n');
            return;
        }
        Course course = new Course(code, departmentOf(code), parseInt(capacity), parseGpa(minGpa),
                parseDay(day), parseTime(start), parseTime(end), start, end, building);
        if (phase == 2) {
            course.buildingNode = graph.lookup(building);
        }
        courses.put(code, course);
        courseList.add(course);
        out.append("Course ").append(code).append(" added.").append('\n');
    }

    static void apply(String studentId, String courseCode) {
        Student student = (Student) students.get(studentId);
        Course course = (Course) courses.get(courseCode);
        if (student == null || course == null) {
            out.append("ERROR").append('\n');
            return;
        }

        // 1. already enrolled in or waiting for this course
        Application existing = Schedule.find(student.schedule, course.day, course.start);
        if (existing != null && existing.course == course) {
            out.append(studentId).append(" rejected from ").append(courseCode)
                    .append(": already applied.").append('\n');
            return;
        }

        // 2. GPA requirement
        if (student.gpa < course.minGpa) {
            out.append(studentId).append(" rejected from ").append(courseCode)
                    .append(": insufficient GPA.").append('\n');
            return;
        }

        // 3. time conflict with the neighbouring sessions of the same day.
        // A different course starting at exactly the same minute always overlaps,
        // and it plays the role of the session immediately before C.
        if (existing != null) {
            out.append(studentId).append(" rejected from ").append(courseCode)
                    .append(": time conflict with ").append(existing.course.code).append('.').append('\n');
            return;
        }
        Application before = Schedule.predecessor(student.schedule, course.day, course.start);
        if (before != null && before.course.day != course.day) {
            before = null;
        }
        Application after = Schedule.successor(student.schedule, course.day, course.start);
        if (after != null && after.course.day != course.day) {
            after = null;
        }
        if (before != null && before.course.end > course.start) {
            out.append(studentId).append(" rejected from ").append(courseCode)
                    .append(": time conflict with ").append(before.course.code).append('.').append('\n');
            return;
        }
        if (after != null && course.end > after.course.start) {
            out.append(studentId).append(" rejected from ").append(courseCode)
                    .append(": time conflict with ").append(after.course.code).append('.').append('\n');
            return;
        }

        // 4. walking reachability between consecutive sessions (phase 2 only)
        if (phase == 2) {
            if (before != null) {
                int walk = graph.distance(before.course.buildingNode, course.buildingNode);
                if (walk == Graph.INF || walk > course.start - before.course.end) {
                    out.append(studentId).append(" rejected from ").append(courseCode)
                            .append(": cannot reach on time.").append('\n');
                    return;
                }
            }
            if (after != null) {
                int walk = graph.distance(course.buildingNode, after.course.buildingNode);
                if (walk == Graph.INF || walk > after.course.start - course.end) {
                    out.append(studentId).append(" rejected from ").append(courseCode)
                            .append(": cannot reach on time.").append('\n');
                    return;
                }
            }
        }

        // The application is accepted; it occupies the slot from now on.
        int score = (student.department.equals(course.department) ? 325 : 0)
                + 125 * student.year + student.gpa;
        Application application = new Application(student, course, score,
                applicationClock++, Schedule.nextPriority());
        student.schedule = Schedule.insert(student.schedule, application);
        student.scheduleSize++;

        if (course.enrolled.size() < course.capacity) {
            application.enrolled = true;
            course.enrolled.add(application);
            out.append(studentId).append(" enrolled in ").append(courseCode).append('.').append('\n');
            return;
        }

        Application weakest = course.enrolled.peek();
        if (weakest != null && Application.stronger(application, weakest)) {
            course.enrolled.poll();
            weakest.enrolled = false;
            course.waiting.add(weakest);
            application.enrolled = true;
            course.enrolled.add(application);
            out.append(studentId).append(" enrolled in ").append(courseCode).append(", ")
                    .append(weakest.student.id).append(" moved to waiting list.").append('\n');
        } else {
            application.enrolled = false;
            course.waiting.add(application);
            out.append(studentId).append(" added to waiting list of ").append(courseCode)
                    .append('.').append('\n');
        }
    }

    static void drop(String studentId, String courseCode) {
        Student student = (Student) students.get(studentId);
        Course course = (Course) courses.get(courseCode);
        if (student == null || course == null) {
            out.append("ERROR").append('\n');
            return;
        }
        Application application = Schedule.find(student.schedule, course.day, course.start);
        if (application == null || application.course != course) {
            out.append(studentId).append(" is not registered or waiting for ")
                    .append(courseCode).append('.').append('\n');
            return;
        }

        student.schedule = Schedule.delete(student.schedule, course.day, course.start);
        student.scheduleSize--;

        if (application.enrolled) {
            course.enrolled.remove(application);
            Application promoted = course.waiting.poll();
            if (promoted != null) {
                promoted.enrolled = true;
                course.enrolled.add(promoted);
                out.append(studentId).append(" dropped ").append(courseCode).append(", ")
                        .append(promoted.student.id).append(" promoted from waiting list.").append('\n');
            } else {
                out.append(studentId).append(" dropped ").append(courseCode).append('.').append('\n');
            }
        } else {
            course.waiting.remove(application);
            out.append(studentId).append(" removed from waiting list of ")
                    .append(courseCode).append('.').append('\n');
        }
    }

    static void getRegistrationStatus(String studentId, String courseCode) {
        Student student = (Student) students.get(studentId);
        Course course = (Course) courses.get(courseCode);
        if (student == null || course == null) {
            out.append("ERROR").append('\n');
            return;
        }
        Application application = Schedule.find(student.schedule, course.day, course.start);
        if (application == null || application.course != course) {
            out.append(studentId).append(" has no application for ").append(courseCode)
                    .append('.').append('\n');
        } else if (application.enrolled) {
            out.append(studentId).append(" is enrolled in ").append(courseCode).append('.').append('\n');
        } else {
            out.append(studentId).append(" is on the waiting list of ").append(courseCode)
                    .append('.').append('\n');
        }
    }

    /** Scratch list reused by the chronological schedule traversals. */
    private static final ArrayList<Application> scheduleBuffer = new ArrayList<Application>();

    static void getStudent(String studentId) {
        Student student = (Student) students.get(studentId);
        if (student == null) {
            out.append("ERROR").append('\n');
            return;
        }
        out.append("Schedule of ").append(studentId).append(" (").append(student.name)
                .append(' ').append(student.surname).append(")");
        if (student.schedule == null) {
            out.append(": empty.").append('\n');
            return;
        }
        out.append(":").append('\n');
        scheduleBuffer.clear();
        Schedule.inOrder(student.schedule, scheduleBuffer);
        for (int i = 0; i < scheduleBuffer.size(); i++) {
            Course course = scheduleBuffer.get(i).course;
            out.append("- ").append(course.code).append(" (").append(DAY_NAMES[course.day])
                    .append(' ').append(course.startText).append('-').append(course.endText)
                    .append(", ").append(course.building).append("): ")
                    .append(scheduleBuffer.get(i).enrolled ? "ENROLLED" : "WAITING").append('\n');
        }
        scheduleBuffer.clear();
    }

    static void getCourse(String courseCode) {
        Course course = (Course) courses.get(courseCode);
        if (course == null) {
            out.append("ERROR").append('\n');
            return;
        }
        out.append("Roster for ").append(courseCode).append(" (")
                .append(course.enrolled.size()).append('/').append(course.capacity)
                .append("):").append('\n');
        appendRoster("Enrolled: ", course.enrolled);
        appendRoster("Waiting: ", course.waiting);
    }

    private static void appendRoster(String label, AppHeap heap) {
        out.append(label);
        int size = heap.size();
        if (size == 0) {
            out.append("none").append('\n');
            return;
        }
        Application[] items = heap.toArray();
        Sorter.sortApplications(items, size);
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                out.append(", ");
            }
            out.append(items[i].student.id).append(" (").append(items[i].score).append(')');
        }
        out.append('\n');
    }

    static void courseOccupancy() {
        out.append("Course occupancy:").append('\n');
        int size = courseList.size();
        Course[] all = new Course[size];
        for (int i = 0; i < size; i++) {
            all[i] = courseList.get(i);
        }
        Sorter.sortCourses(all, size);
        for (int i = 0; i < size; i++) {
            Course course = all[i];
            out.append("- ").append(course.code).append(": ").append(course.enrolled.size())
                    .append('/').append(course.capacity).append(" (waiting: ")
                    .append(course.waiting.size()).append(')').append('\n');
        }
    }

    static void studentRegistration() {
        refreshSortedStudents();
        out.append("Student registrations:").append('\n');
        for (int i = 0; i < sortedCount; i++) {
            Student student = sortedStudents[i];
            out.append("- ").append(student.id).append(": ");
            if (student.schedule == null) {
                out.append("none").append('\n');
                continue;
            }
            scheduleBuffer.clear();
            Schedule.inOrder(student.schedule, scheduleBuffer);
            for (int j = 0; j < scheduleBuffer.size(); j++) {
                if (j > 0) {
                    out.append(", ");
                }
                Application application = scheduleBuffer.get(j);
                out.append(application.course.code).append(" (")
                        .append(application.enrolled ? "ENROLLED" : "WAITING").append(')');
            }
            out.append('\n');
            scheduleBuffer.clear();
        }
    }

    /** Sorts the students added since the last report and merges them in. */
    private static void refreshSortedStudents() {
        if (pendingCount == 0) {
            return;
        }
        Sorter.sortStudents(pendingStudents, pendingCount);
        sortedStudents = Sorter.mergeStudents(sortedStudents, sortedCount, pendingStudents, pendingCount);
        sortedCount += pendingCount;
        pendingCount = 0;
        if (pendingStudents.length > 1024) {
            pendingStudents = new Student[64];
        }
    }

    static void route(String nodeA, String nodeB) {
        if (phase == 1) {
            out.append("ERROR").append('\n');
            return;
        }
        int from = graph.lookup(nodeA);
        int to = graph.lookup(nodeB);
        int walk = graph.distance(from, to);
        if (walk == Graph.INF) {
            out.append("Cannot reach ").append(nodeB).append(" from ").append(nodeA)
                    .append('.').append('\n');
        } else {
            out.append("Shortest walk from ").append(nodeA).append(" to ").append(nodeB)
                    .append(" is ").append(walk).append(" minutes.").append('\n');
        }
    }
}
