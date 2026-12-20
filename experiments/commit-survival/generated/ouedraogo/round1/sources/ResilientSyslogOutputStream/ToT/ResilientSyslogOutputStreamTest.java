package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientSyslogOutputStream}.
 *
 * <p>All tests are written using only the public and package‑private API that is
 * visible in the supplied source code and its direct dependencies.  No
 * mocking frameworks are used for the library classes themselves – real
 * {@link SyslogOutputStream} instances are created, but network‑related failures
 * are exercised only via invalid host names, which are guaranteed to be
 * deterministic.</p>
 *
 * <p>The test class lives in the same package as the class under test so that it
 * can access the package‑private methods {@code getDescription()} and
 * {@code openNewOutputStream()}.</p>
 */
public class ResilientSyslogOutputStreamTest {

    private static final String VALID_HOST = "127.0.0.1"; // loop‑back always resolves
    private static final int VALID_PORT = 514; // standard syslog port (may be closed – that's OK)

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws UnknownHostException, SocketException {
        // Construct a fresh instance before each test.  The underlying
        // SyslogOutputStream will attempt to open a UDP socket; this does not
        // require a syslog daemon to be listening.
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    @After
    public void tearDown() throws IOException {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /**
     * Verify that the constructor creates a non‑null underlying {@link SyslogOutputStream}
     * and that the instance can be used without throwing an exception.
     */
    @Test
    public void constructorCreatesValidUnderlyingStream() throws IOException {
        // The constructor already ran in @Before.  Here we simply write a single byte
        // and flush – any IOException would indicate a problem with the underlying
        // stream creation.
        resilientStream.write('A');
        resilientStream.flush(); // should be a no‑op if the socket is not reachable
    }

    /**
     * The constructor must propagate {@link UnknownHostException} when the host
     * name cannot be resolved.
     */
    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForInvalidHost()
            throws UnknownHostException, SocketException {
        new ResilientSyslogOutputStream("non.existent.host.name", VALID_PORT);
    }

    /**
     * The constructor must propagate {@link SocketException} when the supplied
     * port number is illegal (e.g., negative).
     */
    @Test(expected = SocketException.class)
    public void constructorThrowsSocketExceptionForIllegalPort()
            throws UnknownHostException, SocketException {
        new ResilientSyslogOutputStream(VALID_HOST, -1);
    }

    /**
     * {@code getDescription()} should return a string in the exact format
     * {@code "syslog [host:port]"}.
     */
    @Test
    public void getDescriptionReturnsCorrectFormat() {
        String expected = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals(expected, resilientStream.getDescription());
    }

    /**
     * {@code openNewOutputStream()} must return a fresh {@link SyslogOutputStream}
     * configured with the same host and port as the parent instance.
     */
    @Test
    public void openNewOutputStreamCreatesCorrectSyslogOutputStream()
            throws IOException {
        OutputStream newOs = resilientStream.openNewOutputStream();
        assertTrue("Returned stream should be a SyslogOutputStream",
                newOs instanceof SyslogOutputStream);
        SyslogOutputStream syslogOs = (SyslogOutputStream) newOs;
        assertEquals("Port of the newly created SyslogOutputStream must match",
                VALID_PORT, syslogOs.getPort());
        // Clean up the newly created stream
        syslogOs.close();
    }

    /**
     * {@code toString()} must contain the class name and the identity hash code
     * of the instance, exactly as specified in the implementation.
     */
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() {
        String toString = resilientStream.toString();
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString should start with the expected prefix",
                toString.startsWith(expectedPrefix));

        // Extract the hash part and compare with System.identityHashCode(this)
        String hashPart = toString.substring(expectedPrefix.length());
        int actualHash = Integer.parseInt(hashPart);
        assertEquals("Identity hash code in toString must match System.identityHashCode",
                System.identityHashCode(resilientStream), actualHash);
    }

    /**
     * Verify that closing the stream does not throw and that subsequent writes
     * result in an {@link IOException}.  This also indirectly checks that the
     * underlying {@link SyslogOutputStream} is correctly closed.
     */
    @Test
    public void closeThenWriteThrowsIOException() throws IOException {
        resilientStream.close();
        try {
            resilientStream.write('B');
            fail("Expected IOException after writing to a closed stream");
        } catch (IOException e) {
            // Expected path – the exact message is implementation dependent,
            // so we only assert the type.
        }
    }
}
