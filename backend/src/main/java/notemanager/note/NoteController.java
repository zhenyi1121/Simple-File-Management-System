package notemanager.note;

import java.net.URI;
import notemanager.auth.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository notes;

    NoteController(NoteRepository notes) {
        this.notes = notes;
    }

    @GetMapping
    public List<Note> list(HttpServletRequest session) {
        return notes.findAllByOwnerIdOrderByUpdatedAtDescIdDesc(AuthController.current(session).id());
    }

    @GetMapping("/{id}")
    public Note read(@PathVariable long id, HttpServletRequest session) {
        return notes.findByIdAndOwnerId(id, AuthController.current(session).id()).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    @PostMapping
    public ResponseEntity<Note> create(@Valid @RequestBody NoteRequest request, HttpServletRequest session) {
        Note note = new Note(AuthController.current(session).id());
        note.edit(request);
        notes.save(note);
        return ResponseEntity.created(URI.create("/api/notes/" + note.getId())).body(note);
    }

    @PutMapping("/{id}")
    @Transactional
    public Note update(@PathVariable long id, @Valid @RequestBody NoteRequest request, HttpServletRequest session) {
        Note note = read(id, session);
        note.edit(request);
        return note;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable long id, HttpServletRequest session) {
        notes.delete(read(id, session));
    }
}

