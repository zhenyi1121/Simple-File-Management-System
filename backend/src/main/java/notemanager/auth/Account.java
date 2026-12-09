package notemanager.auth;

import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "accounts")
class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, unique = true, length = 40)
    String username;
    @Column(length = 40)
    String displayUsername;
    @Column(nullable = false)
    String passwordHash;

    protected Account() {}
    Account(String username, String passwordHash) {
        this.username = username.toLowerCase(Locale.ROOT);
        this.displayUsername = username;
        this.passwordHash = passwordHash;
    }
}
