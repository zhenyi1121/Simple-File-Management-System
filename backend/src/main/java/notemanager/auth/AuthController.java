package notemanager.auth;

import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record User(long id, String username) implements java.io.Serializable {}
    record Credentials(@NotNull @Pattern(regexp = "[a-zA-Z0-9_]{3,40}") String username,
                       @NotNull @Size(min = 8, max = 128) String password) {}
    private final AccountRepository accounts;

    AuthController(AccountRepository accounts) { this.accounts = accounts; }

    @GetMapping("/me")
    public static User current(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof User user) return user;
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public User signup(@Valid @RequestBody Credentials data, HttpServletRequest request) {
        var account = new Account(data.username(), Passwords.encode(data.password()));
        try {
            accounts.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already in use");
        }
        return startSession(account, request);
    }

    @PostMapping("/login")
    public User login(@Valid @RequestBody Credentials data, HttpServletRequest request) {
        var account = accounts.findByUsername(data.username().toLowerCase(Locale.ROOT))
            .filter(a -> Passwords.matches(data.password(), a.passwordHash))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (account.displayUsername == null) {
            accounts.setInitialDisplayUsername(account.id, data.username());
            account = accounts.findById(account.id).orElseThrow();
        }
        return startSession(account, request);
    }

    private User startSession(Account account, HttpServletRequest request) {
        var previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        var user = new User(account.id, account.displayUsername);
        request.getSession().setAttribute("user", user);
        return user;
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
    }
}
