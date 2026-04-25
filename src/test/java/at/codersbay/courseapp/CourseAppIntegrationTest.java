package at.codersbay.courseapp;

import at.codersbay.courseapp.entity.User;
import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.entity.Course;
import at.codersbay.courseapp.repository.UserRepository;
import at.codersbay.courseapp.repository.BookingRepository;
import at.codersbay.courseapp.repository.CourseRepository;
import at.codersbay.courseapp.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseAppIntegrationTest {


    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    CourseAppIntegrationTest(CourseRepository courseRepository, UserRepository userRepository, BookingRepository bookingRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getCourses_successful_returnsHTTP200AndList() throws Exception {
        Course c1 = new Course();
        c1.setTitle("Java Basics");
        c1.setDescription("Introduction");
        c1.setStartDate(LocalDate.of(2025, 6, 1));
        c1.setEndDate(LocalDate.of(2025, 8, 1));
        c1.setMaxParticipants(10);
        courseRepository.save(c1);

        Course c2 = new Course();
        c2.setTitle("Spring Boot");
        c2.setDescription("REST APIs");
        c2.setStartDate(LocalDate.of(2025, 9, 1));
        c2.setEndDate(LocalDate.of(2025, 11, 1));
        c2.setMaxParticipants(15);
        courseRepository.save(c2);

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Java Basics"))
                .andExpect(jsonPath("$[1].title").value("Spring Boot"));
    }

    @Test
    void postCourse_successful_returnsHTTP201AndSavedCourse() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Database Design",
                                  "description": "SQL and relational DBs",
                                  "startDate": "2025-10-01",
                                  "endDate": "2025-12-01",
                                  "maxParticipants": 20
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Database Design"))
                .andExpect(jsonPath("$.maxParticipants").value(20))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void postBooking_courseFull_returnsHTTP409() throws Exception {
        Course course = new Course();
        course.setTitle("Full Course");
        course.setDescription("Test");
        course.setStartDate(LocalDate.of(2025, 6, 1));
        course.setEndDate(LocalDate.of(2025, 8, 1));
        course.setMaxParticipants(1);
        courseRepository.save(course);

        User user1 = new User();
        user1.setUsername("max");
        user1.setPassword("pass");
        user1.setEmail("max@test.com");
        userRepository.save(user1);

        Booking booking = new Booking();
        booking.setCourse(course);
        booking.setUser(user1);
        booking.setBookingDate(LocalDate.now());
        bookingRepository.save(booking);

        User user2 = new User();
        user2.setUsername("anna");
        user2.setPassword("pass");
        user2.setEmail("anna@test.com");
        userRepository.save(user2);

        mockMvc.perform(post("/api/bookings")
                        .param("courseId", String.valueOf(course.getId()))
                        .param("userId", String.valueOf(user2.getId())))
                .andExpect(status().isConflict());
    }

    @Test
    void postUser_missingRequiredFields_returnsHTTP400() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "",
                                  "password": "",
                                  "email": "not-a-valid-format"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}