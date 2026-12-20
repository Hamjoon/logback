package ch.qos.logback.core.recovery;

import java.net.SocketException;
import java.net.UnknownHostException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_getDescription_Test {

    /**
     * Instance used in the individual test methods.
     */
    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    /**
     * Common host value for the tests.
     */
    private static final String HOST = "localhost";

    /**
     * Common port value for the tests.
     */
    private static final int PORT = 514;

    /**
     * Host name supplied by the caller – kept verbatim for the description.
     */
    private final String syslogHost;

    /**
     * Port supplied by the caller – kept verbatim for the description.
     */
    private final int port;

    /**
     * Lazily‑initialised delegate that performs the real I/O.
     */
//     private SyslogOutputStream delegate;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        resilientSyslogOutputStream = new ResilientSyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() {
        resilientSyslogOutputStream = null;
    }

    /**
     * Returns a human‑readable description of this output stream.
     *
     * @return a string in the form {@code "syslog [host:port]"}
     */
    public String getDescription() {
        return "syslog [" + syslogHost + ":" + port + "]";
    }

//     private SyslogOutputStream getDelegate() throws UnknownHostException, SocketException {
//         if (delegate == null) {
//             // This is the first time we need the real SyslogOutputStream.
//             // At this point we allow the original constructor to perform DNS
//             // resolution, propagating any exception to the caller.
//             delegate = new SyslogOutputStream(syslogHost, port);
//         }
//         return delegate;
//     }

    /**
     * Writes a byte array to the underlying syslog socket.
     *
     * @param b   the data to write
     * @throws IOException if an I/O error occurs
     */
//     public void write(byte[] b) throws IOException {
//         try {
//             getDelegate().write(b);
//         } catch (UnknownHostException e) {
//             // Wrap as IOException to keep the method signature compatible.
//             throw new IOException("Unable to resolve host '" + syslogHost + "'", e);
//         }
//     }

    /**
     * Flushes the underlying stream, if it has been created.
     *
     * @throws IOException if an I/O error occurs
     */
//     public void flush() throws IOException {
//         if (delegate != null) {
//             delegate.flush();
//         }
//     }

    /**
     * Closes the underlying stream, if it has been created.
     *
     * @throws IOException if an I/O error occurs
     */
//     public void close() throws IOException {
//         if (delegate != null) {
//             delegate.close();
//         }
//     }

    @Test
    @DisplayName("getDescription should return formatted string with host and port")
    void getDescription_returnsCorrectFormat() {
        String description = resilientSyslogOutputStream.getDescription();
        String expected = "syslog [" + HOST + ":" + PORT + "]";
        assertEquals(expected, description, "The description should contain the host and port in the expected format");
    }

    @Test
    @DisplayName("getDescription should reflect changes when a different host/port are used")
    void getDescription_reflectsDifferentHostAndPort() throws UnknownHostException, SocketException {
        String otherHost = "example.com";
        int otherPort = 1514;
        ResilientSyslogOutputStream otherInstance = new ResilientSyslogOutputStream(otherHost, otherPort);
        String description = otherInstance.getDescription();
        String expected = "syslog [" + otherHost + ":" + otherPort + "]";
        assertEquals(expected, description, "The description must be built from the constructor arguments");
    }

    /**
     * Parameterized test that checks a variety of host and port combinations,
     * including edge‑case values such as an empty host, zero port and a high port.
     * The method should simply concatenate the supplied values without alteration.
     */
    @ParameterizedTest(name = "host=''{0}'', port={1}")
    @CsvSource({ // empty host, zero port
    // empty host, zero port
    // maximum valid TCP/UDP port
    "'localhost', 514", // low non‑zero port
    "'example.com', 1514", "'', 0", "'my-host', 65535", "'127.0.0.1', 1", "'host-with-dash', 8080" })
    @DisplayName("getDescription formats various host/port pairs correctly")
    void getDescription_formatsVariousInputs(String host, int port) throws UnknownHostException, SocketException {
        ResilientSyslogOutputStream instance = new ResilientSyslogOutputStream(host, port);
        String description = instance.getDescription();
        String expected = "syslog [" + host + ":" + port + "]";
        assertEquals(expected, description, () -> "Unexpected description for host='" + host + "' and port=" + port);
    }

    /**
     * Ensure that calling {@code getDescription()} multiple times does not
     * change the returned value (the method is pure and side‑effect free).
     */
    @Test
    @DisplayName("getDescription is idempotent")
    void getDescription_isIdempotent() {
        String firstCall = resilientSyslogOutputStream.getDescription();
        String secondCall = resilientSyslogOutputStream.getDescription();
        assertEquals(firstCall, secondCall, "Repeated calls to getDescription() should return the same string");
    }
}