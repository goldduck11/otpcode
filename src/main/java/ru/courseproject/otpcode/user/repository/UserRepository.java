package ru.courseproject.otpcode.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.courseproject.otpcode.user.model.User;
import ru.courseproject.otpcode.user.model.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByRole(UserRole role);

    default boolean existsAdmin() {
        return existsByRole(UserRole.ADMIN);
    }

    List<User> findAllByRoleNotOrderById(UserRole role);

    default List<User> findAllNonAdmins() {
        return findAllByRoleNotOrderById(UserRole.ADMIN);
    }

    @Modifying
    @Query("delete from User u where u.id = :id")
    int deleteByIdReturningCount(@Param("id") Long id);
}
