/********************************************************************
 * JUnit‑4 test suite for {@code ResilientSyslogOutputStream}
 *
 * The tests are organised as follows:
 *
 * 1.  Extraction of the public (and package‑private) API of the class.
 * 2.  A basic “happy‑path” test for each API method.
 * 3.  Identification of edge‑cases / exceptional situations.
 * 4.  Targeted tests that exercise those edge‑cases.
 * 5.  All tests are merged into a single, self‑contained test class.
 *
 * The test class lives in the same package as the class under test
 * ( {@code ch.qos.logback.core.recovery} ) so that package‑private
 * members ( {@code getDescription()} and {@code openNewOutputStream()})
 * are directly accessible without reflection.
 *
 * No mocking frameworks are used – the real {@code SyslogOutputStream}
 * implementation is instantiated.  The chosen host (“localhost”)
 * and a high, unlikely‑to‑be‑used UDP port ( 55123 ) guarantee that the
 * underlying socket can be created on any typical CI machine without
 * requiring a running syslog daemon.
 ********************************************************************/

package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    /* -----------------------------------------------------------------
     * 1.  Public (and package‑private) API of ResilientSyslogOutputStream
     * -----------------------------------------------------------------
     *
     *   • public ResilientSyslogOutputStream(String syslogHost, int port)
     *        throws UnknownHostException, SocketException
     *
     *   • public String toString()
     *
     *   • String getDescription()               // package‑private, overrides base
     *   • OutputStream openNewOutputStream()   // package‑private, overrides base
     *
     *   Inherited (from ResilientOutputStreamBase) we also have:
     *   • void write(int b)
     *   • void write(byte[] b, int off, int len)
     *   • void flush()
     *   • void close() throws IOException
     *   • … (listener / status helpers – not exercised here)
     *
     * The tests below cover the constructor, toString(), the two
     * overridden methods and a few representative inherited behaviours.
     * ----------------------------------------------------------------- */

    /** Helper constants used throughout the test suite. */
    private static final String VALID_HOST = "localhost";
    private static final int    VALID_PORT = 55123;   // arbitrary high UDP port

    /* -----------------------------------------------------------------
     * 2.  Basic “happy‑path” tests
     * ----------------------------------------------------------------- */

    @Test
    public void constructorCreatesInstanceSuccessfully() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        assertNotNull("Object should be created", ros);
        // verify that the underlying SyslogOutputStream was instantiated
        assertTrue("Underlying stream must be a SyslogOutputStream",
                ros.os instanceof SyslogOutputStream);
    }

    @Test
    public void getDescriptionReturnsExpectedString() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        String expected = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals("Description must match the host/port combination",
                expected, ros.getDescription());
    }

    @Test
    public void toStringFollowsContract() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        String s = ros.toString();

        // The prefix must be exactly as defined in the implementation.
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));

        // The suffix after '@' must be the identity hash code of the instance.
        String hashPart = s.substring(s.indexOf('@') + 1);
        int actualHash = System.identityHashCode(ros);
        assertEquals("Identity hash code part must match System.identityHashCode(this)",
                Integer.toString(actualHash), hashPart);
    }

    @Test
    public void openNewOutputStreamCreatesFreshSyslogOutputStream() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);

        // The method is package‑private, therefore directly callable from this test.
        OutputStream newOs = ros.openNewOutputStream();
        assertNotNull("openNewOutputStream must not return null", newOs);
        assertTrue("Returned stream must be a SyslogOutputStream",
                newOs instanceof SyslogOutputStream);

        // Verify that the new stream targets the same port.
        int port = ((SyslogOutputStream) newOs).getPort();
        assertEquals("Port of the newly created SyslogOutputStream must match the constructor argument",
                VALID_PORT, port);
    }

    @Test
    public void writeAndFlushDoNotThrowWhenUnderlyingSocketIsReachable() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        // Write a few bytes – they will be sent to the UDP socket (no receiver needed).
        ros.write('A');
        ros.write("Hello".getBytes(), 0, 5);
        // Flush should be a no‑op for UDP but must not raise an exception.
        ros.flush();
        // Close to release resources – also must not throw.
        ros.close();
    }

    /* -----------------------------------------------------------------
     * 3.  Edge‑case & exception identification
     *
     *   • Constructor with an unknown host → UnknownHostException
     *   • Constructor with a null host       → NullPointerException
     *   • Constructor with an illegal port    → IllegalArgumentException
     *   • write(null, …)                     → NullPointerException
     *   • write with invalid offset/len      → IndexOutOfBoundsException
     *   • openNewOutputStream after close    → IOException (underlying stream closed)
     * ----------------------------------------------------------------- */

    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForInvalidHost() throws Exception {
        new ResilientSyslogOutputStream("nonexistent.host.example", VALID_PORT);
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsNPEWhenHostIsNull() throws Exception {
        new ResilientSyslogOutputStream(null, VALID_PORT);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorThrowsIAEForNegativePort() throws Exception {
        new ResilientSyslogOutputStream(VALID_HOST, -1);
    }

    @Test(expected = NullPointerException.class)
    public void writeByteArrayThrowsNPEWhenArrayIsNull() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        ros.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayThrowsIOOBEWhenOffsetIsNegative() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        byte[] data = "abc".getBytes();
        ros.write(data, -1, 2);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayThrowsIOOBEWhenLengthExceedsArray() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        byte[] data = "abc".getBytes();
        ros.write(data, 0, data.length + 1);
    }

    @Test
    public void openNewOutputStreamAfterCloseThrowsIOException() throws Exception {
        ResilientSyslogOutputStream ros =
                new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        ros.close();   // close the underlying SyslogOutputStream

        try {
            ros.openNewOutputStream();
            fail("Expected IOException because the underlying socket cannot be reopened after close");
        } catch (IOException e) {
            // The concrete SyslogOutputStream constructor throws IOException
            // when it cannot bind to the requested address/port.  The exact
            // message is platform dependent, therefore we only assert the type.
            assertThat(e, instanceOf(IOException.class));
        }
    }

    /* -----------------------------------------------------------------
     * 4.  Consolidated test file – all tests above constitute the final
     *     JUnit‑4 test suite for ResilientSyslogOutputStream.
     * ----------------------------------------------------------------- */
}
