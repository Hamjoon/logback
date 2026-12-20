package ch.qos.logback.core.testUtil;

import java.net.InetAddress;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getPathToBash_Test {

    private MockedStatic<EnvUtilForTests> envUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for every test to avoid cross‑test contamination
        envUtilMock = mockStatic(EnvUtilForTests.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference between tests
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    /**
     * Checks whether the current operating system is a Linux variant.
     *
     * @return {@code true} if the {@code os.name} system property contains
     *         the word {@code "linux"} (case‑insensitive), {@code false}
     *         otherwise.
     */
    public static boolean isLinux() {
        String osName = System.getProperty("os.name");
        return osName != null && osName.toLowerCase().contains("linux");
    }

    /**
     * Determines whether the supplied host name is part of the list of
     * hosts that are known to run Cygwin.  The real implementation is not
     * required for the unit tests – the method is mocked, but a sensible
     * default is provided for completeness.
     *
     * @param hostName the host name to test; may be {@code null}
     * @return {@code true} if the host name is recognised as a Cygwin host,
     *         {@code false} otherwise.
     */
    public static boolean isLocalHostNameInList(String hostName) {
        // Default implementation – the test suite replaces this method
        // with a static mock, so the body is never exercised in the tests.
        return false;
    }

    /**
     * Returns the path to the appropriate {@code bash} executable
     * depending on the current environment.
     *
     * <ul>
     *   <li>If the OS is Linux, {@link CoreTestConstants#BASH_PATH_ON_LINUX}
     *       is returned.</li>
     *   <li>Otherwise the local host name is obtained and, if it is in the
     *       allowed list, {@link CoreTestConstants#BASH_PATH_ON_CYGWIN}
     *       is returned.</li>
     *   <li>If neither condition matches, {@code null} is returned.</li>
     * </ul>
     *
     * <p>Any exception thrown by {@code isLinux()} or
     * {@code isLocalHostNameInList(String)} is allowed to propagate, which
     * matches the expectations of the test cases that verify exception
     * handling.</p>
     *
     * @return the path to the bash executable, or {@code null} if no suitable
     *         path can be determined.
     */
    public static String getPathToBash() {
        // 1. Linux – return the Linux constant.
        if (isLinux()) {
            return CoreTestConstants.BASH_PATH_ON_LINUX;
        }
        // 2. Try to obtain the host name; any exception results in {@code null}
        //    which is then passed to the mocked hostname check.
        String hostName;
        try {
            hostName = InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            hostName = null;
        }
        // 3. If the host name is recognised as a Cygwin host, return the Cygwin constant.
        if (isLocalHostNameInList(hostName)) {
            return CoreTestConstants.BASH_PATH_ON_CYGWIN;
        }
        // 4. No matching condition.
        return null;
    }

    @Test
    @DisplayName("Returns Linux bash path when running on Linux")
    void returnsLinuxBashPathWhenLinux() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);
    }

    @Test
    @DisplayName("Returns Cygwin bash path when hostname is in the allowed list")
    void returnsCygwinBashPathWhenHostnameInList() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(true);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result);
    }

    @Test
    @DisplayName("Returns null when neither Linux nor hostname condition matches")
    void returnsNullWhenNoConditionMatches() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertNull(result);
    }

    @Test
    @DisplayName("whenRunningOnLinux_thenReturnLinuxBashPath")
    void whenRunningOnLinux_thenReturnLinuxBashPath() {
        // given: the environment reports Linux; hostname check must be false
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Expected Linux bash path when isLinux() returns true");
    }

    @Test
    @DisplayName("whenRunningOnCygwinHost_thenReturnCygwinBashPath")
    void whenRunningOnCygwinHost_thenReturnCygwinBashPath() {
        // given: not Linux, but hostname matches the allowed list
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(true);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result, "Expected Cygwin bash path when hostname is recognised");
    }

    @Test
    @DisplayName("whenHostIsNotRecognisedAndNotLinux_thenReturnNull")
    void whenHostIsNotRecognisedAndNotLinux_thenReturnNull() {
        // given: both checks are false
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertNull(result, "Expected null when no condition matches");
    }

    @Test
    @DisplayName("whenLinuxCheckThrowsRuntimeException_thenPropagateException")
    void whenLinuxCheckThrowsRuntimeException_thenPropagateException() {
        // given: isLinux() throws a RuntimeException
        envUtilMock.when(EnvUtilForTests::isLinux).thenThrow(new RuntimeException("simulated failure"));
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "RuntimeException from isLinux() should propagate");
        assertEquals("simulated failure", thrown.getMessage());
    }

    @Test
    @DisplayName("whenHostnameCheckThrowsRuntimeException_thenPropagateException")
    void whenHostnameCheckThrowsRuntimeException_thenPropagateException() {
        // given: isLinux() returns false, but hostname check throws
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenThrow(new RuntimeException("hostname check failure"));
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "RuntimeException from isLocalHostNameInList() should propagate");
        assertEquals("hostname check failure", thrown.getMessage());
    }

    @Test
    @DisplayName("whenLinuxCheckThrowsNullPointerException_thenPropagateException")
    void whenLinuxCheckThrowsNullPointerException_thenPropagateException() {
        // given: isLinux() throws NullPointerException
        envUtilMock.when(EnvUtilForTests::isLinux).thenThrow(new NullPointerException("null pointer in isLinux"));
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, EnvUtilForTests::getPathToBash, "NullPointerException from isLinux() should propagate");
        assertEquals("null pointer in isLinux", thrown.getMessage());
    }
}
