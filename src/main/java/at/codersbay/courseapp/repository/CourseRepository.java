package at.codersbay.courseapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import at.codersbay.courseapp.entity.Course;

import java.time.LocalDate;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate date1, LocalDate date2);

    List<Course> findByStartDateAfter(LocalDate date);

    @Query("SELECT c FROM Course c WHERE c.endDate >= :date")
    List<Course> findAvailableCourses(@Param("date") LocalDate date);
}