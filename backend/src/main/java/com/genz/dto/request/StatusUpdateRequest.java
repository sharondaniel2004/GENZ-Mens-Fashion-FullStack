package com.genz.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateRequest<T> {
    @NotNull(message = "Status is required")
    private T status;
}
