package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.security.AccessControlException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_openNewOutputStream_Test {

    /**
     * Test data – a reachable host (localhost) and an arbitrary port.
     */
    private static final String TEST_HOST = "127.0.0.1";

    private static final int TEST_PORT = 5140;

    /**
     * Instance under test – created before each test method.
     */
    private ResilientSyslogOutputStream resilient;

    /**
     * Holds the OutputStream returned by the last call to {@code openNewOutputStream}.
     */
    private OutputStream lastStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // The constructor itself creates an initial SyslogOutputStream (stored in the base class).
        // We only need the object to invoke the package‑private method under test.
        resilient = new ResilientSyslogOutputStream(TEST_HOST, TEST_PORT);
        lastStream = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure any stream opened during the test is closed to avoid resource leaks.
        if (lastStream != null) {
            lastStream.close();
        }
    }

    /* -------------------------------------------------------------
     *  Helper to create a ResilientSyslogOutputStream with given args
     * ------------------------------------------------------------- */
    private ResilientSyslogOutputStream createResilient(String host, int port) {
        // The constructor used by the original test suite takes (host, port)
        return new ResilientSyslogOutputStream(host, port);
    }

    /* -------------------------------------------------------------
     *  Successful stream creation
     * ------------------------------------------------------------- */
    private static Stream<Arguments> successfulCreationProvider() {
        return Stream.of(// IPv6 loop‑back with brackets
        Arguments.of("localhost", 514), // whitespace‑padded host
        Arguments.of("127.0.0.1", 514), // empty string – expected to fail (handled elsewhere)
        Arguments.of("[::1]", 514), // malformed IPv6 – expected to fail (handled elsewhere)
        Arguments.of("  localhost  ", 514), Arguments.of("", 514), Arguments.of("::1", 514));
    }

    /* -------------------------------------------------------------
     *  Invalid port handling (negative, > 65535)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> invalidPortProvider() {
        return Stream.of(Arguments.of(-1), Arguments.of(70000));
    }

    /* -------------------------------------------------------------
     *  Valid host variations
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validHostVariationsProvider() {
        return Stream.of(// empty host -> unknown
        // whitespace trimmed
        // numeric IPv4
        Arguments.of("", 514, UnknownHostException.class), // IPv6 loop‑back with brackets
        Arguments.of("  localhost  ", 514, SyslogOutputStream.class), Arguments.of("127.0.0.1", 514, SyslogOutputStream.class), Arguments.of("[::1]", 514, SyslogOutputStream.class));
    }

    // Overload that accepts exactly two types (used above)
    private void assertThrowsAnyOf(Class<? extends Throwable> a, Class<? extends Throwable> b, Executable executable, String message) {
        try {
            executable.execute();
            fail(message + " – no exception thrown");
        } catch (Throwable e) {
            if (!a.isInstance(e) && !b.isInstance(e)) {
                fail(message + " – thrown exception " + e.getClass() + " is not one of the expected types");
            }
            // else success
        }
    }

    @Test
    void openNewOutputStream_returnsNonNullSyslogOutputStream() throws IOException {
        // GIVEN – a resilient syslog output stream (already created in @BeforeEach)
        // WHEN
        OutputStream os = resilient.openNewOutputStream();
        // Keep reference for @AfterEach cleanup
        lastStream = os;
        // THEN
        assertNotNull(os, "The returned OutputStream should not be null");
        assertTrue(os instanceof SyslogOutputStream, "The returned OutputStream should be an instance of SyslogOutputStream");
    }

    @Test
    void openNewOutputStream_returnsFreshInstanceEachCall() throws IOException {
        // GIVEN
        OutputStream first = resilient.openNewOutputStream();
        // will be closed in @AfterEach
        lastStream = first;
        // WHEN
        OutputStream second = resilient.openNewOutputStream();
        // Keep reference to second stream for cleanup
        // (the first stream will still be closed by the @AfterEach block)
        // We replace the reference so that the second stream is also closed.
        lastStream = second;
        // THEN
        assertNotNull(first, "First stream should not be null");
        assertNotNull(second, "Second stream should not be null");
        assertTrue(first instanceof SyslogOutputStream && second instanceof SyslogOutputStream, "Both streams must be SyslogOutputStream instances");
        assertNotSame(first, second, "Each invocation should create a new SyslogOutputStream instance");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', port={1}")
    @MethodSource("successfulCreationProvider")
    void openNewOutputStream_successful(String host, int port) throws IOException {
        // GIVEN a resilient stream configured with a valid host/port
        ResilientSyslogOutputStream resilient = createResilient(host.trim(), port);
        // WHEN we open a new output stream
        OutputStream os = resilient.openNewOutputStream();
        // ensure cleanup
        lastStream = os;
        // THEN the result must be a non‑null SyslogOutputStream
        assertNotNull(os, "Returned OutputStream must not be null");
        assertTrue(os instanceof SyslogOutputStream, "Returned instance should be of type SyslogOutputStream");
    }

    /* -------------------------------------------------------------
     *  Unknown host handling
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_unknownHost_throwsUnknownHostException() {
        // GIVEN an unresolvable host name
        ResilientSyslogOutputStream resilient = createResilient("nonexistent.host.example", 514);
        // WHEN/THEN the constructor of SyslogOutputStream propagates UnknownHostException
        assertThrows(UnknownHostException.class, resilient::openNewOutputStream, () -> "Expected UnknownHostException for an unknown host");
    }

    @ParameterizedTest(name = "[{index}] port={0}")
    @MethodSource("invalidPortProvider")
    void openNewOutputStream_invalidPort_throwsIOException(int port) {
        // GIVEN a valid host but an illegal port number
        ResilientSyslogOutputStream resilient = createResilient("localhost", port);
        // WHEN/THEN an IOException (or IllegalArgumentException) is expected.
        // The exact type depends on SyslogOutputStream implementation, so we accept both.
        assertThrowsAnyOf(IOException.class, IllegalArgumentException.class, resilient::openNewOutputStream, "Expected an exception for invalid port " + port);
    }

    /* -------------------------------------------------------------
     *  Null host handling
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_nullHost_throwsException() {
        // GIVEN a null host reference
        ResilientSyslogOutputStream resilient = createResilient(null, 514);
        // WHEN/THEN either NullPointerException or IOException is expected.
        assertThrowsAnyOf(NullPointerException.class, IOException.class, resilient::openNewOutputStream, "Expected an exception when host is null");
    }

    /* -------------------------------------------------------------
     *  Edge port handling (0 and 65535)
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_portZero_throwsIOException() {
        ResilientSyslogOutputStream resilient = createResilient("localhost", 0);
        assertThrows(IOException.class, resilient::openNewOutputStream, () -> "Port 0 should be rejected with an IOException");
    }

    @Test
    void openNewOutputStream_maxPort_successful() throws IOException {
        ResilientSyslogOutputStream resilient = createResilient("localhost", 65535);
        OutputStream os = resilient.openNewOutputStream();
        lastStream = os;
        assertNotNull(os);
        assertTrue(os instanceof SyslogOutputStream);
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'', expected={2}")
    @MethodSource("validHostVariationsProvider")
    void openNewOutputStream_hostVariations(String host, int port, Class<?> expected) {
        ResilientSyslogOutputStream resilient = createResilient(host, port);
        if (expected == SyslogOutputStream.class) {
            // success path
            OutputStream os = assertDoesNotThrow(resilient::openNewOutputStream, "Expected successful creation for host '" + host + "'");
            lastStream = os;
            assertTrue(os instanceof SyslogOutputStream, "Returned instance should be SyslogOutputStream");
        } else {
            // exception path – cast is safe because we only reach this branch for Throwable subclasses
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expected;
            assertThrows(excClass, resilient::openNewOutputStream, () -> "Expected " + expected.getSimpleName() + " for host '" + host + "'");
        }
    }

    /* -------------------------------------------------------------
     *  Network error handling (host reachable but port closed)
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_socketExceptionOnUnreachablePort() {
        // 10.255.255.1 is a non‑routable address; most OSes will raise a SocketException.
        ResilientSyslogOutputStream resilient = createResilient("10.255.255.1", 514);
        assertThrows(SocketException.class, resilient::openNewOutputStream, () -> "Expected SocketException when connecting to an unreachable host/port");
    }

    /* -------------------------------------------------------------
     *  Multiple invocation consistency
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_multipleCallsReturnDistinctInstances() throws IOException {
        ResilientSyslogOutputStream resilient = createResilient("localhost", 514);
        OutputStream first = resilient.openNewOutputStream();
        OutputStream second = resilient.openNewOutputStream();
        // Keep both streams for cleanup
        // the @AfterEach will close the second; we close the first manually
        lastStream = second;
        first.close();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two invocations must return distinct objects");
    }

    /* -------------------------------------------------------------
     *  Recovery after failure
     * ------------------------------------------------------------- */
    @Test
    void openNewOutputStream_recoveryAfterFailure() throws IOException {
        // 1️⃣ first call – illegal port, should fail
        ResilientSyslogOutputStream resilient = createResilient("localhost", -1);
        assertThrows(IOException.class, resilient::openNewOutputStream, () -> "First call with illegal port must throw IOException");
        // 2️⃣ second call – valid parameters, must succeed
        // Re‑create the instance with a valid port to simulate a retry after failure.
        resilient = createResilient("localhost", 514);
        OutputStream os = resilient.openNewOutputStream();
        lastStream = os;
        assertNotNull(os);
        assertTrue(os instanceof SyslogOutputStream);
    }

    /* -------------------------------------------------------------
     *  Security manager denial (optional – may be skipped on JDK >= 17)
     * ------------------------------------------------------------- */
    @Test
    @Disabled("SecurityManager is deprecated and often disabled; enable only on platforms that support it")
    void openNewOutputStream_securityManagerDenial() {
        // Install a restrictive SecurityManager that denies socket creation.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override
            public void checkConnect(String host, int port) {
                throw new AccessControlException("Socket creation denied by test SecurityManager");
            }
        });
        try {
            ResilientSyslogOutputStream resilient = createResilient("localhost", 514);
            assertThrows(AccessControlException.class, resilient::openNewOutputStream, () -> "Expected AccessControlException when SecurityManager blocks socket creation");
        } finally {
            // restore default
            System.setSecurityManager(null);
        }
    }

    /* -------------------------------------------------------------
     *  Helper: assertThrowsAnyOf – accepts multiple expected types.
     * ------------------------------------------------------------- */
//     @SafeVarargs
//     private final void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Executable executable, String message) {
//         assertThrows(first, executable, message);
//     }

//     @SafeVarargs
//     private final void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Class<? extends Throwable> third, Executable executable, String message) {
//         assertThrows(first, executable, message);
//     }
}