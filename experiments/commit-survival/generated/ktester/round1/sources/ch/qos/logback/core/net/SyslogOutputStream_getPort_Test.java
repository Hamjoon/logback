package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.UncheckedIOException;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_getPort_Test {

    private static final String HOST = "127.0.0.1";

    // typical syslog port
    private static final int EXPECTED_PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // The default instance is created for the simple test below.
        syslogOutputStream = new SyslogOutputStream(HOST, 514);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream (and its underlying socket) is closed after each test.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    private static Stream<Arguments> provideBasicPortCases() {
        return Stream.of(// standard syslog port
        Arguments.of(514, 514), // unspecified port (edge case)
        Arguments.of(0, 0), // maximum valid port number
        Arguments.of(65535, 65535), // negative port – no validation performed
        Arguments.of(-1, -1), // extreme positive value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideAdditionalPortCases() {
        return Stream.of(// lowest positive port
        Arguments.of(1, 1), // just below privileged range
        Arguments.of(1023, 1023), // first non‑privileged port
        Arguments.of(1024, 1024), // just below maximum
        Arguments.of(65534, 65534), // extreme negative value
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), // typical arbitrary port
        Arguments.of(12345, 12345));
    }

//     private static Stream<Arguments> provideAfterStateChangeCases() throws Exception {
//         // Helper lambdas for each state‑changing operation.
//         Consumer<SyslogOutputStream> writeAction = s -> {
//             try {
//                 s.write(new byte[] { 0x41 });
//             } catch (IOException e) {
//                 throw new UncheckedIOException(e);
//             }
//         };
//         Consumer<SyslogOutputStream> closeAction = s -> {
//             try {
//                 s.close();
//             } catch (IOException e) {
//                 throw new UncheckedIOException(e);
//             }
//         };
//         Consumer<SyslogOutputStream> flushAction = s -> {
//             try {
//                 s.flush();
//             } catch (IOException e) {
//                 throw new UncheckedIOException(e);
//             }
//         };
//         return Stream.of(// after write
//         Arguments.of(514, 514, writeAction), // after close
//         Arguments.of(0, 0, closeAction), // after flush
//         Arguments.of(8080, 8080, flushAction));
//     }

    @Test
    void getPort_returnsPortProvidedInConstructor() {
        // Given: a SyslogOutputStream constructed with EXPECTED_PORT (set up in @BeforeEach)
        // When:
        int actualPort = syslogOutputStream.getPort();
        // Then:
        assertEquals(EXPECTED_PORT, actualPort, "SyslogOutputStream#getPort() should return the port supplied to the constructor");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Basic] port={0} → expected={1}")
    @MethodSource("provideBasicPortCases")
    void getPort_basicValues(int port, int expected) throws IOException {
        // Create a fresh instance with the supplied port.
        try (SyslogOutputStream stream = new SyslogOutputStream(HOST, port)) {
            assertEquals(expected, stream.getPort(), () -> "Expected getPort() to return the constructor value " + expected);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Additional] port={0} → expected={1}")
    @MethodSource("provideAdditionalPortCases")
    void getPort_additionalValues(int port, int expected) throws IOException {
        try (SyslogOutputStream stream = new SyslogOutputStream(HOST, port)) {
            assertEquals(expected, stream.getPort(), () -> "Expected getPort() to return the constructor value " + expected);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[AfterState] port={0} → expected={1} after {2}")
    @MethodSource("provideAfterStateChangeCases")
    void getPort_afterStateChanges(int port, int expected, Consumer<SyslogOutputStream> stateChange) throws IOException {
        // Create a fresh instance.
        SyslogOutputStream stream = new SyslogOutputStream(HOST, port);
        try {
            // Apply the state‑changing operation (write, close or flush).
            stateChange.accept(stream);
            // Verify that getPort() still returns the original constructor value.
            assertEquals(expected, stream.getPort(), () -> "After state change, getPort() should still return " + expected);
        } finally {
            // Ensure resources are released even if the assertion fails.
            stream.close();
        }
    }
}