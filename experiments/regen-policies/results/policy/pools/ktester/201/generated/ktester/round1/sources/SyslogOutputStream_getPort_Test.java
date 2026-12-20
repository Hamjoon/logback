package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getPort_Test {

    /**
     * Host used for all tests – localhost is always resolvable.
     */
    private static final String SYSLOG_HOST = "localhost";

    /**
     * Instance under test, created before each test case.
     */
    private SyslogOutputStream syslogOutputStream;

    /**
     * Creates a fresh {@link SyslogOutputStream} for each test case.
     * The constructor may throw {@link UnknownHostException} or {@link SocketException},
     * which are re‑thrown as unchecked exceptions to keep the test signatures clean.
     */
    @BeforeEach
    void setupBeforeEach() {
        try {
            // Use a deterministic port; the actual value does not matter for the getter test.
            syslogOutputStream = new SyslogOutputStream(SYSLOG_HOST, 514);
        } catch (UnknownHostException | SocketException e) {
            throw new RuntimeException("Failed to create SyslogOutputStream for tests", e);
        }
    }

    /**
     * Closes the stream after each test to release the underlying {@link DatagramSocket}.
     */
    @AfterEach
    void teardownAfterEach() {
        try {
            if (syslogOutputStream != null) {
                syslogOutputStream.close();
            }
        } catch (Exception e) {
            // Swallow any exception during cleanup – it should not affect test outcomes.
        }
    }

    /**
     * Supplies the arguments for {@link #testGetPortInitialValues(String, int, int)}.
     *
     * The data mirrors the JSON test case group:
     * <ul>
     *   <li>port 0 – OS‑assigned port</li>
     *   <li>standard syslog port 514</li>
     *   <li>maximum valid port number 65535</li>
     * </ul>
     *
     * @return a stream of arguments (remoteHost, port, expectedPort)
     */
    private static Stream<Arguments> provideGetPortInitialValues() {
        return Stream.of(// {remoteHost='localhost', port=0, expected=0}
        Arguments.of("localhost", 0, 0), // {remoteHost='127.0.0.1', port=514, expected=514}
        Arguments.of("127.0.0.1", 514, 514), // {remoteHost='example.com', port=65535, expected=65535}
        Arguments.of("example.com", 65535, 65535));
    }

    /**
     * Verifies that {@code getPort()} returns the exact port value supplied
     * to the constructor.
     */
    @Test
    void getPort_returnsConstructorPort() {
        // GIVEN – the stream was created in {@link #setupBeforeEach()} with port 514
        // WHEN
        int actualPort = syslogOutputStream.getPort();
        // THEN
        assertEquals(514, actualPort, "The getPort() method should return the port passed to the constructor");
    }

    /**
     * Additional sanity check using a different port value to ensure the getter
     * is not hard‑coded.
     */
    @Test
    void getPort_returnsDifferentPort_whenConstructedWithAnotherValue() {
        // GIVEN
        int customPort = 1514;
        try {
            SyslogOutputStream customStream = new SyslogOutputStream(SYSLOG_HOST, customPort);
            // WHEN
            int actualPort = customStream.getPort();
            // THEN
            assertEquals(customPort, actualPort, "getPort() must reflect the port value supplied at construction time");
            // Cleanup the extra instance
            customStream.close();
        } catch (UnknownHostException | SocketException e) {
            fail("Unexpected exception while constructing SyslogOutputStream: " + e.getMessage());
        }
    }

    /**
     * Parameterized test that iterates over a variety of host/port combinations
     * defined in the JSON test data. It asserts that {@link SyslogOutputStream#getPort()}
     * returns the exact port that was given to the constructor.
     *
     * @param remoteHost the host name passed to the constructor
     * @param port       the port number passed to the constructor
     * @param expected   the expected result of {@code getPort()}
     */
    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1} → expected={2}")
    @MethodSource("provideGetPortInitialValues")
    void testGetPortInitialValues(String remoteHost, int port, int expected) {
        // GIVEN a SyslogOutputStream constructed with the supplied parameters
        SyslogOutputStream stream = assertDoesNotThrow(() -> new SyslogOutputStream(remoteHost, port), "Construction of SyslogOutputStream should not throw for host=" + remoteHost + ", port=" + port);
        try {
            // WHEN the getter is invoked
            int actual = stream.getPort();
            // THEN the returned value must match the expected one from the test data
            assertEquals(expected, actual, () -> String.format("getPort() returned %d but expected %d for host=%s, port=%d", actual, expected, remoteHost, port));
        } finally {
            // Ensure the underlying DatagramSocket is released even if the assertion fails
            try {
                stream.close();
            } catch (Exception ignored) {
            }
        }
    }
}
