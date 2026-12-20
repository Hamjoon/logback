package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link ResilientSyslogOutputStream}.
 *
 * The tests focus on:
 * <ul>
 *   <li>Correct construction and initial state.</li>
 *   <li>Behaviour of {@code getDescription()}, {@code openNewOutputStream()} and {@code toString()}.</li>
 *   <li>Visibility of the protected fields inherited from {@link ResilientOutputStreamBase}.</li>
 *   <li>Handling of invalid host names (exception propagation).</li>
 *   <li>Basic interaction with the recovery‑listener API (add / remove).</li>
 * </ul>
 *
 * No network traffic is required – the tests only inspect the objects that are created.
 */
public class ResilientSyslogOutputStreamTest {

    private static final String VALID_HOST = "127.0.0.1";
    private static final int VALID_PORT = 514; // standard syslog port (no server needed for construction)

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws Exception {
        // Construct a fresh instance before each test.
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    @After
    public void tearDown() throws Exception {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /**
     * Verify that the constructor creates a {@link SyslogOutputStream} and that the
     * description string matches the supplied host and port.
     */
    @Test
    public void testConstructorInitialisesUnderlyingStreamAndDescription() throws Exception {
        // Check description
        String expectedDescription = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals(expectedDescription, resilientStream.getDescription());

        // Verify that the protected field 'os' (declared in ResilientOutputStreamBase) is a SyslogOutputStream
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        Object osValue = osField.get(resilientStream);
        assertTrue(osValue instanceof SyslogOutputStream);

        // Verify that the underlying SyslogOutputStream reports the same port
        SyslogOutputStream syslogOS = (SyslogOutputStream) osValue;
        assertEquals(VALID_PORT, syslogOS.getPort());
    }

    /**
     * The {@code presumedClean} flag is initialised to {@code true} by the constructor.
     * This test accesses the protected field via reflection.
     */
    @Test
    public void testPresumedCleanIsTrueAfterConstruction() throws Exception {
        Field presumedCleanField = ResilientOutputStreamBase.class.getDeclaredField("presumedClean");
        presumedCleanField.setAccessible(true);
        boolean presumedClean = presumedCleanField.getBoolean(resilientStream);
        assertTrue("presumedClean should be true immediately after construction", presumedClean);
    }

    /**
     * {@code toString()} must contain the class name and the identity hash code of the instance.
     */
    @Test
    public void testToStringContainsIdentityHashCode() {
        String toString = resilientStream.toString();
        int identityHash = System.identityHashCode(resilientStream);
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@" + identityHash;
        assertThat(toString, startsWith(expectedPrefix));
    }

    /**
     * {@code openNewOutputStream()} should create a fresh {@link SyslogOutputStream}
     * with the same host and port as supplied to the constructor.
     */
    @Test
    public void testOpenNewOutputStreamCreatesNewSyslogStream() throws IOException {
        // The method is protected; use reflection to invoke it.
        java.lang.reflect.Method method = ResilientSyslogOutputStream.class
                .getDeclaredMethod("openNewOutputStream");
        method.setAccessible(true);
        Object result = method.invoke(resilientStream);
        assertTrue(result instanceof SyslogOutputStream);
        SyslogOutputStream newStream = (SyslogOutputStream) result;
        assertEquals("Port of newly opened stream must match constructor argument",
                VALID_PORT, newStream.getPort());
    }

    /**
     * Adding and removing a {@link RecoveryListener} must not throw any exception.
     * The actual notification mechanism is exercised elsewhere in the framework,
     * therefore we only verify that the public API accepts listeners.
     */
    @Test
    public void testAddAndRemoveRecoveryListener() {
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);
        // No exception should be thrown
        resilientStream.addRecoveryListener(mockListener);
        resilientStream.removeRecoveryListener(mockListener);
    }

    /**
     * Providing an unknown host name must cause the constructor to throw
     * {@link UnknownHostException}.
     */
    @Test(expected = UnknownHostException.class)
    public void testConstructorThrowsUnknownHostExceptionForInvalidHost() throws Exception {
        new ResilientSyslogOutputStream("nonexistent.invalid.host.example", VALID_PORT);
    }

    /**
     * Providing a host that resolves but an illegal port (e.g., negative) must
     * cause the constructor to throw {@link SocketException}.
     * The exact exception type may vary depending on the JDK implementation,
     * therefore we assert that an {@link IOException} (the common superclass) is thrown.
     */
    @Test
    public void testConstructorThrowsExceptionForInvalidPort() {
        try {
            new ResilientSyslogOutputStream(VALID_HOST, -1);
            fail("Expected an IOException (or subclass) due to invalid port");
        } catch (IOException e) {
            // Expected path – the exact subclass is not important for this test.
            assertThat(e, instanceOf(IOException.class));
        }
    }

    /**
     * Verify that the {@code write(byte[], int, int)} method of the
     * {@link ResilientSyslogOutputStream} forwards data to the underlying
     * {@link SyslogOutputStream}. We write an empty byte array (zero length)
     * which should be a no‑op and must not raise an exception.
     */
    @Test
    public void testWriteZeroLengthArrayDoesNotThrow() throws IOException {
        byte[] empty = new byte[0];
        resilientStream.write(empty, 0, 0); // should succeed silently
        // No further assertions – the absence of an exception is the success condition.
    }

    /**
     * Ensure that {@code flush()} forwards to the underlying stream without throwing.
     */
    @Test
    public void testFlushDoesNotThrow() throws IOException {
        resilientStream.flush(); // No exception means success.
    }
}
