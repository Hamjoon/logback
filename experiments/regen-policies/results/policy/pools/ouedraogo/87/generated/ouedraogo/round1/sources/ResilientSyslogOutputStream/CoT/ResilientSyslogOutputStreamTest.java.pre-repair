package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    // -----------------------------------------------------------------------
    // Helper fields
    // -----------------------------------------------------------------------
    private ServerSocket serverSocket;
    private int syslogPort;
    private String syslogHost = "127.0.0.1";

    // -----------------------------------------------------------------------
    // Test infrastructure
    // -----------------------------------------------------------------------
    @Before
    public void setUp() throws IOException {
        // Open a listening socket on the loop‑back interface.
        // This guarantees that the SyslogOutputStream can create a TCP connection
        // without requiring a real syslog daemon.
        serverSocket = new ServerSocket(0); // 0 => any free port
        syslogPort = serverSocket.getLocalPort();
    }

    @After
    public void tearDown() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    // -----------------------------------------------------------------------
    // 1. Public constructor
    // -----------------------------------------------------------------------
    @Test
    public void constructorCreatesInstanceWhenHostAndPortAreValid() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);
        assertNotNull(ros);
        // internal SyslogOutputStream should be instantiated (presumedClean = true)
        assertTrue(ros.presumedClean);
    }

    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForUnresolvableHost() throws Exception {
        new ResilientSyslogOutputStream("non.existent.host.name", syslogPort);
    }

    @Test(expected = SocketException.class)
    public void constructorThrowsSocketExceptionForInvalidPort() throws Exception {
        // Port numbers must be in the range 0‑65535; using a negative value forces
        // SyslogOutputStream to throw a SocketException.
        new ResilientSyslogOutputStream(syslogHost, -1);
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsNullPointerExceptionWhenHostIsNull() throws Exception {
        new ResilientSyslogOutputStream(null, syslogPort);
    }

    // -----------------------------------------------------------------------
    // 2. toString()
    // -----------------------------------------------------------------------
    @Test
    public void toStringContainsClassNameAndIdentityHashCode() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);
        String s = ros.toString();

        assertThat(s, startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // The part after '@' must be a decimal representation of an int.
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            Integer.parseInt(hashPart);
        } catch (NumberFormatException nfe) {
            fail("Identity hash code part is not a number: " + hashPart);
        }
    }

    // -----------------------------------------------------------------------
    // 3. getDescription()  (package‑private, accessible because test is in same package)
    // -----------------------------------------------------------------------
    @Test
    public void getDescriptionReturnsCorrectFormatting() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);
        String description = ros.getDescription();
        assertEquals("syslog [" + syslogHost + ":" + syslogPort + "]", description);
    }

    // -----------------------------------------------------------------------
    // 4. openNewOutputStream()
    // -----------------------------------------------------------------------
    @Test
    public void openNewOutputStreamCreatesSyslogOutputStreamWithSameHostAndPort() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);
        OutputStream newOs = ros.openNewOutputStream();

        assertTrue(newOs instanceof SyslogOutputStream);
        SyslogOutputStream sos = (SyslogOutputStream) newOs;
        assertEquals(syslogPort, sos.getPort());
        // SyslogOutputStream does not expose host directly; we verify that the
        // stream can be opened without IOException (which would happen if host were wrong).
        sos.close();
    }

    // -----------------------------------------------------------------------
    // 5. Basic write/flush/close behaviour inherited from ResilientOutputStreamBase
    // -----------------------------------------------------------------------
    @Test
    public void writeFlushAndCloseWorkWithoutThrowing() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);

        // Write a single byte
        ros.write('A');
        // Write a byte array
        byte[] data = "Hello".getBytes("UTF-8");
        ros.write(data, 0, data.length);

        // Flush – should not throw
        ros.flush();

        // Close – should close underlying SyslogOutputStream without exception
        ros.close();

        // After close, further writes should raise IOException (as per OutputStream contract)
        try {
            ros.write('B');
            fail("Expected IOException after close");
        } catch (IOException expected) {
            // Expected path
        }
    }

    // -----------------------------------------------------------------------
    // 6. postIOFailure handling – ensure that calling it does not break the object
    // -----------------------------------------------------------------------
    @Test
    public void postIOFailureMarksStreamAsNotPresumedClean() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(syslogHost, syslogPort);
        assertTrue(ros.presumedClean);

        IOException simulated = new IOException("simulated failure");
        ros.postIOFailure(simulated);

        // The base class flips presumedClean to false on failure.
        assertFalse(ros.presumedClean);
    }
}
