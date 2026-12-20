package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetLocalHostName_Test {

    @Mock
    Context // mock Context required by the constructor
    mockContext;

    // the instance under test (will be spied)
    NetworkAddressUtil util;

    // to mock static methods getLocalHostName()
    MockedStatic<NetworkAddressUtil> staticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create the real instance with the mocked Context and then spy it
        util = spy(new NetworkAddressUtil(mockContext));
        // Prepare a MockedStatic for the static method getLocalHostName()
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test
        if (staticMock != null) {
            staticMock.close();
        }
    }

    /**
     * Supplies combinations of static return values and the expected result.
     * Includes a regular hostname, an empty string, and {@code null}.
     */
    private static Stream<Arguments> provideSuccessfulHostnames() {
        return Stream.of(Arguments.of("my-host.example.com", "my-host.example.com"), // empty string is forwarded unchanged
        Arguments.of("", ""), // null is propagated unchanged
        Arguments.of(null, null));
    }

    @Test
    void safelyGetLocalHostName_returnsHostnameWhenNoException() throws Exception {
        // GIVEN
        String expectedHost = "my-host.example.com";
        // Mock the static method to return the expected hostname
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenReturn(expectedHost);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(expectedHost, actual, "Hostname should be returned unchanged");
        // verify that no error was logged
        verify(util, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenExceptionOccurs() throws Exception {
        // GIVEN
        UnknownHostException uhe = new UnknownHostException("cannot resolve");
        // Mock the static method to throw an exception
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(uhe);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When an exception occurs the UNKNOWN_LOCALHOST constant should be returned");
        // Verify that addError was called with the expected message and the thrown exception
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(uhe));
    }

    @Test
    void safelyGetLocalHostName_handlesSocketException() throws Exception {
        // GIVEN
        SocketException se = new SocketException("socket error");
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(se);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "SocketException should also lead to UNKNOWN_LOCALHOST");
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(se));
    }

    @Test
    void safelyGetLocalHostName_handlesSecurityException() throws Exception {
        // GIVEN
        SecurityException secEx = new SecurityException("security manager denied");
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(secEx);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "SecurityException should also lead to UNKNOWN_LOCALHOST");
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(secEx));
    }

    /* -------------------------------------------------------------
     *  Normal and edge‑case successful retrievals (including empty & null)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] static returns \"{0}\" → expected \"{1}\"")
    @MethodSource("provideSuccessfulHostnames")
    void safelyGetLocalHostName_returnsHostnameAccordingToStaticMethod(String staticReturn, String expected) throws Exception {
        // GIVEN – mock the static method to return the supplied value (could be null)
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenReturn(staticReturn);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN – the returned value must match the expectation and no error should be logged
        assertEquals(expected, actual, "safelyGetLocalHostName should forward the static method's result unchanged");
        verify(util, never()).addError(anyString(), any(Throwable.class));
    }

    /* -------------------------------------------------------------
     *  Exception handling – UnknownHostException
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_returnsUnknownWhenUnknownHostExceptionOccurs() throws Exception {
        // GIVEN
        UnknownHostException uhe = new UnknownHostException("cannot resolve");
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(uhe);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When an UnknownHostException occurs the UNKNOWN_LOCALHOST constant should be returned");
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(uhe));
    }

    /* -------------------------------------------------------------
     *  Exception handling – SocketException
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSocketExceptionOccurs() throws Exception {
        // GIVEN
        SocketException se = new SocketException("socket error");
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(se);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When a SocketException occurs the UNKNOWN_LOCALHOST constant should be returned");
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(se));
    }

    /* -------------------------------------------------------------
     *  Exception handling – SecurityException
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSecurityExceptionOccurs() throws Exception {
        // GIVEN
        SecurityException secEx = new SecurityException("security manager denied");
        staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(secEx);
        // WHEN
        String actual = util.safelyGetLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When a SecurityException occurs the UNKNOWN_LOCALHOST constant should be returned");
        verify(util, times(1)).addError(eq("Failed to get local hostname"), eq(secEx));
    }
}
