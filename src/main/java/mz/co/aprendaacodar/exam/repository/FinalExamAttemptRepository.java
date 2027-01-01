package mz.co.aprendaacodar.exam.repository;
import mz.co.aprendaacodar.exam.entity.FinalExamAttempt;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface FinalExamAttemptRepository extends JpaRepository<FinalExamAttempt,UUID>{List<FinalExamAttempt> findAllByEnrollmentIdAndExamIdOrderByAttemptNumber(UUID enrollmentId,UUID examId);Optional<FinalExamAttempt> findFirstByEnrollmentIdAndExamIdAndSubmittedAtIsNull(UUID enrollmentId,UUID examId);boolean existsByExamId(UUID examId);}
