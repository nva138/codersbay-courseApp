package at.codersbay.courseapp.exception;

public class CourseFullException extends RuntimeException {

    public CourseFullException(Long courseId) {
        super("Course with ID " + courseId + " has reached the maximum number of participants.");
    }
}