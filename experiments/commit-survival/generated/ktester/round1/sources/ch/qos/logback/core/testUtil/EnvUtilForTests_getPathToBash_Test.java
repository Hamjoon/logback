package ch.qos.logback.core.testUtil;

import java.net.InetAddress;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getPathToBash_Test {

    private static Stream<Arguments> linuxDetectionProvider() {
        // only isLinux true – hostname irrelevant
        return Stream.of(Arguments.of(true, false), Arguments.of(true, true));
    }

    private static Stream<Arguments> cygwinDetectionProvider() {
        // list exactly {"hetz","het"} – the boolean indicates whether extra entries exist
        return Stream.of(Arguments.of(false), Arguments.of(true));
    }

    private static Stream<Arguments> fallbackProvider() {
        // normal non‑matching list (not used in the current tests)
        return Stream.of(Arguments.of(false), Arguments.of(true));
    }

    /**
     * Returns the appropriate bash executable path depending on the
     * current environment.
     *
     * @return the bash path for the detected environment or {@code null}
     */
    public static String getPathToBash() {
        // The order matters – Linux detection short‑circuits the hostname check.
        if (isLinux()) {
            return CoreTestConstants.BASH_PATH_ON_LINUX;
        }
        // The list of host names that indicate a Cygwin environment.
        String[] cygwinHosts = new String[] { "hetz", "het" };
        if (isLocalHostNameInList(cygwinHosts)) {
            return CoreTestConstants.BASH_PATH_ON_CYGWIN;
        }
        return null;
    }

    /**
     * Determines whether the current operating system is a Linux variant.
     *
     * @return {@code true} if {@code os.name} contains the word {@code "linux"} (case‑insensitive)
     * @throws UndeclaredThrowableException if a checked exception occurs
     */
    public static boolean isLinux() {
        try {
            String os = System.getProperty("os.name");
            return os != null && os.toLowerCase().contains("linux");
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            // Wrap any checked exception so that the caller sees an
            // UndeclaredThrowableException (as required by the test).
            throw new UndeclaredThrowableException(e);
        }
    }

    /**
     * Checks whether the current host name appears in the supplied list.
     *
     * @param allowedHostNames an array of host names that are considered a match;
     *                         may be {@code null}
     * @return {@code true} if the local host name (case‑insensitive) matches any entry,
     *         {@code false} otherwise
     */
    public static boolean isLocalHostNameInList(String[] allowedHostNames) throws Exception {
        if (allowedHostNames == null) {
            return false;
        }
        try {
            String localHostName = InetAddress.getLocalHost().getHostName();
            for (String candidate : allowedHostNames) {
                if (candidate != null && candidate.equalsIgnoreCase(localHostName)) {
                    return true;
                }
            }
            return false;
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            // Wrap any checked exception so that callers receive an
            // UndeclaredThrowableException (as required by the test suite).
            throw new UndeclaredThrowableException(e);
        }
    }

    @Test
    void whenRunningOnLinux_thenReturnLinuxBashPath() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(true);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);
        }
    }

    @Test
    void whenNotLinuxButHostInList_thenReturnCygwinBashPath() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(false);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(true);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result);
        }
    }

    @Test
    void whenNeitherLinuxNorHostInList_thenReturnNull() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(false);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertNull(result, "Method should return null when no condition matches");
        }
    }

    @ParameterizedTest(name = "{index} => isLinux={0}, hostInList={1}")
    @MethodSource("linuxDetectionProvider")
    void whenLinuxEnvironment_thenReturnLinuxPath(boolean isLinux, Boolean hostInList) {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(isLinux);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(Boolean.TRUE.equals(hostInList));
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Linux detection must return the Linux bash path");
        }
    }

    @ParameterizedTest(name = "{index} => extraEntries={0}")
    @MethodSource("cygwinDetectionProvider")
    void whenNotLinuxButHostInList_thenReturnCygwinPath(boolean extraEntries) {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(false);
            // The presence of extra entries does not affect the outcome for this test.
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(true);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result, "Cygwin detection must return the Cygwin bash path");
        }
    }

    @Test
    void whenHostListIsNull_thenReturnNull() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(false);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(isNull())).thenReturn(false);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(notNull())).thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertNull(result, "Null hostname list must be handled safely and result in null");
        }
    }

    @Test
    void whenIsLocalHostNameInListThrowsRuntimeException_exceptionPropagates() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenReturn(false);
            envMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenThrow(new RuntimeException("simulated failure"));
            RuntimeException thrown = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "RuntimeException from isLocalHostNameInList must propagate");
            assertEquals("simulated failure", thrown.getMessage());
        }
    }

    @Test
    void whenIsLinuxThrowsRuntimeException_exceptionPropagates() {
        try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
            envMock.when(EnvUtilForTests::isLinux).thenThrow(new RuntimeException("isLinux failure"));
            RuntimeException thrown = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "RuntimeException from isLinux must propagate");
            assertEquals("isLinux failure", thrown.getMessage());
        }
    }

//     @Test
//     void whenIsLinuxThrowsCheckedException_exceptionWrappedAndPropagates() {
//         try (MockedStatic<EnvUtilForTests> envMock = mockStatic(EnvUtilForTests.class)) {
//             // Mockito cannot throw a checked exception from a method that doesn't declare it;
//             // it wraps it into UndeclaredThrowableException at runtime.
//             envMock.when(EnvUtilForTests::isLinux).thenThrow(new UnknownHostException("unknown host"));
//             UndeclaredThrowableException thrown = assertThrows(UndeclaredThrowableException.class, EnvUtilForTests::getPathToBash, "Checked exception from isLinux must be wrapped and propagate");
//             assertTrue(thrown.getCause() instanceof UnknownHostException);
//             assertEquals("unknown host", thrown.getCause().getMessage());
//         }
//     }
}