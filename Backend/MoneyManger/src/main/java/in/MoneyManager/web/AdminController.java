package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static in.MoneyManager.web.Accounts.error;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final Db db;
    private final Accounts accounts;

    public AdminController(Db db, Accounts accounts) {
        this.db = db;
        this.accounts = accounts;
    }

    @PatchMapping("/users/{id}")
    public void updateUser(@PathVariable String id, @Valid @RequestBody Dto.AdminUser body) {
        var admin = accounts.admin();
        if (admin.getId().equals(id)) throw error(HttpStatus.BAD_REQUEST, "You cannot change your own role or status.");
        var u = db.get(UserItem.class, "USER#" + id, "PROFILE")
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "User not found."));
        if (body.status() != null && !body.status().equals(u.getStatus())) {
            u.setStatus(body.status());
            accounts.audit(admin, "active".equals(body.status()) ? "USER_ACTIVATED" : "USER_DEACTIVATED", id, u.getEmail());
        }
        if (body.role() != null && !body.role().equals(u.getRole())) {
            accounts.audit(admin, "ROLE_CHANGED", id, u.getEmail() + ": " + u.getRole() + " → " + body.role());
            u.setRole(body.role());
        }
        db.put(UserItem.class, u);
    }

    @PutMapping("/config")
    public void updateConfig(@Valid @RequestBody Dto.Config body) {
        var admin = accounts.admin();
        var c = accounts.config();
        c.setAppName(body.appName().trim());
        c.setDefaultCurrency(body.defaultCurrency());
        c.setAllowRegistration(body.allowRegistration());
        c.setMaintenanceBanner(body.maintenanceBanner());
        c.setSessionTimeoutMin(body.sessionTimeoutMin());
        db.put(ConfigItem.class, c);
        accounts.audit(admin, "SETTINGS_UPDATED", "appConfig", "Application settings changed");
    }
}
