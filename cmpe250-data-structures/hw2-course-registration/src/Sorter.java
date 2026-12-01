/**
 * Hand written merge sorts used by the report commands.
 * Merge sort is stable and runs in O(n log n) in the worst case.
 */
public final class Sorter {

    private Sorter() {
    }

    /* ------------------------------------------------------------ students */

    /** Sorts students by id, ascending, using String.compareTo order. */
    static void sortStudents(Student[] a, int length) {
        if (length < 2) {
            return;
        }
        Student[] buffer = new Student[length];
        mergeSortStudents(a, buffer, 0, length - 1);
    }

    private static void mergeSortStudents(Student[] a, Student[] buffer, int lo, int hi) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) >>> 1;
        mergeSortStudents(a, buffer, lo, mid);
        mergeSortStudents(a, buffer, mid + 1, hi);
        if (a[mid].id.compareTo(a[mid + 1].id) <= 0) {
            return;
        }
        int i = lo;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= hi) {
            if (a[i].id.compareTo(a[j].id) <= 0) {
                buffer[k++] = a[i++];
            } else {
                buffer[k++] = a[j++];
            }
        }
        while (i <= mid) {
            buffer[k++] = a[i++];
        }
        while (j <= hi) {
            buffer[k++] = a[j++];
        }
        System.arraycopy(buffer, 0, a, lo, k);
    }

    /** Merges two id-sorted arrays into a new one. */
    static Student[] mergeStudents(Student[] left, int leftLength, Student[] right, int rightLength) {
        Student[] out = new Student[leftLength + rightLength];
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < leftLength && j < rightLength) {
            if (left[i].id.compareTo(right[j].id) <= 0) {
                out[k++] = left[i++];
            } else {
                out[k++] = right[j++];
            }
        }
        while (i < leftLength) {
            out[k++] = left[i++];
        }
        while (j < rightLength) {
            out[k++] = right[j++];
        }
        return out;
    }

    /* ------------------------------------------------------------- courses */

    /**
     * Sorts courses by fill ratio (enrolled/capacity) in descending order,
     * ties broken by course code ascending. The ratios are compared exactly
     * with cross multiplication in long arithmetic, never with division.
     */
    static void sortCourses(Course[] a, int length) {
        if (length < 2) {
            return;
        }
        Course[] buffer = new Course[length];
        mergeSortCourses(a, buffer, 0, length - 1);
    }

    private static void mergeSortCourses(Course[] a, Course[] buffer, int lo, int hi) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) >>> 1;
        mergeSortCourses(a, buffer, lo, mid);
        mergeSortCourses(a, buffer, mid + 1, hi);
        if (compareCourses(a[mid], a[mid + 1]) <= 0) {
            return;
        }
        int i = lo;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= hi) {
            if (compareCourses(a[i], a[j]) <= 0) {
                buffer[k++] = a[i++];
            } else {
                buffer[k++] = a[j++];
            }
        }
        while (i <= mid) {
            buffer[k++] = a[i++];
        }
        while (j <= hi) {
            buffer[k++] = a[j++];
        }
        System.arraycopy(buffer, 0, a, lo, k);
    }

    private static int compareCourses(Course x, Course y) {
        // x before y when its fill ratio is larger: ex/cx > ey/cy  <=>  ex*cy > ey*cx
        long left = (long) x.enrolled.size() * (long) y.capacity;
        long right = (long) y.enrolled.size() * (long) x.capacity;
        if (left != right) {
            return left > right ? -1 : 1;
        }
        return x.code.compareTo(y.code);
    }

    /* -------------------------------------------------------- applications */

    /** Sorts applications strongest first. */
    static void sortApplications(Application[] a, int length) {
        if (length < 2) {
            return;
        }
        Application[] buffer = new Application[length];
        mergeSortApplications(a, buffer, 0, length - 1);
    }

    private static void mergeSortApplications(Application[] a, Application[] buffer, int lo, int hi) {
        if (lo >= hi) {
            return;
        }
        int mid = (lo + hi) >>> 1;
        mergeSortApplications(a, buffer, lo, mid);
        mergeSortApplications(a, buffer, mid + 1, hi);
        if (!Application.stronger(a[mid + 1], a[mid])) {
            return;
        }
        int i = lo;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= hi) {
            if (Application.stronger(a[j], a[i])) {
                buffer[k++] = a[j++];
            } else {
                buffer[k++] = a[i++];
            }
        }
        while (i <= mid) {
            buffer[k++] = a[i++];
        }
        while (j <= hi) {
            buffer[k++] = a[j++];
        }
        System.arraycopy(buffer, 0, a, lo, k);
    }
}
