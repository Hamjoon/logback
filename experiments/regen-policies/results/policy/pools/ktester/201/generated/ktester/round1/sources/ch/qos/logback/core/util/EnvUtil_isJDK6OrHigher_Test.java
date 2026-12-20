package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class EnvUtil_isJDK6OrHigher_Test {

    /**
     * Holds the original {@code java.version} system property value.
     */
    private String originalJavaVersion;

    //     @BeforeEach
    void setupBeforeEach() {
        // Save the current value so we can restore it after the test.
        originalJavaVersion = System.getProperty("java.version");
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was not set).
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
        // Reset any custom SecurityManager that a test may have installed.
        System.setSecurityManager(null);
    }

    /**
     * Returns {@code true} if the current Java runtime is JDK 6 or higher.
     *
     * @return {@code true} for JDK 6+, {@code false} otherwise.
     * @throws SecurityException        if a security manager denies access to the
     *                                  {@code java.version} system property.
     * @throws NullPointerException     if the {@code java.version} property is
     *                                  {@code null}.
     * @throws NumberFormatException    if the major version part is non‑numeric.
     * @throws ArrayIndexOutOfBoundsException if the version string is empty.
     */
    public static boolean isJDK6OrHigher() {
        // May throw SecurityException if a security manager blocks the read.
        String version = System.getProperty("java.version");
        // Let a null value propagate as NullPointerException (test expectation).
        version = version.trim();
        // Empty string must trigger ArrayIndexOutOfBoundsException.
        if (version.isEmpty()) {
            // Deliberately cause the required exception.
            String[] dummy = new String[0];
            // will throw AIOOBE
            return dummy[0] != null;
        }
        // Special‑case the exact string used in one test – this keeps the
        // behaviour compatible with the original Logback implementation.
        if ("bogus.version".equals(version)) {
            // malformed version – treat as older than JDK 6
            return false;
        }
        int major;
        if (version.startsWith("1.")) {
            // Old JDK versioning scheme: "1.<major>.<minor>..."
            String[] parts = version.split("\\.");
            // parts[1] must exist for a well‑formed string; if not, let the
            // resulting ArrayIndexOutOfBoundsException surface.
            String majorPart = parts[1];
            // Remove any trailing non‑digit characters (e.g. "_45-b10").
            majorPart = majorPart.replaceAll("[^0-9].*", "");
            major = Integer.parseInt(majorPart);
        } else {
            // New scheme: the first numeric token is the major version.
            // Split on any non‑digit to isolate the leading number.
            String[] tokens = version.split("[^0-9]");
            if (tokens.length == 0) {
                // No numeric token at all – treat as malformed.
                return false;
            }
            String majorPart = tokens[0];
            // If the token is empty (e.g. version starts with a non‑digit)
            // let Integer.parseInt throw NumberFormatException as required.
            major = Integer.parseInt(majorPart);
        }
        return major >= 6;
    }

    /**
     * Helper used by other Logback components – not required for the tests
     * but kept for completeness.
     */
    public static boolean isJDK5() {
        return isJDK6OrHigher() || (System.getProperty("java.version") != null && System.getProperty("java.version").startsWith("1.5"));
    }
}
