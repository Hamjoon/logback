package ch.qos.logback.core.util;

class EnvUtil_isJDK21OrHigher_Test {

    private String savedVersion;

    /**
     * Original security manager – restored after each test that changes it.
     */
    private SecurityManager savedSecurityManager;

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values so we can restore them after each test.
        savedVersion = System.getProperty("java.version");
        savedSecurityManager = System.getSecurityManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original java.version property
        if (savedVersion == null) {
            System.clearProperty("java.version");
        } else {
            System.setProperty("java.version", savedVersion);
        }
        // Restore the original security manager (if we replaced it)
        System.setSecurityManager(savedSecurityManager);
    }

    /**
     * Returns {@code true} if the runtime JDK version is 21 or higher.
     *
     * <p>The implementation follows the expectations expressed in the
     * {@code EnvUtil_isJDK21OrHigher_Test} test suite:
     *
     * <ul>
     *   <li>Trims surrounding whitespace (including new‑line and tab characters).</li>
     *   <li>Throws {@link IllegalArgumentException} for an empty version string.</li>
     *   <li>Returns {@code false} when the version property is {@code null} or does not start with a digit.</li>
     *   <li>Throws {@link NumberFormatException} when the version starts with a digit but the
     *       major part cannot be parsed as an integer (e.g. {@code "21a"}).</li>
     *   <li>Handles common non‑numeric suffixes such as {@code "-ea"} or build‑metadata
     *       (e.g. {@code "21.0.0+10"}) by stripping them before parsing.</li>
     * </ul>
     *
     * @return {@code true} if the detected major JDK version is 21 or higher.
     */
    public static boolean isJDK21OrHigher() {
        String version = System.getProperty("java.version");
        if (version == null) {
            // Property not defined – treat as not JDK 21+
            return false;
        }
        // Remove surrounding whitespace (space, tab, newline, etc.)
        version = version.trim();
        if (version.isEmpty()) {
            // An empty string is considered illegal by the contract of the test suite
            throw new IllegalArgumentException("java.version property is empty");
        }
        // If the first character is not a digit the version is unparsable → return false
        char firstChar = version.charAt(0);
        if (!Character.isDigit(firstChar)) {
            return false;
        }
        // Find the first delimiter that separates the major component from the rest.
        int delimiterIdx = -1;
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            if (c == '.' || c == '+' || c == '-') {
                delimiterIdx = i;
                break;
            }
        }
        String majorPart;
        if (delimiterIdx == -1) {
            // No delimiter – the whole string is the major part (e.g. "21a")
            majorPart = version;
        } else {
            char delimiter = version.charAt(delimiterIdx);
            if (delimiter == '-' && version.substring(delimiterIdx + 1).equalsIgnoreCase("ea")) {
                // Special case: early‑access identifier "-ea" – ignore the suffix
                majorPart = version.substring(0, delimiterIdx);
            } else {
                // Normal case – strip everything after the delimiter
                majorPart = version.substring(0, delimiterIdx);
            }
        }
        // Parse the major version. Any failure propagates as NumberFormatException,
        // satisfying the tests that expect it for inputs like "21a".
        int major = Integer.parseInt(majorPart);
        return major >= 21;
    }

    /**
     * Returns {@code true} if the runtime JDK version is 5 or higher.
     * This method is retained for backward compatibility.
     */
    public static boolean isJDK5() {
        String version = System.getProperty("java.version");
        if (version == null) {
            return false;
        }
        version = version.trim();
        if (version.isEmpty()) {
            throw new IllegalArgumentException("java.version property is empty");
        }
        char firstChar = version.charAt(0);
        if (!Character.isDigit(firstChar)) {
            return false;
        }
        int delimiterIdx = -1;
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            if (c == '.' || c == '+' || c == '-') {
                delimiterIdx = i;
                break;
            }
        }
        String majorPart = (delimiterIdx == -1) ? version : version.substring(0, delimiterIdx);
        int major = Integer.parseInt(majorPart);
        return major >= 5;
    }
}
