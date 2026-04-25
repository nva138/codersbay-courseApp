package at.codersbay.courseapp;

import at.codersbay.courseapp.entity.User;
import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.repository.UserRepository;
import at.codersbay.courseapp.repository.BookingRepository;
import at.codersbay.courseapp.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public DataInitializer(CourseRepository courseRepository,
                           UserRepository userRepository,
                           BookingRepository bookingRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void run(String... args) {

        Course course1 = new Course();
        course1.setTitle("Java Basics");
        course1.setDescription("Introduction to Java programming");
        course1.setStartDate(LocalDate.of(2026, 3, 1));
        course1.setEndDate(LocalDate.of(2026, 4, 30));
        course1.setMaxParticipants(20);
        courseRepository.save(course1);

        Course course2 = new Course();
        course2.setTitle("Advanced Spring Boot");
        course2.setDescription("Building REST APIs with Spring Boot");
        course2.setStartDate(LocalDate.of(2026, 5, 1));
        course2.setEndDate(LocalDate.of(2026, 6, 30));
        course2.setMaxParticipants(15);
        courseRepository.save(course2);

        Course course3 = new Course();
        course3.setTitle("Database Design");
        course3.setDescription("Relational Databases and SQL");
        course3.setStartDate(LocalDate.of(2026, 1, 10));
        course3.setEndDate(LocalDate.of(2026, 2, 28));
        course3.setMaxParticipants(25);
        courseRepository.save(course3);

        User user1 = new User();
        user1.setUsername("max.muster");
        user1.setPassword("password123");
        user1.setEmail("max.muster@example.com");
        userRepository.save(user1);

        User user2 = new User();
        user2.setUsername("anna.schmidt");
        user2.setPassword("secure456");
        user2.setEmail("anna.schmidt@example.com");
        userRepository.save(user2);

        Booking booking1 = new Booking();
        booking1.setCourse(course1);
        booking1.setUser(user1);
        booking1.setBookingDate(LocalDate.now());
        bookingRepository.save(booking1);

        Booking booking2 = new Booking();
        booking2.setCourse(course2);
        booking2.setUser(user2);
        booking2.setBookingDate(LocalDate.now());
        bookingRepository.save(booking2);
    }
}