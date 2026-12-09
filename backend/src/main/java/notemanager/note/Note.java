package notemanager.note;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notes")
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Lob
    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(nullable = false)
    private Instant updatedAt;

    // Null only for notes created before accounts existed.
    @Column(name = "owner_id")
    private Long ownerId;

    protected Note() {}
    Note(long ownerId) { this.ownerId = ownerId; }

    void edit(NoteRequest request) {
        title = request.title().strip();
        content = request.content();
        updatedAt = Instant.now();
    }

    public Long getId() { 
        return id; 
    }

    public String getTitle() { 
        return title; 
    }

    public String getContent() { 
        return content; 
    }
    
    public Instant getUpdatedAt() { 
        return updatedAt; 
    }
}

