package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getPathToBash_Test {

    /**
     * Mocked static context for {@link EnvUtilForTests}.
     */
    private MockedStatic<EnvUtilForTests> envUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Open a new static mock for each test to keep stubbing isolated.
        envUtilMock = Mockito.mockStatic(EnvUtilForTests.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to restore original behaviour.
        if (envUtilMock != null) {
            envUtilMock.close();
        }
    }

    @Test
    void whenRunningOnLinux_thenReturnLinuxBashPath() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
        // other static calls are irrelevant for this branch; they can return defaults.
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(any())).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Expected Linux bash path when the environment is detected as Linux");
        // verify that the hostname check was never evaluated (short‑circuit)
        envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(any()), never());
    }

    @Test
    void whenNotLinuxButHostInList_thenReturnCygwinBashPath() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(true);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result, "Expected Cygwin bash path when not Linux but host name matches the list");
        // ensure isLinux was called once and the host‑list check was called once
        envUtilMock.verify(EnvUtilForTests::isLinux, times(1));
        envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" })), times(1));
    }

    @Test
    void whenNeitherLinuxNorHostInList_thenReturnNull() {
        // given
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(false);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertNull(result, "Expected null when environment is neither Linux nor a known host");
        // verify both static checks were performed once
        envUtilMock.verify(EnvUtilForTests::isLinux, times(1));
        envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" })), times(1));
    }

    @Test
    void whenBothLinuxAndHostInListTrue_thenReturnLinuxBashPath() {
        // given: Linux detection true, hostname list also true
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(true);
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenReturn(// this stub will never be hit
        true);
        // when
        String result = EnvUtilForTests.getPathToBash();
        // then
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result, "Linux check must short‑circuit the hostname logic");
        // verify that isLocalHostNameInList was never invoked
        envUtilMock.verify(() -> EnvUtilForTests.isLocalHostNameInList(any()), never());
    }

    @Test
    void whenIsLinuxThrowsRuntimeException_thenPropagate() {
        // given: make isLinux throw a RuntimeException
        RuntimeException thrown = new RuntimeException("simulated failure");
        envUtilMock.when(EnvUtilForTests::isLinux).thenThrow(thrown);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "The RuntimeException from isLinux should be propagated");
        assertSame(thrown, ex, "The same exception instance should be propagated");
    }

    @Test
    void whenIsLocalHostNameInListThrowsRuntimeException_thenPropagate() {
        // given: isLinux returns false, hostname check throws
        envUtilMock.when(EnvUtilForTests::isLinux).thenReturn(false);
        RuntimeException thrown = new RuntimeException("hostname resolution failed");
        envUtilMock.when(() -> EnvUtilForTests.isLocalHostNameInList(eq(new String[] { "hetz", "het" }))).thenThrow(thrown);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, EnvUtilForTests::getPathToBash, "Exception from isLocalHostNameInList should be propagated");
        assertSame(thrown, ex, "The same exception instance should be propagated");
    }
}
