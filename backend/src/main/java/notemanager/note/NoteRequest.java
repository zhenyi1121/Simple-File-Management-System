package notemanager.note;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(
    @NotBlank @Size(max = 160) String title,
    @NotBlank @Size(max = 50000) String content
) {}
