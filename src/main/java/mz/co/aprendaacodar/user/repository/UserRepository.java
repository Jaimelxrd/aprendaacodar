package mz.co.aprendaacodar.user.repository;
import mz.co.aprendaacodar.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import mz.co.aprendaacodar.common.enums.Enums.UserRole;
import mz.co.aprendaacodar.common.enums.Enums.UserStatus;
public interface UserRepository extends JpaRepository<User, UUID> {
 Optional<User> findByEmailIgnoreCase(String email);
 Optional<User> findByGoogleSubject(String googleSubject);
 boolean existsByEmailIgnoreCase(String email);
 List<User> findAllByRoleAndStatus(UserRole role, UserStatus status);
 boolean existsByRole(UserRole role);
 long countByRole(UserRole role);
}
