package at.codersbay.courseapp.service;

import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Optional<Course> updateCourse(Long id, Course courseDetails) {
        Optional<Course> optionalCourse = courseRepository.findById(id);
        if (optionalCourse.isEmpty()) {
            return Optional.empty();
        }
        Course course = optionalCourse.get();
        course.setTitle(courseDetails.getTitle());
        course.setDescription(courseDetails.getDescription());
        course.setStartDate(courseDetails.getStartDate());
        course.setEndDate(courseDetails.getEndDate());
        course.setMaxParticipants(courseDetails.getMaxParticipants());
        return Optional.of(courseRepository.save(course));
    }

    public boolean deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            return false;
        }
        courseRepository.deleteById(id);
        return true;
    }

    public List<Course> getOngoingCourses(LocalDate date) {
        return courseRepository.findByStartDateLessThanEqualAndEndDateGreaterThanEqual(date, date);
    }

    public List<Course> getFutureCourses(LocalDate date) {
        return courseRepository.findByStartDateAfter(date);
    }

    public List<Course> getAvailableCourses(LocalDate date) {
        return courseRepository.findAvailableCourses(date);
    }
}