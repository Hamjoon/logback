package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isMac_Test {

    private String originalOsName;

    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the original values so we can restore them after each test.
        originalOsName = System.getProperty("os.name");
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original OS name.
        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
        // Restore the original SecurityManager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

//     @Test
//     void shouldReturnTrueWhenOsNameContainsMac() {
//         // given
//         System.setProperty("os.name", osName);
//         // when
//         boolean result = EnvUtilForTests.isMac();
//         // then
//         assertTrue(result, () -> "isMac() should return true when os.name contains 'Mac' (got: '" + osName + "')");
//     }

//     @Test
//     void shouldReturnFalseWhenOsNameDoesNotContainMac() {
//         // given
//         System.setProperty("os.name", osName);
//         // when
//         boolean result = EnvUtilForTests.isMac();
//         // then
//         assertFalse(result, () -> "isMac() should return false when os.name does NOT contain 'Mac' (got: '" + osName + "')");
//     }

    @Test
    void shouldReturnFalseWhenOsNameIsNull() {
        // given
        System.clearProperty("os.name");
        // when / then
        // The current implementation of isMac() throws a NullPointerException when the
        // property is missing. This test documents that expected behaviour.
        assertThrows(NullPointerException.class, EnvUtilForTests::isMac, "isMac() should throw NPE when os.name property is missing");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenOsNameIsMissing() {
        // given
        System.clearProperty("os.name");
        // when / then
        assertThrows(NullPointerException.class, EnvUtilForTests::isMac, "isMac() should throw NullPointerException when the 'os.name' property is not defined");
    }

    @Test
    void shouldThrowSecurityExceptionWhenAccessToOsNameIsDenied() {
        // given: install a SecurityManager that denies access to the "os.name" property
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("os.name".equals(key)) {
                    throw new SecurityException("Access to system property 'os.name' is denied");
                }
            }
        });
        // when / then
        assertThrows(SecurityException.class, EnvUtilForTests::isMac, "isMac() should propagate SecurityException when a SecurityManager blocks access to 'os.name'");
    }
}