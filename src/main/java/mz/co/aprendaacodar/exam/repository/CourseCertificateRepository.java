package mz.co.aprendaacodar.exam.repository;
import mz.co.aprendaacodar.exam.entity.CourseCertificate;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface CourseCertificateRepository extends JpaRepository<CourseCertificate,UUID>{Optional<CourseCertificate> findByEnrollmentId(UUID enrollmentId);Optional<CourseCertificate> findByVerificationCodeIgnoreCase(String code);}
