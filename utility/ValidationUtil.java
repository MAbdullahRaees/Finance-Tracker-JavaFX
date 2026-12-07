package utility;

import java.util.regex.Pattern;

/**
 * Utility class for input validation across the application.
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");

    // Password: min 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[\\d\\s\\-]{7,15}$");

    private ValidationUtil() {}   // utility class – no instantiation

    /** Returns true if the string is null or blank. */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Returns true for a valid email format. */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Returns true for a strong password:
     * at least 8 chars, uppercase, lowercase, digit, special character.
     */
    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    /** Returns true for a valid phone number. */
    public static boolean isValidPhone(String phone) {
        return phone == null || phone.isEmpty() || PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Returns true if the string represents a positive number.
     */
    public static boolean isPositiveDouble(String value) {
        if (isBlank(value)) return false;
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Returns a human-readable password strength string. */
    public static String passwordStrength(String password) {
        if (password == null || password.length() < 6) return "Weak";
        if (isValidPassword(password)) return "Strong";
        if (password.length() >= 8)    return "Medium";
        return "Weak";
    }
}
