package mz.co.aprendaacodar.exam.repository;
import mz.co.aprendaacodar.exam.entity.FinalExam;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface FinalExamRepository extends JpaRepository<FinalExam,UUID>{Optional<FinalExam> findByCourseId(UUID courseId);}
