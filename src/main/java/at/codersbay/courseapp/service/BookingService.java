package at.codersbay.courseapp.service;

import at.codersbay.courseapp.entity.User;
import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.exception.CourseFullException;
import at.codersbay.courseapp.repository.UserRepository;
import at.codersbay.courseapp.repository.BookingRepository;
import at.codersbay.courseapp.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.persistence.EntityNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> createBooking(Long courseId, Long userId) {
        Optional<Course> course = courseRepository.findById(courseId);
        if (course.isEmpty()) {
            throw new EntityNotFoundException("Course with ID " + courseId + " not found");
        }

        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID " + userId + " not found");
        }

        long currentParticipants = bookingRepository.countByCourse(course.get());
        if (currentParticipants >= course.get().getMaxParticipants()) {
            throw new CourseFullException(courseId);
        }

        Booking booking = new Booking();
        booking.setCourse(course.get());
        booking.setUser(user.get());
        booking.setBookingDate(LocalDate.now());

        return Optional.of(bookingRepository.save(booking));
    }

    public boolean cancelBooking(Long id) {
        if (!bookingRepository.existsById(id)) {
            return false;
        }
        bookingRepository.deleteById(id);
        return true;
    }
}