package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.UUID;

/** Current user, roles, app config and audit log. */
@Component
public class Accounts {
    private final Db db;

    public Accounts(Db db) { this.db = db; }

    static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    /** Read from the database on every request, so deactivation and role changes apply immediately. */
    UserItem current() {
        String id = SecurityContextHolder.getContext().getAuthentication().getName();
        return db.get(UserItem.class, "USER#" + id, "PROFILE")
                .filter(u -> "active".equals(u.getStatus()))
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }

    UserItem admin() {
        var u = current();
        if (!"admin".equals(u.getRole())) throw error(HttpStatus.FORBIDDEN, "Admin access required.");
        return u;
    }

    /** Financial records belong to the "user" role; admins are read-only. */
    UserItem member() {
        var u = current();
        if (!"user".equals(u.getRole())) throw error(HttpStatus.FORBIDDEN, "Admins cannot edit financial records.");
        return u;
    }

    public ConfigItem config() {
        return db.get(ConfigItem.class, "GLOBAL", "CONFIG").orElseGet(() -> {
            var c = new ConfigItem();
            c.setPk("GLOBAL");
            c.setSk("CONFIG");
            c.setAppName("MoneyWise");
            c.setDefaultCurrency("INR");
            c.setAllowRegistration(true);
            c.setMaintenanceBanner(false);
            c.setSessionTimeoutMin(30);
            return c;
        });
    }

    void audit(UserItem actor, String action, String target, String details) {
        var a = new AuditItem();
        a.setId("aud_" + UUID.randomUUID());
        a.setTimestamp(Instant.now().toString());
        a.setPk("GLOBAL");
        a.setSk("AUDIT#" + a.getTimestamp() + "#" + a.getId());
        a.setAction(action);
        a.setActor(actor.getName());
        a.setActorId(actor.getId());
        a.setTarget(target);
        a.setDetails(details);
        db.put(AuditItem.class, a);
    }
}
