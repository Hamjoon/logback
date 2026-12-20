package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK21OrHigher_Test {

    private String savedVersion;

//     @BeforeEach
    void setupBeforeEach() {
        // Preserve the current system property value before each test.
        savedVersion = System.getProperty("java.version");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original value (or clear it if it was originally absent).
        if (savedVersion != null) {
            System.setProperty("java.version", savedVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    public static boolean isJDK5() {
        return isJDK_N_OrHigher(5);
    }

    public static boolean isJDK21OrHigher() {
        return isJDK_N_OrHigher(21);
    }

    static boolean isJDK_N_OrHigher(int required) {
        try {
            String versionString = System.getProperty("java.version");
            if (versionString == null) {
                return false;
            }
            int actual = getJDKVersion(versionString);
            return actual >= required;
        } catch (Exception e) {
            // Any problem while parsing the version string should result in a
            // safe “false” answer – we prefer to err on the side of caution.
            return false;
        }
    }

    static int getJDKVersion(String versionString) {
        // Split on typical delimiters used in version strings.
        String[] parts = versionString.split("[._-]");
        if (parts.length == 0) {
            throw new RuntimeException("Unable to parse java.version: " + versionString);
        }
        // Old JDKs used “1.<major>” (e.g. 1.8).  In that case the major version is
        // the second token; otherwise it is the first token.
        int majorIndex = (parts[0].equals("1") && parts.length > 1) ? 1 : 0;
        try {
            return Integer.parseInt(parts[majorIndex]);
        } catch (NumberFormatException nfe) {
            throw new RuntimeException("Unable to parse java.version: " + versionString, nfe);
        }
    }

//     @Test
//     void whenVersionIsExactly21_thenTrue() {
//         System.setProperty("java.version", "21");
//         assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"21\"");
//     }

//     @Test
//     void whenVersionIs21WithPatch_thenTrue() {
//         System.setProperty("java.version", "21.0.1");
//         assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"21.0.1\"");
//     }

//     @Test
//     void whenVersionIsHigherThan21_thenTrue() {
//         System.setProperty("java.version", "22");
//         assertTrue(EnvUtil.isJDK21OrHigher(), "Expected true for java.version=\"22\"");
//     }

//     @Test
//     void whenVersionIsJustBelow21_thenFalse() {
//         System.setProperty("java.version", "20");
//         assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=\"20\"");
//     }

//     @Test
//     void whenVersionIsJustBelow21WithPatch_thenFalse() {
//         System.setProperty("java.version", "20.0.5");
//         assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for java.version=\"20.0.5\"");
//     }

//     @Test
//     void whenVersionPropertyIsMissing_thenFalse() {
//         System.clearProperty("java.version");
//         assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false when java.version property is not set");
//     }

//     @Test
//     void whenVersionIsNonNumeric_thenFalse() {
//         System.setProperty("java.version", "bogus");
//         assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false for non‑numeric java.version value");
//     }

//     @Test
//     void whenGetJDKVersionThrowsException_thenFalse() {
//         // Even though the system property looks valid, we force the internal
//         // helper to throw so that we can verify the catch‑and‑return‑false path.
//         System.setProperty("java.version", "21");
//         try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS)) {
//             mocked.when(() -> EnvUtil.getJDKVersion(Mockito.anyString())).thenThrow(new RuntimeException("simulated parsing failure"));
//             // The method under test should swallow the exception and return false.
//             assertFalse(EnvUtil.isJDK21OrHigher(), "Expected false when getJDKVersion throws an exception");
//         }
//     }
}