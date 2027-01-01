package mz.co.aprendaacodar.exam.repository;
import mz.co.aprendaacodar.exam.entity.FinalExamQuestion;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface FinalExamQuestionRepository extends JpaRepository<FinalExamQuestion,UUID>{List<FinalExamQuestion> findAllByExamIdOrderByPosition(UUID examId);void deleteAllByExamId(UUID examId);}
