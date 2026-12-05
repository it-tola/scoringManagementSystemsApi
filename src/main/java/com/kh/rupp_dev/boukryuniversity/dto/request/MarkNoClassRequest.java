package com.kh.rupp_dev.boukryuniversity.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MarkNoClassRequest {
    @NotBlank(message = "A cancellation reason is required")
    @Size(max = 500, message = "Reason must be 500 characters or fewer")
    private String reason;
}
