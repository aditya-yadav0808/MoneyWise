package in.MoneyManager.web;

import in.MoneyManager.model.*;
import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.*;

/** Request bodies and the JSON views sent to React (no keys or password hashes). */
public final class Dto {
    private Dto() {}

    static final String TYPE = "income|expense";
    static final String DATE = "\\d{4}-\\d{2}-\\d{2}";
    static final String PASSWORD = "(?=.*[A-Za-z])(?=.*\\d).{8,72}";
    static final String ID = "[A-Za-z0-9_-]{3,100}";

    public record Login(@NotBlank String email, @NotBlank String password) {}
    public record Register(@NotBlank @Size(max = 60) String name, @NotBlank @Email String email,
                           @NotNull @Pattern(regexp = PASSWORD, message = "needs 8+ characters with a letter and a number") String password) {}
    public record PasswordChange(@NotBlank String current,
                                 @NotNull @Pattern(regexp = PASSWORD, message = "needs 8+ characters with a letter and a number") String next) {}
    public record Profile(@Size(min = 1, max = 60) String name, @Email String email, Prefs prefs) {}
    public record AdminUser(@Pattern(regexp = "user|admin") String role, @Pattern(regexp = "active|inactive") String status) {}
    public record Tx(@Pattern(regexp = ID) String id, @NotNull @Pattern(regexp = TYPE) String type,
                     @NotNull @Positive BigDecimal amount, @NotBlank String categoryId,
                     @NotNull @Pattern(regexp = DATE) String date, String paymentMethod,
                     @NotBlank @Size(max = 80) String description, @Size(max = 300) String notes,
                     @Pattern(regexp = ID) String recurringId, @Pattern(regexp = DATE) String dueDate) {}
    public record Budget(@Pattern(regexp = ID) String id, @NotNull @Pattern(regexp = "\\d{4}-\\d{2}") String month,
                         String categoryId, @NotNull @Positive BigDecimal limit) {}
    public record Category(@Pattern(regexp = ID) String id, @NotBlank @Size(max = 30) String name,
                           @NotNull @Pattern(regexp = TYPE) String type, String icon, String color, Boolean active) {}
    public record Goal(@Pattern(regexp = ID) String id, @NotBlank @Size(max = 40) String name,
                       @NotNull @Positive BigDecimal target, @NotNull @PositiveOrZero BigDecimal saved,
                       @NotNull @Pattern(regexp = DATE) String deadline) {}
    public record Recurring(@Pattern(regexp = ID) String id, @NotNull @Pattern(regexp = TYPE) String type,
                            @NotNull @Positive BigDecimal amount, @NotBlank String categoryId,
                            @NotNull @Pattern(regexp = "weekly|monthly|yearly") String frequency,
                            @NotNull @Pattern(regexp = DATE) String startDate, String endDate,
                            @Pattern(regexp = "active|paused") String status, String paymentMethod,
                            @NotBlank @Size(max = 60) String description) {}
    public record Config(@NotBlank String appName, @NotBlank String defaultCurrency, @NotNull Boolean allowRegistration,
                         @NotNull Boolean maintenanceBanner, @NotNull @Min(1) Integer sessionTimeoutMin) {}
    public record Notif(List<String> read, List<String> cleared) {}

    public record UserView(String id, String name, String email, String role, String status,
                           String createdAt, String lastLogin, Prefs prefs) {
        static UserView of(UserItem u) {
            return new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getStatus(),
                    u.getCreatedAt(), u.getLastLogin(), u.getPrefs());
        }
    }
    public record Auth(String token, UserView user) {}
}
