package notemanager.note;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findAllByOwnerIdOrderByUpdatedAtDescIdDesc(long ownerId);
    java.util.Optional<Note> findByIdAndOwnerId(long id, long ownerId);
}

