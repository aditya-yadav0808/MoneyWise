package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static in.MoneyManager.web.Accounts.error;

/** Initial load, profile and notification state. */
@RestController
@RequestMapping("/api")
public class DataController {
    private final Db db;
    private final Accounts accounts;

    public DataController(Db db, Accounts accounts) {
        this.db = db;
        this.accounts = accounts;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        var c = accounts.config();
        return Map.of("appName", c.getAppName(), "defaultCurrency", c.getDefaultCurrency(),
                "allowRegistration", c.getAllowRegistration(), "maintenanceBanner", c.getMaintenanceBanner(),
                "sessionTimeoutMin", c.getSessionTimeoutMin());
    }

    /** Everything the signed-in user may see, in the shape the React app already uses. */
    @GetMapping("/bootstrap")
    public Map<String, Object> bootstrap() {
        var me = accounts.current();
        boolean admin = "admin".equals(me.getRole());
        String pk = "USER#" + me.getId();

        var categories = new ArrayList<>(db.list(CategoryItem.class, "GLOBAL", "CAT#"));
        categories.addAll(admin ? db.scan(CategoryItem.class, "CAT#").stream().filter(c -> !c.getGlobal()).toList()
                                : db.list(CategoryItem.class, pk, "CAT#"));

        var out = new HashMap<String, Object>();
        out.put("me", me.getId());
        out.put("users", (admin ? db.scan(UserItem.class, "PROFILE") : List.of(me))
                .stream().map(Dto.UserView::of).toList());
        out.put("transactions", strip(admin ? db.scan(TxItem.class, "TX#") : db.list(TxItem.class, pk, "TX#")));
        out.put("categories", strip(categories));
        out.put("budgets", strip(db.list(BudgetItem.class, pk, "BUD#")));
        out.put("goals", strip(db.list(GoalItem.class, pk, "GOAL#")));
        out.put("recurring", strip(db.list(RecurringItem.class, pk, "REC#")));
        out.put("audit", admin ? strip(db.list(AuditItem.class, "GLOBAL", "AUDIT#").reversed().stream().limit(500).toList())
                               : List.of());
        out.put("notifState", Map.of(me.getId(), Map.of(
                "read", Objects.requireNonNullElse(me.getReadIds(), List.of()),
                "cleared", Objects.requireNonNullElse(me.getClearedIds(), List.of()))));
        out.put("appConfig", config());
        return out;
    }

    private static <T extends Item> List<T> strip(List<T> items) {
        items.forEach(i -> { i.setPk(null); i.setSk(null); });
        return items;
    }

    @PatchMapping("/me")
    public Dto.UserView updateMe(@Valid @RequestBody Dto.Profile body) {
        var u = accounts.current();
        String oldEmail = u.getEmail();
        if (body.name() != null) u.setName(body.name().trim());
        if (body.prefs() != null) u.setPrefs(body.prefs());
        String email = body.email() == null ? oldEmail : body.email().trim().toLowerCase();
        if (!email.equalsIgnoreCase(oldEmail)) {
            u.setEmail(email);
            if (!db.saveUserWithEmail(u, oldEmail)) throw error(HttpStatus.CONFLICT, "Another account already uses this email.");
        } else {
            db.put(UserItem.class, u);
        }
        return Dto.UserView.of(u);
    }

    @PutMapping("/me/notifications")
    public void notifications(@RequestBody Dto.Notif body) {
        var u = accounts.current();
        u.setReadIds(body.read());
        u.setClearedIds(body.cleared());
        db.put(UserItem.class, u);
    }
}
