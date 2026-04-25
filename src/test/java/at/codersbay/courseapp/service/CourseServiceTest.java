package at.codersbay.courseapp.service;

import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void getAllCourses_successful_returnsAllCourses() {
        Course c1 = new Course();
        c1.setTitle("Java Basics");

        Course c2 = new Course();
        c2.setTitle("Spring Boot");

        when(courseRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Course> result = courseService.getAllCourses();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Java Basics");
    }

    @Test
    void getCourseById_courseFound_returnsCourse() {
        Course course = new Course();
        course.setTitle("Spring Boot");

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Optional<Course> result = courseService.getCourseById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Spring Boot");
    }

    @Test
    void getCourseById_courseNotFound_returnsEmptyOptional() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Course> result = courseService.getCourseById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void createCourse_successful_returnsSavedCourse() {
        Course newCourse = new Course();
        newCourse.setTitle("Database Design");

        Course savedCourse = new Course();
        savedCourse.setTitle("Database Design");

        when(courseRepository.save(newCourse)).thenReturn(savedCourse);

        Course result = courseService.createCourse(newCourse);

        assertThat(result.getTitle()).isEqualTo("Database Design");
        verify(courseRepository, times(1)).save(newCourse);
    }

    @Test
    void updateCourse_successful_returnsUpdatedCourse() {
        Course existingCourse = new Course();
        existingCourse.setTitle("Old");
        existingCourse.setDescription("Old Description");
        existingCourse.setStartDate(LocalDate.of(2025, 1, 1));
        existingCourse.setEndDate(LocalDate.of(2025, 3, 1));
        existingCourse.setMaxParticipants(10);

        Course courseDetails = new Course();
        courseDetails.setTitle("New");
        courseDetails.setDescription("New Description");
        courseDetails.setStartDate(LocalDate.of(2025, 6, 1));
        courseDetails.setEndDate(LocalDate.of(2025, 9, 1));
        courseDetails.setMaxParticipants(20);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(existingCourse));
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Course> result = courseService.updateCourse(1L, courseDetails);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("New");
        assertThat(result.get().getMaxParticipants()).isEqualTo(20);
        verify(courseRepository, times(1)).save(existingCourse);
    }

    @Test
    void updateCourse_courseNotFound_returnsEmptyOptional() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Course> result = courseService.updateCourse(99L, new Course());

        assertThat(result).isEmpty();
        verify(courseRepository, never()).save(any());
    }

    @Test
    void deleteCourse_successful_returnsTrue() {
        when(courseRepository.existsById(1L)).thenReturn(true);

        boolean result = courseService.deleteCourse(1L);

        assertThat(result).isTrue();
        verify(courseRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteCourse_courseNotFound_returnsFalse() {
        when(courseRepository.existsById(99L)).thenReturn(false);

        boolean result = courseService.deleteCourse(99L);

        assertThat(result).isFalse();
        verify(courseRepository, never()).deleteById(any());
    }
}