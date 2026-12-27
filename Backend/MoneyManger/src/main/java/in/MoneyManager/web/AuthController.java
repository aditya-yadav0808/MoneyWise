package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.UUID;
import static in.MoneyManager.web.Accounts.error;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final Db db;
    private final Accounts accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;
    private final long hours;

    public AuthController(Db db, Accounts accounts, PasswordEncoder passwords, JwtEncoder jwt,
                          @Value("${app.jwt.hours}") long hours) {
        this.db = db;
        this.accounts = accounts;
        this.passwords = passwords;
        this.jwt = jwt;
        this.hours = hours;
    }

    @PostMapping("/auth/register")
    public Dto.Auth register(@Valid @RequestBody Dto.Register body) {
        var config = accounts.config();
        if (!config.getAllowRegistration()) throw error(HttpStatus.FORBIDDEN, "Registration is currently disabled.");
        var u = new UserItem();
        u.setId("u_" + UUID.randomUUID());
        u.setUserId(u.getId());
        u.setPk("USER#" + u.getId());
        u.setSk("PROFILE");
        u.setName(body.name().trim());
        u.setEmail(body.email().trim().toLowerCase());
        u.setPasswordHash(passwords.encode(body.password()));
        u.setRole("user");
        u.setStatus("active");
        u.setCreatedAt(Instant.now().toString());
        u.setLastLogin(u.getCreatedAt());
        var prefs = new Prefs();
        prefs.setCurrency(config.getDefaultCurrency());
        u.setPrefs(prefs);
        if (!db.saveUserWithEmail(u, null)) throw error(HttpStatus.CONFLICT, "An account with this email already exists.");
        return token(u);
    }

    @PostMapping("/auth/login")
    public Dto.Auth login(@Valid @RequestBody Dto.Login body) {
        var u = db.get(EmailLock.class, "EMAIL#" + body.email().trim().toLowerCase(), "LOCK")
                .flatMap(l -> db.get(UserItem.class, "USER#" + l.getUserId(), "PROFILE"))
                .filter(x -> passwords.matches(body.password(), x.getPasswordHash()))
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        if (!"active".equals(u.getStatus())) {
            throw error(HttpStatus.FORBIDDEN, "This account has been deactivated. Contact an administrator.");
        }
        u.setLastLogin(Instant.now().toString());
        db.put(UserItem.class, u);
        return token(u);
    }

    @PostMapping("/me/password")
    public void changePassword(@Valid @RequestBody Dto.PasswordChange body) {
        var u = accounts.current();
        if (!passwords.matches(body.current(), u.getPasswordHash())) {
            throw error(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        u.setPasswordHash(passwords.encode(body.next()));
        db.put(UserItem.class, u);
    }

    private Dto.Auth token(UserItem u) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(u.getId()).issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(hours))).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var value = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Dto.Auth(value, Dto.UserView.of(u));
    }
}
