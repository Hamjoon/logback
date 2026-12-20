package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.recovery.RecoveryListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStreamTest {

    /** A host that is guaranteed to resolve on any JVM. */
    private static final String VALID_HOST = "localhost";

    /** An arbitrary non‑privileged port – the SyslogOutputStream constructor does not
     *  attempt to open a server socket, it only creates a client socket, so any
     *  positive port works for the purpose of these unit tests. */
    private static final int VALID_PORT = 514;

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws Exception {
        // Normal construction – should not throw.
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    @After
    public void tearDown() throws Exception {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    // -----------------------------------------------------------------------
    // 1.  Public constructor
    // -----------------------------------------------------------------------

    @Test
    public void constructorCreatesInstanceWithValidHostAndPort()
            throws UnknownHostException, SocketException {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        assertNotNull(ros);
        // the underlying SyslogOutputStream should be instantiated (via the base class field)
        // we cannot access it directly, but calling a method that delegates to it should succeed.
        ros.write('a'); // no exception => underlying stream is functional
        ros.flush();    // likewise
    }

    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForInvalidHost()
            throws UnknownHostException, SocketException {
        new ResilientSyslogOutputStream("non.existent.host.name", VALID_PORT);
    }

    @Test(expected = SocketException.class)
    public void constructorThrowsSocketExceptionForInvalidPort()
            throws UnknownHostException, SocketException {
        // Negative port numbers are illegal and cause SocketException in SyslogOutputStream
        new ResilientSyslogOutputStream(VALID_HOST, -1);
    }

    // -----------------------------------------------------------------------
    // 2.  toString()
    // -----------------------------------------------------------------------

    @Test
    public void toStringContainsClassNameAndIdentityHashCode() {
        String s = resilientStream.toString();
        assertTrue("toString should contain the class name",
                s.startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // the part after '@' must be a decimal integer (the identity hash code)
        String hash = s.substring(s.indexOf('@') + 1);
        try {
            Integer.parseInt(hash);
        } catch (NumberFormatException e) {
            fail("Hash code part of toString is not a valid integer: " + hash);
        }
    }

    // -----------------------------------------------------------------------
    // 3.  getDescription() – package‑private, accessed via reflection
    // -----------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsCorrectDescription() throws Exception {
        Method m = ResilientSyslogOutputStream.class.getDeclaredMethod("getDescription");
        m.setAccessible(true);
        String description = (String) m.invoke(resilientStream);
        assertEquals("syslog [" + VALID_HOST + ":" + VALID_PORT + "]", description);
    }

    // -----------------------------------------------------------------------
    // 4.  openNewOutputStream() – package‑private, accessed via reflection
    // -----------------------------------------------------------------------

    @Test
    public void openNewOutputStreamCreatesNewSyslogOutputStream() throws Exception {
        Method m = ResilientSyslogOutputStream.class.getDeclaredMethod("openNewOutputStream");
        m.setAccessible(true);
        OutputStream os = (OutputStream) m.invoke(resilientStream);
        assertNotNull(os);
        assertTrue(os instanceof SyslogOutputStream);
        // verify that the new stream uses the same host/port
        SyslogOutputStream sos = (SyslogOutputStream) os;
        assertEquals(VALID_PORT, sos.getPort());
    }

    // -----------------------------------------------------------------------
    // 5.  write(byte[], int, int)
    // -----------------------------------------------------------------------

    @Test
    public void writeByteArrayDelegatesToUnderlyingStream() throws IOException {
        byte[] data = "TestMessage".getBytes("UTF-8");
        resilientStream.write(data, 0, data.length);
        // No exception means delegation succeeded. As we cannot read back from the syslog,
        // the absence of IOException is sufficient for this unit test.
        resilientStream.flush(); // also ensure flush works after a write
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void writeByteArrayWithInvalidOffsetThrowsException() throws IOException {
        byte[] data = "abc".getBytes();
        // off+len exceeds array length => should throw IndexOutOfBoundsException from OutputStream
        resilientStream.write(data, 2, 2);
    }

    // -----------------------------------------------------------------------
    // 6.  write(int)
    // -----------------------------------------------------------------------

    @Test
    public void writeSingleByteDoesNotThrow() throws IOException {
        resilientStream.write(0x41); // ASCII 'A'
        resilientStream.flush();     // ensure the byte is forwarded
    }

    // -----------------------------------------------------------------------
    // 7.  flush()
    // -----------------------------------------------------------------------

    @Test
    public void flushDoesNotThrow() throws IOException {
        resilientStream.flush();
    }

    // -----------------------------------------------------------------------
    // 8.  close()
    // -----------------------------------------------------------------------

    @Test
    public void closeClosesUnderlyingStreamWithoutException() throws IOException {
        resilientStream.close();
        // Subsequent close should be idempotent and not throw
        resilientStream.close();
    }

    // -----------------------------------------------------------------------
    // 9.  postIOFailure(IOException)
    // -----------------------------------------------------------------------

    @Test
    public void postIOFailurePropagatesFailureToRecoveryListeners() throws IOException {
        // Create a simple listener that records whether it was called
        final boolean[] called = {false};
        RecoveryListener listener = new RecoveryListener() {
            @Override
            public void recoveryFailed(IOException e) {
                called[0] = true;
            }

            @Override
            public void recoverySucceeded() {
                // not needed for this test
            }
        };
        resilientStream.addRecoveryListener(listener);
        IOException simulated = new IOException("simulated failure");
        resilientStream.postIOFailure(simulated);
        assertTrue("RecoveryListener should have been notified", called[0]);
    }

    // -----------------------------------------------------------------------
    // 10. addRecoveryListener / removeRecoveryListener
    // -----------------------------------------------------------------------

    @Test
    public void addAndRemoveRecoveryListenerDoesNotThrow() {
        RecoveryListener dummy = new RecoveryListener() {
            @Override public void recoveryFailed(IOException e) {}
            @Override public void recoverySucceeded() {}
        };
        resilientStream.addRecoveryListener(dummy);
        resilientStream.removeRecoveryListener(dummy);
        // No exception means the methods work as expected
    }

    // -----------------------------------------------------------------------
    // 11. addStatus(Status) – simple sanity check (no side‑effects to verify)
    // -----------------------------------------------------------------------

    @Test
    public void addStatusAcceptsNullAndNonNullStatus() {
        // The base implementation tolerates null; ensure no NPE
        resilientStream.addStatus(null);
        // Create a minimal Status implementation (anonymous) just to pass a non‑null value
        Status status = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "test"; }
            @Override public Throwable getThrowable() { return null; }
        };
        resilientStream.addStatus(status);
    }

    // -----------------------------------------------------------------------
    // 12. getContext / setContext
    // -----------------------------------------------------------------------

    @Test
    public void setAndGetContextRoundTrip() {
        Context ctx = new Context() {
            // Minimal stub – all methods are default/no‑op
        };
        resilientStream.setContext(ctx);
        assertSame("Returned context should be the one that was set", ctx, resilientStream.getContext());
    }
}
