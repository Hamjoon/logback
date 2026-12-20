import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isJDK7OrHigher_Test {

    /**
     * Holds the original {@code java.version} value so it can be restored after the suite.
     */
    private static String originalJavaVersion;

    /**
     * Custom {@link SecurityManager} that denies access to the {@code java.version}
     * system property.
     */
    static class DenyJavaVersionSM extends SecurityManager {

        @Override
        public void checkPropertyAccess(String key) {
            if ("java.version".equals(key)) {
                throw new SecurityException("Access to java.version denied");
            }
        }

        @Override
        public void checkPermission(Permission perm) {
            // allow everything else
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original system property once for the whole test run.
        originalJavaVersion = System.getProperty("java.version");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the property after each test to avoid side‑effects.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original value for any code that runs after the tests.
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }
    }

    /**
     * Supplies all version‑string / expected‑result pairs required by the
     * specification (except the SecurityException cases, which are tested
     * separately).
     */
    private static Stream<Arguments> provideVersionAndExpected() {
        return Stream.of(Arguments.of("1.4.xx", false), Arguments.of("1.5", false), Arguments.of("1.6.xx", false), Arguments.of("6", false), Arguments.of("5", false), Arguments.of("1.4.2_19", false), Arguments.of("1.7.xx", true), Arguments.of("1.8.xx", true), Arguments.of("9", true), Arguments.of("9.0.1", true), Arguments.of("18.3+xx", true), Arguments.of("21.0.1", true), Arguments.of("11.0.2", true), Arguments.of("17", true), Arguments.of(" 7 ", true), Arguments.of(" 6 ", false), Arguments.of("1.8.0_292-b09", true), Arguments.of("1.6.0_45+20210101", false), Arguments.of("9-ea", true), Arguments.of("java version \"1.8.0_292\"", true), Arguments.of("java version \"1.5.0_22\"", false), Arguments.of("100", true), Arguments.of("99.0.1", true), Arguments.of("7u80", true), Arguments.of("6u45", false), Arguments.of("", false), Arguments.of("bogus", false), Arguments.of("jdk-", false), Arguments.of(null, false));
    }

//     @Test
//     void whenJavaVersionIs1_4_thenIsJDK7OrHigherIsFalse() {
//         System.setProperty("java.version", "1.4.xx");
//         assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.4 should not be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs1_5_thenIsJDK7OrHigherIsFalse() {
//         System.setProperty("java.version", "1.5");
//         assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.5 should not be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs1_6_thenIsJDK7OrHigherIsFalse() {
//         System.setProperty("java.version", "1.6.xx");
//         assertFalse(EnvUtil.isJDK7OrHigher(), "JDK 1.6 should not be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs1_7_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "1.7.xx");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 1.7 should be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs1_8_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "1.8.xx");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 1.8 should be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs9_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "9");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 9 should be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs9_0_1_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "9.0.1");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 9.0.1 should be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs18_3_plus_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "18.3+xx");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 18.3+ should be considered JDK 7 or higher");
//     }

//     @Test
//     void whenJavaVersionIs21_0_1_thenIsJDK7OrHigherIsTrue() {
//         System.setProperty("java.version", "21.0.1");
//         assertTrue(EnvUtil.isJDK7OrHigher(), "JDK 21.0.1 should be considered JDK 7 or higher");
//     }

    /**
     * Test a wide range of version strings, both valid and malformed.
     *
     * @param version  the value to set for {@code java.version}
     * @param expected the expected boolean result of {@code EnvUtil.isJDK7OrHigher()}
     */
//     @ParameterizedTest(name = "[{index}] java.version=''{0}'' → {1}")
//     @MethodSource("provideVersionAndExpected")
//     void testIsJDK7OrHigher_VariousVersions(String version, boolean expected) {
//         // Null is used to simulate the property being absent.
//         if (version == null) {
//             System.clearProperty("java.version");
//         } else {
//             System.setProperty("java.version", version);
//         }
//         assertEquals(expected, EnvUtil.isJDK7OrHigher(), () -> "Unexpected result for java.version = '" + version + "'");
//     }

    /**
     * Simulates a {@link SecurityManager} that denies read access to the
     * {@code java.version} system property. The method is expected to propagate
     * the {@link SecurityException} (or any subclass such as
     * {@link AccessControlException}) without swallowing it.
     */
//     @Test
//     void whenSecurityManagerDeniesAccess_thenIsJDK7OrHigherPropagatesException() {
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new DenyJavaVersionSM());
//         try {
//             assertThrows(SecurityException.class, EnvUtil::isJDK7OrHigher, "Expected a SecurityException when reading java.version is denied");
//         } finally {
//             // Restore the original SecurityManager to avoid affecting other tests.
//             System.setSecurityManager(original);
//         }
//     }
}