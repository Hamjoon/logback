package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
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

    @Test
    @DisplayName("Returns Linux bash path when running on Linux")
    void returnsLinuxBashPathWhenLinux() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
        // the second condition must be false to stay in the first branch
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
