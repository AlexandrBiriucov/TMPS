package fooddelivery.validation;

/** Outcome of the chain: either valid, or the reason the first failing handler gave. */
public record ValidationResult(boolean valid, String reason) {

    public static ValidationResult ok() {
        return new ValidationResult(true, "");
    }

    public static ValidationResult fail(String reason) {
        return new ValidationResult(false, reason);
    }
}
