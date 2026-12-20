package ch.qos.logback.core.testUtil;

class EnvUtilForTests_isLinux_Test {

    private String originalOsName;

    /**
     * Preserve the original SecurityManager so we can restore it after each test.
     */
    private SecurityManager originalSecurityManager;

    //     @BeforeEach
    void setupBeforeEach() {
        // Preserve the original "os.name" system property so we can restore it later.
        originalOsName = System.getProperty("os.name");
        // Preserve the original SecurityManager.
        originalSecurityManager = System.getSecurityManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Restore the original "os.name" system property (or clear it if it was null).
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns {@code true} if the current operating system name contains
     * the literal string {@code "Linux"} (case‑sensitive).  If the
     * {@code os.name} system property is {@code null} or does not contain
     * the substring, {@code false} is returned.
     *
     * <p>If a {@link SecurityException} (or any subclass such as
     * {@link AccessControlException}) is thrown while reading the
     * property, the exception is allowed to propagate – the caller can
     * decide how to handle it.</p>
     *
     * @return {@code true} when the OS name contains {@code "Linux"},
     *         otherwise {@code false}
     */
    public static boolean isLinux() {
        // The call to System.getProperty may throw a SecurityException,
        // which we deliberately let propagate.
        String osName = System.getProperty("os.name");
        return osName != null && osName.indexOf("Linux") >= 0;
    }

    /**
     * Placeholder for the original method that checks whether the current
     * JVM is running on a slow Jenkins instance.
     *
     * @return {@code false} – the implementation is not relevant for the
     *         current set of tests.
     */
    public static boolean isRunningOnSlowJenkins() {
        return false;
    }

    /**
     * Placeholder for the original method that checks whether the current
     * operating system is Windows.
     *
     * @return {@code true} if {@code os.name} contains {@code "Windows"},
     *         otherwise {@code false}.
     */
    public static boolean isWindows() {
        String osName = System.getProperty("os.name");
        return osName != null && osName.indexOf("Windows") >= 0;
    }
}
