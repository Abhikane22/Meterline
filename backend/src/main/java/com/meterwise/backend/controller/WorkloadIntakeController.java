package com.meterwise.backend.controller;
import com.meterwise.backend.service.WorkloadIntakeValidationException;
import com.meterwise.backend.dto.intake.WorkloadIntakeErrorResponse;
import com.meterwise.backend.dto.intake.WorkloadIntakeRequest;
import com.meterwise.backend.dto.intake.WorkloadIntakeResponse;
import com.meterwise.backend.service.WorkloadIntakeException;
import com.meterwise.backend.service.WorkloadInterpreter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workload-intake")
public class WorkloadIntakeController {

    private final WorkloadInterpreter workloadInterpreter;

    public WorkloadIntakeController(WorkloadInterpreter workloadInterpreter) {
        this.workloadInterpreter = workloadInterpreter;
    }

    @PostMapping("/interpret")
    public WorkloadIntakeResponse interpret(
        @Valid @RequestBody WorkloadIntakeRequest request
    ) {
        return workloadInterpreter.interpret(request.description());
    }

    @ExceptionHandler(WorkloadIntakeException.class)
    public ResponseEntity<WorkloadIntakeErrorResponse> handleIntakeFailure(
        WorkloadIntakeException exception
    ) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
            new WorkloadIntakeErrorResponse(
                "AI_INTAKE_UNAVAILABLE",
                "AI interpretation is temporarily unavailable. Continue with manual entry."
            )
        );
    }
    @ExceptionHandler(WorkloadIntakeValidationException.class)
    public ResponseEntity<WorkloadIntakeErrorResponse> handleInvalidIntake(
        WorkloadIntakeValidationException exception
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            new WorkloadIntakeErrorResponse(
                "INVALID_WORKLOAD_DESCRIPTION",
                exception.getMessage()
            )
        );
    }
}
