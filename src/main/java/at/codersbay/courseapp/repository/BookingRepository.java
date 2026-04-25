package at.codersbay.courseapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.entity.Course;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByCourse(Course course);
}