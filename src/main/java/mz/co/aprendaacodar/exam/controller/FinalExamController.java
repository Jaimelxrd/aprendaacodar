package mz.co.aprendaacodar.exam.controller;

import jakarta.validation.Valid;
import mz.co.aprendaacodar.exam.service.FinalExamService;
import mz.co.aprendaacodar.exam.service.FinalExamService.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FinalExamController {
    private final FinalExamService service;
    public FinalExamController(FinalExamService service) { this.service = service; }

    @GetMapping("/teacher/courses/{courseId}/final-exam")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ExamAdminView adminGet(Authentication auth, @PathVariable UUID courseId) {
        return service.admin((UUID) auth.getPrincipal(), courseId, isAdmin(auth));
    }
    @PutMapping("/teacher/courses/{courseId}/final-exam")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ExamAdminView save(Authentication auth, @PathVariable UUID courseId, @Valid @RequestBody ExamInput input) {
        return service.save((UUID) auth.getPrincipal(), courseId, isAdmin(auth), input);
    }
    @GetMapping("/enrollments/{enrollmentId}/final-exam")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentExamView studentGet(Authentication auth, @PathVariable UUID enrollmentId) {
        return service.studentView((UUID) auth.getPrincipal(), enrollmentId);
    }
    @PostMapping("/enrollments/{enrollmentId}/final-exam/attempts")
    @PreAuthorize("hasRole('STUDENT')")
    public AttemptView start(Authentication auth, @PathVariable UUID enrollmentId) {
        return service.start((UUID) auth.getPrincipal(), enrollmentId);
    }
    @PostMapping("/enrollments/{enrollmentId}/final-exam/attempts/{attemptId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public AttemptResult submit(Authentication auth, @PathVariable UUID enrollmentId, @PathVariable UUID attemptId, @Valid @RequestBody SubmitInput input) {
        return service.submit((UUID) auth.getPrincipal(), enrollmentId, attemptId, input);
    }
    @GetMapping("/enrollments/{enrollmentId}/certificate")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public CertificateView certificate(Authentication auth, @PathVariable UUID enrollmentId) {
        return service.certificate((UUID) auth.getPrincipal(), enrollmentId, isAdmin(auth));
    }
    @GetMapping("/public/certificates/{code}")
    public CertificateView verify(@PathVariable String code) { return service.verify(code); }
    private boolean isAdmin(Authentication auth) { return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")); }
}
