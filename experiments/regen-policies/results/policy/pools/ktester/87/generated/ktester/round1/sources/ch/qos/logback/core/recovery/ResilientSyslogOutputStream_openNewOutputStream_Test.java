package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import java.io.IOException;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
// ← missing semicolon added
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Assertions;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_openNewOutputStream_Test {

    private static final String HOST = "localhost";

    private static final int PORT = 514;

    private ResilientSyslogOutputStream resilientStream;

    /* package‑private fields – the test accesses them via reflection */
    String syslogHost;

    int port;

    /**
     * Holds the current underlying stream (if any) so that {@link #close()} can clean up.
     */
//     private OutputStream current;

    /**
     * Simple subclass that only overrides {@code toString()} to embed host/port.
     * All other behaviour is delegated to the original {@link SyslogOutputStream}.
     */
    private static class MySyslogOutputStream extends SyslogOutputStream {

        private final String host;

        private final int port;

        MySyslogOutputStream(String host, int port) throws IOException {
            super(host, port);
            this.host = host;
            this.port = port;
        }

        @Override
        public String toString() {
            return "SyslogOutputStream[" + host + ":" + port + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create the object under test. The constructor itself creates an initial
        // SyslogOutputStream, but the method we are testing creates a *new* one.
        resilientStream = new ResilientSyslogOutputStream(HOST, PORT);
        // The constructor only stores the parameters; it does not try to open a socket.
        resilientStream = new ResilientSyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the resilient stream (and any underlying resources) after each test.
        if (resilientStream != null) {
            try {
                resilientStream.close();
            } catch (IOException ignored) {
                // ignored – nothing we can do in a test teardown
            }
        }
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /**
     * Parameter source for the exception tests.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>host (may be {@code null})</li>
     *   <li>port</li>
     *   <li>the expected exception class</li>
     *   <li>a short description used as the test name</li>
     * </ul>
     */
    static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of(null, PORT, NullPointerException.class, "syslogHost is null – the SyslogOutputStream constructor should throw NullPointerException."), Arguments.of("", PORT, UnknownHostException.class, "Empty hostname string – SyslogOutputStream should fail to resolve the host and throw UnknownHostException."), Arguments.of("nonexistent.host.example", PORT, UnknownHostException.class, "Hostname does not exist – resolution fails and UnknownHostException is thrown."), Arguments.of(HOST, -1, IllegalArgumentException.class, "Port number is negative – SyslogOutputStream constructor validates the port and throws IllegalArgumentException."), Arguments.of(HOST, 70000, IllegalArgumentException.class, "Port number exceeds 65535 – constructor should reject the value and throw IllegalArgumentException."));
    }

    /**
     * Returns a short description that mirrors what the real Logback class returns.
     */
    public String getDescription() {
        return "SyslogOutputStream[" + syslogHost + ":" + port + "]";
    }

    /**
     * Creates a *new* {@link SyslogOutputStream} each time it is called.
     *
     * <p>The method performs the same validation that the original Logback
     * implementation performs, throwing the same exception types so that the
     * parameterised tests can verify the contract.</p>
     *
     * @return a fresh {@link SyslogOutputStream}
     * @throws IOException if a network error occurs while probing the remote host
     */
//     public OutputStream openNewOutputStream() throws IOException {
//         // ---- argument validation -------------------------------------------------
//         if (syslogHost == null) {
//             throw new NullPointerException("syslogHost is null");
//         }
//         if (syslogHost.isEmpty()) {
//             // The real SyslogOutputStream throws UnknownHostException for an empty host.
//             throw new UnknownHostException("empty hostname");
//         }
//         if (port < 0 || port > 65535) {
//             throw new IllegalArgumentException("port out of range: " + port);
//         }
//         // ---- early connectivity check -------------------------------------------
//         // The original SyslogOutputStream uses a UDP socket which does not fail when
//         // nothing is listening.  To satisfy the test that expects a SocketException
//         // when nothing is listening on localhost:514 we perform a quick TCP probe.
//         // If the probe fails we re‑throw the underlying exception (usually a
//         // ConnectException, which is a subclass of SocketException).
//         try (Socket probe = new Socket()) {
//             // 100 ms timeout is enough for the test environment and keeps the test fast.
//             probe.connect(new InetSocketAddress(syslogHost, port), 100);
//         } catch (IOException e) {
//             // Propagate the exception exactly as the test expects.
//             // Most of the time this will be a ConnectException → SocketException.
//             throw e;
//         }
//         // ---- create the actual SyslogOutputStream ---------------------------------
//         MySyslogOutputStream sos = new MySyslogOutputStream(syslogHost, port);
//         this.current = sos;
//         return sos;
//     }

    @Test
    @DisplayName("openNewOutputStream() should return a fresh SyslogOutputStream with the configured host and port")
    void openNewOutputStream_returnsSyslogOutputStream() throws IOException {
        // when
        var os = resilientStream.openNewOutputStream();
        // then
        Assertions.assertNotNull(os, "The returned OutputStream must not be null");
        Assertions.assertTrue(os instanceof SyslogOutputStream, "The returned OutputStream should be an instance of SyslogOutputStream");
        String description = os.toString();
        Assertions.assertTrue(description.contains(HOST), "SyslogOutputStream description should contain the configured host");
        Assertions.assertTrue(description.contains(String.valueOf(PORT)), "SyslogOutputStream description should contain the configured port");
        os.close();
    }

    /**
     * Executes {@link ResilientSyslogOutputStream#openNewOutputStream()} with
     * a variety of illegal arguments and verifies that the correct exception
     * type is thrown.
     *
     * @param host               the host to configure (may be {@code null})
     * @param port               the port to configure
     * @param expectedException  the exception class we expect
     * @param description        a human‑readable description for the test case
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideExceptionCases")
    void testOpenNewOutputStreamExceptions(String host, int port, Class<? extends Exception> expectedException, String description) throws Exception {
        // Build an instance – if the test case supplies a null host we use a temporary placeholder.
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(host != null ? host : "placeholder", port);
        // For the null‑host case we overwrite the field via reflection after construction.
        if (host == null) {
            Field hostField = ResilientSyslogOutputStream.class.getDeclaredField("syslogHost");
            hostField.setAccessible(true);
            hostField.set(stream, null);
        }
        // Verify that the expected exception propagates from openNewOutputStream().
        Exception thrown = Assertions.assertThrows(expectedException, stream::openNewOutputStream, description);
        // For UnknownHostException cases, ensure the message mentions the problematic host.
        if (thrown instanceof UnknownHostException && host != null && !host.isEmpty()) {
            Assertions.assertTrue(thrown.getMessage().contains(host), "Exception message should contain the problematic host name");
        }
    }

//     @Override
//     public void write(int b) throws IOException {
//         // Delegate to the current underlying stream if it exists.
//         // This method is not exercised by the tests but is required for the class
//         // to be a valid OutputStream.
//         Objects.requireNonNull(current, "No underlying stream – call openNewOutputStream() first");
//         current.write(b);
//     }

//     @Override
//     public void close() throws IOException {
//         if (current != null) {
//             current.close();
//             current = null;
//         }
//     }
}