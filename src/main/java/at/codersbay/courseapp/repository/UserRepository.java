package at.codersbay.courseapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import at.codersbay.courseapp.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}