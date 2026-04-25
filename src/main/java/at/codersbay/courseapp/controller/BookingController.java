package at.codersbay.courseapp.controller;

import at.codersbay.courseapp.entity.Booking;
import at.codersbay.courseapp.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestParam Long courseId, @RequestParam Long userId) {
        Optional<Booking> booking = bookingService.createBooking(courseId, userId);
        if (booking.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(booking.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Course or user not found");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> cancelBooking(@PathVariable Long id) {
        if (!bookingService.cancelBooking(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Booking with ID " + id + " not found.");
        }
        return ResponseEntity.ok("Booking with ID " + id + " has been cancelled");
    }
}