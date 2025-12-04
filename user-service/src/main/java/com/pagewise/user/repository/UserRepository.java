package com.pagewise.user.repository;

import com.pagewise.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    List<User> findByType(User.UserType type);
    List<User> findByIsActiveTrue();
}

