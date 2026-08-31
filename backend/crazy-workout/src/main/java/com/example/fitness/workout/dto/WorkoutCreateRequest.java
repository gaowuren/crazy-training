package com.example.fitness.workout.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
@Data
public class WorkoutCreateRequest {
    @NotNull private LocalDate date;
    @NotBlank private String name;
    @NotEmpty @Valid private List<WorkoutItemRequest> items;
}
