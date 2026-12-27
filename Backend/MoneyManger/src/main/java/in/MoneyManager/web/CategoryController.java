package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static in.MoneyManager.web.Accounts.error;

/** Admins manage global categories; users manage their own. */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final Db db;
    private final Accounts accounts;

    public CategoryController(Db db, Accounts accounts) {
        this.db = db;
        this.accounts = accounts;
    }

    @PostMapping
    public void add(@Valid @RequestBody Dto.Category body) {
        var u = accounts.current();
        boolean global = "admin".equals(u.getRole());
        var c = new CategoryItem();
        c.setId(RecordController.newId(body.id(), "cat"));
        c.setPk(global ? "GLOBAL" : "USER#" + u.getId());
        c.setSk("CAT#" + c.getId());
        c.setUserId(global ? null : u.getId());
        c.setGlobal(global);
        c.setType(body.type());
        fill(c, body);
        if (!db.create(CategoryItem.class, c)) throw error(HttpStatus.CONFLICT, "Category already exists.");
        if (global) accounts.audit(u, "GLOBAL_CATEGORY_CREATED", c.getId(), c.getName());
    }

    @PutMapping("/{id}")
    public void update(@PathVariable String id, @Valid @RequestBody Dto.Category body) {
        var u = accounts.current();
        var c = find(u, id);
        fill(c, body);   // type is fixed once created
        db.put(CategoryItem.class, c);
        if (c.getGlobal()) accounts.audit(u, "GLOBAL_CATEGORY_UPDATED", id, c.getName());
    }

    /** Users only. Moves records to category "to", then drops the category and its budgets. */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id, @RequestParam(required = false) String to) {
        var u = accounts.member();
        var category = find(u, id);
        String pk = "USER#" + u.getId();
        var transactions = db.list(TxItem.class, pk, "TX#").stream().filter(t -> id.equals(t.getCategoryId())).toList();
        var schedules = db.list(RecurringItem.class, pk, "REC#").stream().filter(r -> id.equals(r.getCategoryId())).toList();

        if (!transactions.isEmpty() || !schedules.isEmpty()) {
            boolean valid = to != null && !to.equals(id)
                    && db.get(CategoryItem.class, "GLOBAL", "CAT#" + to)
                         .or(() -> db.get(CategoryItem.class, pk, "CAT#" + to))
                         .filter(c -> c.getType().equals(category.getType())).isPresent();
            if (!valid) throw error(HttpStatus.BAD_REQUEST, "Choose a replacement category of the same type.");
        }
        transactions.forEach(t -> { t.setCategoryId(to); db.put(TxItem.class, t); });
        schedules.forEach(r -> { r.setCategoryId(to); db.put(RecurringItem.class, r); });
        db.list(BudgetItem.class, pk, "BUD#").stream().filter(b -> id.equals(b.getCategoryId()))
                .forEach(b -> db.delete(pk, b.getSk()));
        db.delete(pk, "CAT#" + id);
    }

    private CategoryItem find(UserItem u, String id) {
        String pk = "admin".equals(u.getRole()) ? "GLOBAL" : "USER#" + u.getId();
        return db.get(CategoryItem.class, pk, "CAT#" + id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Category not found."));
    }

    private static void fill(CategoryItem c, Dto.Category b) {
        c.setName(b.name().trim());
        c.setIcon(b.icon());
        c.setColor(b.color());
        c.setActive(b.active() == null || b.active());
    }
}
