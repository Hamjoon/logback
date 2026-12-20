package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    private static final String VALID_HOST = "127.0.0.1";
    private static final int VALID_PORT = 5514; // unlikely to be used by a real syslog daemon

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws Exception {
        // Create a fresh instance before each test. If the environment cannot create a
        // SyslogOutputStream (e.g., due to security restrictions), the test suite will
        // be aborted – this is intentional because the class under test cannot function
        // without a working SyslogOutputStream.
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    @After
    public void tearDown() throws Exception {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    /** Helper to read a private / package‑private field via reflection. */
    private Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Helper to read a field declared in a superclass (ResilientOutputStreamBase). */
    private Object getSuperclassField(Object target, String fieldName) throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void constructor_initializesAllFieldsCorrectly() throws Exception {
        // Verify that the host and port fields store the values passed to the ctor.
        assertEquals(VALID_HOST, getField(resilientStream, "syslogHost"));
        assertEquals(VALID_PORT, getField(resilientStream, "port"));

        // The underlying OutputStream (os) should be a SyslogOutputStream.
        Object os = getSuperclassField(resilientStream, "os");
        assertThat(os, instanceOf(SyslogOutputStream.class));

        // presumedClean is a package‑private flag in the base class.
        Object presumedClean = getSuperclassField(resilientStream, "presumedClean");
        assertTrue((Boolean) presumedClean);

        // getDescription must reflect the host and port.
        String expectedDescription = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals(expectedDescription, resilientStream.getDescription());
    }

    @Test(expected = UnknownHostException.class)
    public void constructor_throwsUnknownHostException_forNullHost() throws Exception {
        new ResilientSyslogOutputStream(null, VALID_PORT);
    }

    @Test(expected = UnknownHostException.class)
    public void constructor_throwsUnknownHostException_forUnresolvableHost() throws Exception {
        new ResilientSyslogOutputStream("non.existent.host.example", VALID_PORT);
    }

    @Test
    public void constructor_throwsSocketException_forInvalidPort() {
        // Ports must be in the range 0‑65535. Passing a negative value should trigger a
        // SocketException (as per the SyslogOutputStream contract). JUnit 4 does not have
        // assertThrows, so we capture the exception manually.
        try {
            new ResilientSyslogOutputStream(VALID_HOST, -1);
            fail("Expected SocketException because of invalid port");
        } catch (SocketException e) {
            // Expected path
        } catch (Exception e) {
            fail("Expected SocketException but got: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // getDescription() tests
    // -------------------------------------------------------------------------

    @Test
    public void getDescription_returnsFormattedString() {
        String description = resilientStream.getDescription();
        assertEquals("syslog [" + VALID_HOST + ":" + VALID_PORT + "]", description);
    }

    // -------------------------------------------------------------------------
    // openNewOutputStream() tests
    // -------------------------------------------------------------------------

    @Test
    public void openNewOutputStream_returnsFreshSyslogOutputStream() throws IOException {
        // The method is package‑private, therefore we can call it directly.
        OutputStream newOs = resilientStream.openNewOutputStream();
        assertThat(newOs, instanceOf(SyslogOutputStream.class));

        // The new instance should report the same host/port via its public getter.
        SyslogOutputStream syslogOs = (SyslogOutputStream) newOs;
        assertEquals(VALID_PORT, syslogOs.getPort());
    }

    // -------------------------------------------------------------------------
    // toString() tests
    // -------------------------------------------------------------------------

    @Test
    public void toString_containsClassNameAndIdentityHashCode() {
        String s = resilientStream.toString();

        // Expected prefix
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString should start with the expected prefix", s.startsWith(expectedPrefix));

        // The suffix after '@' must be the identity hash code of the instance.
        String hashPart = s.substring(expectedPrefix.length());
        int expectedHash = System.identityHashCode(resilientStream);
        assertEquals(Integer.toString(expectedHash), hashPart);
    }

    // -------------------------------------------------------------------------
    // Integration style test – write and recover from a simulated failure.
    // -------------------------------------------------------------------------

    @Test
    public void write_and_recover_simulatedIOException() throws Exception {
        // Write a small payload – this will succeed if the underlying socket can be opened.
        byte[] payload = "test".getBytes("UTF-8");
        resilientStream.write(payload);
        resilientStream.flush();

        // Simulate an I/O failure by closing the underlying stream via reflection.
        SyslogOutputStream underlying = (SyslogOutputStream) getSuperclassField(resilientStream, "os");
        underlying.close();

        // The next write should trigger postIOFailure and cause the stream to attempt
        // re‑opening a fresh SyslogOutputStream.
        resilientStream.write(payload);
        resilientStream.flush();

        // Verify that a new underlying stream has been created (its identity differs).
        SyslogOutputStream reopened = (SyslogOutputStream) getSuperclassField(resilientStream, "os");
        assertNotSame("A new SyslogOutputStream should have been opened after failure", underlying, reopened);
    }
}
