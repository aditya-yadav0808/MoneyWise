package in.MoneyManager.web;

import in.MoneyManager.model.*;
import in.MoneyManager.repo.Db;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import static in.MoneyManager.web.Accounts.error;

/** Transactions, budgets, goals and recurring schedules. Keys are built from the token's user, never the request. */
@RestController
@RequestMapping("/api")
public class RecordController {
    private final Db db;
    private final Accounts accounts;

    public RecordController(Db db, Accounts accounts) {
        this.db = db;
        this.accounts = accounts;
    }

    // ---- transactions ----
    @PostMapping("/transactions")
    public void addTx(@Valid @RequestBody Dto.Tx body) {
        var u = accounts.member();
        boolean recurring = body.recurringId() != null && body.dueDate() != null;
        // A deterministic id means one recurring occurrence can only be recorded once.
        String id = recurring ? "tx_" + body.recurringId() + "_" + body.dueDate() : newId(body.id(), "tx");
        var t = fill(own(new TxItem(), u, "TX#", id), u, body);
        t.setCreatedAt(Instant.now().toString());
        if (recurring) {
            t.setRecurringId(body.recurringId());
            t.setDueDate(body.dueDate());
        }
        if (!db.create(TxItem.class, t)) throw error(HttpStatus.CONFLICT, "This transaction is already recorded.");
    }

    @PutMapping("/transactions/{id}")
    public void updateTx(@PathVariable String id, @Valid @RequestBody Dto.Tx body) {
        var u = accounts.member();
        db.put(TxItem.class, fill(existing(TxItem.class, u, "TX#", id), u, body));
    }

    @DeleteMapping("/transactions/{id}")
    public void deleteTx(@PathVariable String id) {
        db.delete("USER#" + accounts.member().getId(), "TX#" + id);
    }

    private TxItem fill(TxItem t, UserItem u, Dto.Tx b) {
        if (LocalDate.parse(b.date()).isAfter(LocalDate.now(ZoneId.of("Asia/Kolkata")))) {
            throw error(HttpStatus.BAD_REQUEST, "Date cannot be in the future.");
        }
        checkCategory(u, b.categoryId(), b.type());
        t.setType(b.type());
        t.setAmount(b.amount());
        t.setCategoryId(b.categoryId());
        t.setDate(b.date());
        t.setPaymentMethod(b.paymentMethod());
        t.setDescription(b.description().trim());
        t.setNotes(b.notes());
        return t;
    }

    // ---- budgets ----
    @PostMapping("/budgets")
    public void addBudget(@Valid @RequestBody Dto.Budget body) {
        var u = accounts.member();
        saveBudget(u, own(new BudgetItem(), u, "BUD#", newId(body.id(), "bud")), body);
    }

    @PutMapping("/budgets/{id}")
    public void updateBudget(@PathVariable String id, @Valid @RequestBody Dto.Budget body) {
        var u = accounts.member();
        saveBudget(u, existing(BudgetItem.class, u, "BUD#", id), body);
    }

    @DeleteMapping("/budgets/{id}")
    public void deleteBudget(@PathVariable String id) {
        db.delete("USER#" + accounts.member().getId(), "BUD#" + id);
    }

    private void saveBudget(UserItem u, BudgetItem item, Dto.Budget b) {
        String category = b.categoryId() == null || b.categoryId().isBlank() ? null : b.categoryId();
        if (category != null) checkCategory(u, category, "expense");
        boolean duplicate = db.list(BudgetItem.class, "USER#" + u.getId(), "BUD#").stream().anyMatch(x ->
                !x.getId().equals(item.getId()) && x.getMonth().equals(b.month()) && Objects.equals(x.getCategoryId(), category));
        if (duplicate) throw error(HttpStatus.CONFLICT, "A budget for this category already exists this month.");
        item.setMonth(b.month());
        item.setCategoryId(category);
        item.setLimit(b.limit());
        db.put(BudgetItem.class, item);
    }

    // ---- savings goals ----
    @PostMapping("/savings-goals")
    public void addGoal(@Valid @RequestBody Dto.Goal body) {
        var u = accounts.member();
        saveGoal(own(new GoalItem(), u, "GOAL#", newId(body.id(), "goal")), body);
    }

    @PutMapping("/savings-goals/{id}")
    public void updateGoal(@PathVariable String id, @Valid @RequestBody Dto.Goal body) {
        saveGoal(existing(GoalItem.class, accounts.member(), "GOAL#", id), body);
    }

    @DeleteMapping("/savings-goals/{id}")
    public void deleteGoal(@PathVariable String id) {
        db.delete("USER#" + accounts.member().getId(), "GOAL#" + id);
    }

    private void saveGoal(GoalItem g, Dto.Goal b) {
        g.setName(b.name().trim());
        g.setTarget(b.target());
        g.setSaved(b.saved());
        g.setDeadline(b.deadline());
        db.put(GoalItem.class, g);
    }

    // ---- recurring ----
    @PostMapping("/recurring-transactions")
    public void addRecurring(@Valid @RequestBody Dto.Recurring body) {
        var u = accounts.member();
        saveRecurring(u, own(new RecurringItem(), u, "REC#", newId(body.id(), "rec")), body);
    }

    @PutMapping("/recurring-transactions/{id}")
    public void updateRecurring(@PathVariable String id, @Valid @RequestBody Dto.Recurring body) {
        var u = accounts.member();
        saveRecurring(u, existing(RecurringItem.class, u, "REC#", id), body);
    }

    @DeleteMapping("/recurring-transactions/{id}")
    public void deleteRecurring(@PathVariable String id) {
        db.delete("USER#" + accounts.member().getId(), "REC#" + id);
    }

    private void saveRecurring(UserItem u, RecurringItem r, Dto.Recurring b) {
        checkCategory(u, b.categoryId(), b.type());
        r.setType(b.type());
        r.setAmount(b.amount());
        r.setCategoryId(b.categoryId());
        r.setFrequency(b.frequency());
        r.setStartDate(b.startDate());
        r.setEndDate(b.endDate() == null ? "" : b.endDate());
        r.setStatus(b.status() == null ? "active" : b.status());
        r.setPaymentMethod(b.paymentMethod());
        r.setDescription(b.description().trim());
        db.put(RecurringItem.class, r);
    }

    // ---- helpers ----
    private void checkCategory(UserItem u, String id, String type) {
        var category = db.get(CategoryItem.class, "GLOBAL", "CAT#" + id)
                .or(() -> db.get(CategoryItem.class, "USER#" + u.getId(), "CAT#" + id))
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Unknown category."));
        if (!category.getType().equals(type)) throw error(HttpStatus.BAD_REQUEST, "Category does not match the type.");
    }

    static String newId(String requested, String prefix) {
        return requested != null ? requested : prefix + "_" + UUID.randomUUID();
    }

    private static <T extends Item> T own(T item, UserItem u, String prefix, String id) {
        item.setPk("USER#" + u.getId());
        item.setSk(prefix + id);
        item.setId(id);
        item.setUserId(u.getId());
        return item;
    }

    private <T extends Item> T existing(Class<T> type, UserItem u, String prefix, String id) {
        return db.get(type, "USER#" + u.getId(), prefix + id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Record not found."));
    }
}
