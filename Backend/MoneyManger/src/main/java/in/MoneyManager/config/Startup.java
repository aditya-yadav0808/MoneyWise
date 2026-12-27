package in.MoneyManager.config;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.*;

/** Creates the table (local only), default categories and optional demo data. */
@Configuration
public class Startup {
    @Bean
    ApplicationRunner init(Db db, PasswordEncoder passwords,
                           @Value("${app.dynamodb.create-table}") boolean createTable,
                           @Value("${app.seed-demo}") boolean seedDemo) {
        return args -> {
            if (createTable) db.createTableIfMissing();
            categories(db);
            if (!seedDemo) return;
            user(db, passwords, "u_demo", "Aarav Sharma", "user@demo.com", "User@123", "user");
            user(db, passwords, "u_admin", "Priya Nair", "admin@demo.com", "Admin@123", "admin");
            sample(db);
        };
    }

    private void categories(Db db) {
        String[][] rows = {
            {"food", "Food & Dining", "expense", "Utensils", "#f97316"}, {"groc", "Groceries", "expense", "ShoppingCart", "#84cc16"},
            {"trans", "Transport", "expense", "Car", "#0ea5e9"}, {"shop", "Shopping", "expense", "ShoppingBag", "#ec4899"},
            {"ent", "Entertainment", "expense", "Film", "#a855f7"}, {"health", "Health", "expense", "HeartPulse", "#ef4444"},
            {"util", "Utilities", "expense", "Zap", "#eab308"}, {"rent", "Rent", "expense", "Home", "#6366f1"},
            {"edu", "Education", "expense", "GraduationCap", "#14b8a6"}, {"ins", "Insurance", "expense", "Shield", "#64748b"},
            {"oexp", "Other Expense", "expense", "Tag", "#94a3b8"}, {"sal", "Salary", "income", "Briefcase", "#16a34a"},
            {"free", "Freelance", "income", "Laptop", "#0e7490"}, {"inv", "Investments", "income", "TrendingUp", "#7c3aed"},
            {"gift", "Gifts", "income", "Gift", "#db2777"}, {"oinc", "Other Income", "income", "Tag", "#94a3b8"}};
        for (var r : rows) {
            var c = new CategoryItem();
            c.setId("cat_" + r[0]);
            c.setPk("GLOBAL");
            c.setSk("CAT#" + c.getId());
            c.setName(r[1]);
            c.setType(r[2]);
            c.setIcon(r[3]);
            c.setColor(r[4]);
            c.setGlobal(true);
            c.setActive(true);
            db.create(CategoryItem.class, c);   // never overwrites admin edits
        }
    }

    private void user(Db db, PasswordEncoder passwords, String id, String name, String email, String password, String role) {
        var u = new UserItem();
        u.setId(id);
        u.setUserId(id);
        u.setPk("USER#" + id);
        u.setSk("PROFILE");
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwords.encode(password));
        u.setRole(role);
        u.setStatus("active");
        u.setCreatedAt(Instant.now().toString());
        u.setPrefs(new Prefs());
        db.saveUserWithEmail(u, null);   // no-op if already there
    }

    private void sample(Db db) {
        for (int m = 0; m < 6; m++) {
            var month = YearMonth.now().minusMonths(m);
            tx(db, month, 1, "income", 85000, "cat_sal", "Monthly salary");
            tx(db, month, 3, "expense", 22000, "cat_rent", "House rent");
            tx(db, month, 7, "expense", 4200 + m * 150, "cat_groc", "Supermarket run");
            tx(db, month, 12, "expense", 1800 + m * 90, "cat_food", "Restaurant dinner");
            tx(db, month, 18, "expense", 1300 + m * 60, "cat_trans", "Fuel");
        }
    }

    private void tx(Db db, YearMonth month, int day, String type, int amount, String category, String description) {
        var date = month.atDay(day);
        if (date.isAfter(LocalDate.now())) return;
        var t = new TxItem();
        t.setId("tx_demo_" + category + "_" + month);
        t.setPk("USER#u_demo");
        t.setSk("TX#" + t.getId());
        t.setUserId("u_demo");
        t.setType(type);
        t.setAmount(BigDecimal.valueOf(amount));
        t.setCategoryId(category);
        t.setDate(date.toString());
        t.setPaymentMethod("UPI");
        t.setDescription(description);
        t.setNotes("");
        t.setCreatedAt(date + "T10:00:00Z");
        db.create(TxItem.class, t);
    }
}
