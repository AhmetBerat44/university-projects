/**
 * One application of a student to a course.
 *
 * The same object is used in three roles at once:
 *   - entry of the course's enrolled heap or waiting heap ({@code heapIndex}),
 *   - node of the student's schedule treap ({@code left}, {@code right}, {@code priority}),
 *   - carrier of the immutable priority score and application time.
 * Keeping one object for all three avoids duplicating up to 2*10^6 records.
 */
public class Application {

    final Student student;
    final Course course;
    /** score = 325*m + 125*year + gpa*100, computed once at creation. */
    final int score;
    /** Global creation order; smaller means earlier, i.e. stronger on ties. */
    final int time;

    /** Position inside the heap that currently holds this application, -1 if none. */
    int heapIndex = -1;
    /** True while the student holds a seat, false while waiting. */
    boolean enrolled;

    /* ---- schedule treap links (key = (course.day, course.start)) ---- */
    Application left;
    Application right;
    final int priority;

    Application(Student student, Course course, int score, int time, int priority) {
        this.student = student;
        this.course = course;
        this.score = score;
        this.time = time;
        this.priority = priority;
    }

    /** True when {@code a} is a stronger application than {@code b}. */
    static boolean stronger(Application a, Application b) {
        if (a.score != b.score) {
            return a.score > b.score;
        }
        return a.time < b.time;
    }
}
