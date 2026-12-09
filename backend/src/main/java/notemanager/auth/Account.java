package notemanager.auth;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, unique = true, length = 40)
    String username;
    @Column(nullable = false)
    String passwordHash;

    protected Account() {}
    Account(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }
}
