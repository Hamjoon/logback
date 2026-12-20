package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import ch.qos.logback.core.recovery.RecoveryListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    // -----------------------------------------------------------------------
    // 1.  Public API of ResilientSyslogOutputStream (extracted)
    // -----------------------------------------------------------------------
    //   public ResilientSyslogOutputStream(String syslogHost, int port)
    //            throws UnknownHostException, SocketException
    //   public String toString()
    //   (package‑private) String getDescription()
    //   (package‑private) OutputStream openNewOutputStream() throws IOException
    //
    // The class also inherits the public methods of ResilientOutputStreamBase
    // (write, flush, close, etc.) which are exercised indirectly in the tests.

    private static final String VALID_HOST = "localhost";
    private static final int VALID_PORT = 5140; // an arbitrary non‑privileged port

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws Exception {
        // Create a stream that points to a reachable host/port.
        // SyslogOutputStream opens a socket; using localhost with a port that is
        // likely free is sufficient for the constructor to succeed.
        resilientStream = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
    }

    @After
    public void tearDown() throws Exception {
        if (resilientStream != null) {
            resilientStream.close();
        }
    }

    // -----------------------------------------------------------------------
    // 2.  Basic test cases for each public method
    // -----------------------------------------------------------------------

    @Test
    public void constructorCreatesInstance() throws Exception {
        ResilientSyslogOutputStream r = new ResilientSyslogOutputStream(VALID_HOST, VALID_PORT);
        assertNotNull(r);
        // The underlying SyslogOutputStream should be created – we verify via
        // openNewOutputStream (which internally uses the same host/port).
        assertThat(r.openNewOutputStream(), instanceOf(SyslogOutputStream.class));
    }

    @Test
    public void toStringReturnsClassNameAndIdentityHashCode() {
        String s = resilientStream.toString();
        assertThat(s, startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // The part after '@' must be a decimal representation of the identity hash code.
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            int hash = Integer.parseInt(hashPart);
            // The hash should equal System.identityHashCode(this) – sanity check.
            assertEquals(System.identityHashCode(resilientStream), hash);
        } catch (NumberFormatException e) {
            fail("Hash part of toString is not a valid integer: " + hashPart);
        }
    }

    @Test
    public void getDescriptionFormatsCorrectly() {
        String expected = "syslog [" + VALID_HOST + ":" + VALID_PORT + "]";
        assertEquals(expected, resilientStream.getDescription());
    }

    @Test
    public void openNewOutputStreamReturnsSyslogOutputStream() throws IOException {
        assertTrue(resilientStream.openNewOutputStream() instanceof SyslogOutputStream);
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case & exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForInvalidHost() throws Exception {
        new ResilientSyslogOutputStream("non.existent.host.example", VALID_PORT);
    }

    @Test(expected = SocketException.class)
    public void constructorThrowsSocketExceptionForInvalidPort() throws Exception {
        // Port numbers must be 0‑65535; using a negative number forces a SocketException.
        new ResilientSyslogOutputStream(VALID_HOST, -1);
    }

    @Test
    public void writeAndFlushDoNotThrowWhenUnderlyingStreamIsHealthy() throws IOException {
        // Simple write of a byte array; no exception should propagate.
        byte[] data = "test".getBytes("UTF-8");
        resilientStream.write(data, 0, data.length);
        resilientStream.flush(); // should be a no‑op if the socket is still open
    }

    @Test
    public void closeIsIdempotent() throws IOException {
        resilientStream.close();
        // Second close must not throw an exception.
        resilientStream.close();
    }

    @Test
    public void writeAfterCloseThrowsIOException() throws IOException {
        resilientStream.close();
        try {
            resilientStream.write('a');
            fail("Expected IOException after writing to a closed stream");
        } catch (IOException e) {
            // Expected path – the base class translates the failure to an IOException.
        }
    }

    // -----------------------------------------------------------------------
    // 4.  Additional sanity checks for inherited behaviour
    // -----------------------------------------------------------------------

    @Test
    public void addAndRemoveRecoveryListenerDoesNotThrow() {
        RecoveryListener dummyListener = new RecoveryListener() {
            public void addError(String msg, Throwable ex) {}
            public void addInfo(String msg) {}
        };
        // The base class stores listeners; we only verify that the calls succeed.
        resilientStream.addRecoveryListener(dummyListener);
        resilientStream.removeRecoveryListener(dummyListener);
    }

    @Test
    public void addStatusDoesNotThrow() {
        Status dummyStatus = new Status() {
            public int getEffectiveLevel() { return 0; }
            public String getMessage() { return "dummy"; }
            public Throwable getThrowable() { return null; }
            public void add(Status status) {}
            public void addAll(java.util.Collection<? extends Status> statuses) {}
            public java.util.List<Status> getCopyOfStatusList() { return null; }
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
            public void addAll(java.util.Collection<? extends Status> statuses) {}
        };
        resilientStream.addStatus(dummyStatus);
    }

    @Test
    public void setAndGetContextWorks() {
        Context dummyContext = new Context() {
            public String getName() { return "dummy"; }
            public void setName(String name) {}
            public void start() {}
            public void stop() {}
            public boolean isStarted() { return true; }
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
            public java.util.List<Status> getCopyOfStatusList() { return null; }
        };
        resilientStream.setContext(dummyContext);
        assertSame(dummyContext, resilientStream.getContext());
    }
}
