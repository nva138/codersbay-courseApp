package at.codersbay.courseapp.service;

import at.codersbay.courseapp.entity.User;
import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.exception.CourseFullException;
import at.codersbay.courseapp.repository.UserRepository;
import at.codersbay.courseapp.repository.BookingRepository;
import at.codersbay.courseapp.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void createBooking_successful() {
        Course course = new Course();
        course.setTitle("Java Basics");
        course.setMaxParticipants(10);

        User user = new User();
        user.setUsername("max");

        Booking savedBooking = new Booking();
        savedBooking.setCourse(course);
        savedBooking.setUser(user);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        Optional<Booking> result = bookingService.createBooking(1L, 2L);

        assertThat(result).isPresent();
        assertThat(result.get().getCourse().getTitle()).isEqualTo("Java Basics");
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void createBooking_courseNotFound() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Booking> result = bookingService.createBooking(99L, 1L);

        assertThat(result).isEmpty();
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_userNotFound() {
        Course course = new Course();
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Booking> result = bookingService.createBooking(1L, 99L);

        assertThat(result).isEmpty();
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancelBooking_successful() {
        when(bookingRepository.existsById(1L)).thenReturn(true);
        boolean result = bookingService.cancelBooking(1L);
        assertThat(result).isTrue();
        verify(bookingRepository, times(1)).deleteById(1L);
    }

    @Test
    void cancelBooking_notFound() {
        when(bookingRepository.existsById(99L)).thenReturn(false);

        boolean result = bookingService.cancelBooking(99L);

        assertThat(result).isFalse();
        verify(bookingRepository, never()).deleteById(any());
    }

    @Test
    void createBooking_courseFull_throwsCourseFullException() {
        Course course = new Course();
        course.setMaxParticipants(2);

        User user = new User();
        user.setUsername("anna");

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(bookingRepository.countByCourse(course)).thenReturn(2L);

        assertThatThrownBy(() -> bookingService.createBooking(1L, 3L))
                .isInstanceOf(CourseFullException.class);
        verify(bookingRepository, never()).save(any());
    }
}