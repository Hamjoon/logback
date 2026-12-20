package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link ResilientSyslogOutputStream}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – the public members of the class are listed in the
 *    {@code PUBLIC_METHODS} comment block.
 * 2. **Basic functionality tests** – constructor, {@code toString()}, and the
 *    inherited {@code write}/{@code flush}/{@code close} behaviour are exercised.
 * 3. **Edge‑case / exception tests** – invalid host, invalid port and null arguments.
 * 4. **Package‑private behaviour** – {@code getDescription()} and {@code openNewOutputStream()}
 *    are accessed via reflection because they are not public.
 *
 * The tests use real {@link SyslogOutputStream} objects (no mocking) as required by the
 * specification.  All network resources are limited to the loop‑back interface
 * (``localhost``) and a non‑privileged port (``514`` – the standard syslog port).
 * The OS will simply drop the UDP packets; no external syslog server is required.
 */
public class ResilientSyslogOutputStreamTest {

    // -------------------------------------------------------------------------
    // 1. PUBLIC METHOD LIST (extracted from the class source)
    // -------------------------------------------------------------------------
    /*
     * public ResilientSyslogOutputStream(String syslogHost, int port)
     *        throws UnknownHostException, SocketException
     *
     * public String toString()
     *
     * // Inherited public methods from ResilientOutputStreamBase (for completeness)
     * public void addRecoveryListener(RecoveryListener listener)
     * public void removeRecoveryListener(RecoveryListener listener)
     * public void write(byte[] b, int off, int len)
     * public void write(int b)
     * public void flush()
     * public void postIOFailure(IOException e)
     * public void close() throws IOException
     * public void addStatus(Status status)
     * public Context getContext()
     * public void setContext(Context context)
     */

    // -------------------------------------------------------------------------
    // 2. BASIC FUNCTIONALITY TESTS
    // -------------------------------------------------------------------------

    /** Verify that a normal construction succeeds and the internal stream is a SyslogOutputStream. */
    @Test
    public void testConstructorCreatesValidInstance() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        assertNotNull("Instance should not be null", os);
        // The underlying OutputStream (protected in the base class) is a SyslogOutputStream.
        // Use reflection to obtain the protected field 'os' from the base class.
        java.lang.reflect.Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        Object inner = osField.get(os);
        assertThat("Inner stream should be a SyslogOutputStream", inner, instanceOf(SyslogOutputStream.class));
    }

    /** The {@code toString()} implementation must contain the class name and the identity hash code. */
    @Test
    public void testToStringFormat() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        String s = os.toString();
        assertNotNull(s);
        // Expected pattern: c.q.l.c.recovery.ResilientSyslogOutputStream@<decimal hash>
        assertThat(s, matchesPattern("^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$"));
    }

    /** Write a single byte and flush – the call should not throw an exception even if no syslog server is listening. */
    @Test
    public void testWriteAndFlushDoesNotThrow() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        try {
            os.write('A');
            os.flush();
        } finally {
            // close must be called to release the underlying socket
            os.close();
        }
    }

    /** Write a byte array with offset/length and close – ensure no unexpected exception propagates. */
    @Test
    public void testWriteByteArrayAndClose() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        byte[] data = "TestMessage".getBytes("UTF-8");
        try {
            os.write(data, 2, 5); // write "stMes"
            os.flush();
        } finally {
            os.close();
        }
    }

    // -------------------------------------------------------------------------
    // 3. EDGE CASE / EXCEPTION TESTS
    // -------------------------------------------------------------------------

    /** Unknown host should result in UnknownHostException. */
    @Test(expected = UnknownHostException.class)
    public void testConstructorWithUnknownHost() throws Exception {
        new ResilientSyslogOutputStream("nonexistent.host.example", 514);
    }

    /** Null host should also trigger UnknownHostException (as the underlying SyslogOutputStream validates the argument). */
    @Test(expected = UnknownHostException.class)
    public void testConstructorWithNullHost() throws Exception {
        new ResilientSyslogOutputStream(null, 514);
    }

    /** Negative port numbers are illegal and must cause a SocketException (or IllegalArgumentException depending on the JDK). */
    @Test
    public void testConstructorWithInvalidPort() {
        try {
            new ResilientSyslogOutputStream("localhost", -1);
            fail("Expected an exception due to invalid port");
        } catch (UnknownHostException e) {
            fail("Unexpected UnknownHostException: " + e.getMessage());
        } catch (SocketException e) {
            // Expected path – the SyslogOutputStream validates the port.
        } catch (IllegalArgumentException e) {
            // Some JDK implementations throw IllegalArgumentException for a negative port.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** Port number exceeding 65535 should also be rejected (SocketException/IllegalArgumentException). */
    @Test
    public void testConstructorWithPortOutOfRange() {
        try {
            new ResilientSyslogOutputStream("localhost", 70000);
            fail("Expected an exception due to out‑of‑range port");
        } catch (UnknownHostException e) {
            fail("Unexpected UnknownHostException: " + e.getMessage());
        } catch (SocketException e) {
            // Expected
        } catch (IllegalArgumentException e) {
            // Acceptable alternative
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 4. PACKAGE‑PRIVATE BEHAVIOUR (accessed via reflection)
    // -------------------------------------------------------------------------

    /** Verify that {@code getDescription()} returns the expected string. */
    @Test
    public void testGetDescriptionViaReflection() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        Method getDescription = ResilientSyslogOutputStream.class.getDeclaredMethod("getDescription");
        getDescription.setAccessible(true);
        String description = (String) getDescription.invoke(os);
        assertEquals("syslog [localhost:514]", description);
    }

    /** Verify that {@code openNewOutputStream()} creates a fresh SyslogOutputStream with the same host/port. */
    @Test
    public void testOpenNewOutputStreamViaReflection() throws Exception {
        ResilientSyslogOutputStream os = new ResilientSyslogOutputStream("localhost", 514);
        Method openNew = ResilientSyslogOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openNew.setAccessible(true);
        Object newStream = openNew.invoke(os);
        assertThat(newStream, instanceOf(SyslogOutputStream.class));

        // The SyslogOutputStream API provides getPort(); verify it matches the original port.
        Method getPort = SyslogOutputStream.class.getMethod("getPort");
        int port = (Integer) getPort.invoke(newStream);
        assertEquals(514, port);
    }

    // -------------------------------------------------------------------------
    // Helper matcher for regex (Hamcrest does not provide matchesPattern in JUnit 4 by default)
    // -------------------------------------------------------------------------
    private static org.hamcrest.Matcher<String> matchesPattern(final String regex) {
        return new org.hamcrest.TypeSafeMatcher<String>() {
            @Override
            protected boolean matchesSafely(String item) {
                return item.matches(regex);
            }
            @Override
            public void describeTo(org.hamcrest.Description description) {
                description.appendText("a string matching the regex ").appendValue(regex);
            }
        };
    }
}
