package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_openNewOutputStream_Test {

    private static final String HOST = "localhost";

    private static final int PORT = 514;

    private ResilientSyslogOutputStream resilientStream;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create the object under test. The constructor itself creates an initial
        // SyslogOutputStream, but the method we are testing creates a *new* one.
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
        return Stream.of(// 1️⃣ null host → NullPointerException
        Arguments.of(null, PORT, NullPointerException.class, "syslogHost is null – the SyslogOutputStream constructor should throw NullPointerException."), // 2️⃣ empty host → UnknownHostException
        Arguments.of("", PORT, UnknownHostException.class, "Empty hostname string – SyslogOutputStream should fail to resolve the host and throw UnknownHostException."), // 3️⃣ non‑existent host → UnknownHostException
        Arguments.of("nonexistent.host.example", PORT, UnknownHostException.class, "Hostname does not exist – resolution fails and UnknownHostException is thrown."), // 4️⃣ negative port → IllegalArgumentException
        Arguments.of(HOST, -1, IllegalArgumentException.class, "Port number is negative – SyslogOutputStream constructor validates the port and throws IllegalArgumentException."), // 5️⃣ port > 65535 → IllegalArgumentException
        Arguments.of(HOST, 70000, IllegalArgumentException.class, "Port number exceeds 65535 – constructor should reject the value and throw IllegalArgumentException."), // 6️⃣ valid host/port but no syslog daemon → SocketException (or subclass)
        Arguments.of(HOST, PORT, SocketException.class, "Valid host and port but no syslog daemon listening – connection attempt fails and a SocketException is thrown."));
    }

    @Test
    @DisplayName("openNewOutputStream() should return a fresh SyslogOutputStream with the configured host and port")
    void openNewOutputStream_returnsSyslogOutputStream() throws IOException {
        // given – the ResilientSyslogOutputStream instance is already created in @BeforeEach
        // when
        OutputStream os = resilientStream.openNewOutputStream();
        // then
        assertNotNull(os, "The returned OutputStream must not be null");
        assertTrue(os instanceof SyslogOutputStream, "The returned OutputStream should be an instance of SyslogOutputStream");
        // Optional sanity check: the SyslogOutputStream's toString() implementation includes host/port.
        // This does not rely on private fields, only on the public contract of toString().
        String description = os.toString();
        assertTrue(description.contains(HOST), "SyslogOutputStream description should contain the configured host");
        assertTrue(description.contains(String.valueOf(PORT)), "SyslogOutputStream description should contain the configured port");
        // clean up the stream created by the method under test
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
        // -----------------------------------------------------------------
        // 1. Build the ResilientSyslogOutputStream instance.
        //    For the *null host* case we first create a valid instance and
        //    then overwrite the field via reflection.
        // -----------------------------------------------------------------
        ResilientSyslogOutputStream stream = new ResilientSyslogOutputStream(host != null ? host : "placeholder", port);
        if (host == null) {
            // The field is package‑private, but we use reflection to keep the test
            // robust if the visibility ever changes.
            Field hostField = ResilientSyslogOutputStream.class.getDeclaredField("syslogHost");
            hostField.setAccessible(true);
            hostField.set(stream, null);
        }
        // -----------------------------------------------------------------
        // 2. Verify that the expected exception propagates from openNewOutputStream().
        // -----------------------------------------------------------------
        Exception thrown = assertThrows(expectedException, stream::openNewOutputStream, description);
        // Optional: a quick sanity check on the exception message for the
        // UnknownHostException cases (helps to ensure we hit the right failure mode).
        if (thrown instanceof UnknownHostException && host != null && !host.isEmpty()) {
            assertTrue(thrown.getMessage().contains(host), "Exception message should contain the problematic host name");
        }
    }
}
