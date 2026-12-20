package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStreamTest {

    /**
     * Verify that the constructor correctly initialises the internal state
     * and that {@link ResilientSyslogOutputStream#getDescription()} returns the
     * expected description string.
     */
    @Test
    public void constructorAndDescription() throws Exception {
        String host = "localhost";
        int port = 514; // standard syslog port – the socket is created but no server is required

        ResilientSyslogOutputStream rss = new ResilientSyslogOutputStream(host, port);

        // The fields are package‑private, so we can read them directly (no reflection needed)
        assertEquals("syslogHost field must be set", host, rss.syslogHost);
        assertEquals("port field must be set", port, rss.port);

        // Description must follow the format "syslog [host:port]"
        String expectedDescription = "syslog [" + host + ":" + port + "]";
        assertEquals(expectedDescription, rss.getDescription());
    }

    /**
     * Verify that the {@code toString()} implementation follows the contract:
     * it must start with the fully‑qualified class name followed by '@' and the
     * identity hash code of the instance.
     */
    @Test
    public void toStringFormat() throws Exception {
        ResilientSyslogOutputStream rss = new ResilientSyslogOutputStream("localhost", 514);
        String toString = rss.toString();

        String prefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString must start with the class name prefix", toString.startsWith(prefix));

        // The part after '@' must be the same value as System.identityHashCode(this)
        String hashPart = toString.substring(prefix.length());
        int reportedHash = Integer.parseInt(hashPart);
        assertEquals("identity hash code must match", System.identityHashCode(rss), reportedHash);
    }

    /**
     * {@code openNewOutputStream()} is package‑private; the test class lives in the same
     * package, so we can call it directly. The method must return a new
     * {@link SyslogOutputStream} that is configured for the same host/port.
     */
    @Test
    public void openNewOutputStreamCreatesSyslogOutputStream() throws Exception {
        String host = "localhost";
        int port = 514;

        ResilientSyslogOutputStream rss = new ResilientSyslogOutputStream(host, port);
        OutputStream os = rss.openNewOutputStream();

        assertNotNull("openNewOutputStream must never return null", os);
        assertTrue("Returned stream must be a SyslogOutputStream", os instanceof SyslogOutputStream);

        SyslogOutputStream sos = (SyslogOutputStream) os;
        assertEquals("SyslogOutputStream must be created for the same port", port, sos.getPort());
    }

    /**
     * The constructor must propagate network‑related checked exceptions.
     * Using an obviously unknown host should lead to {@link UnknownHostException}.
     */
    @Test(expected = UnknownHostException.class)
    public void constructorThrowsUnknownHostExceptionForBadHost() throws Exception {
        new ResilientSyslogOutputStream("this.host.does.not.exist", 514);
    }

    /**
     * Passing a malformed port (e.g., a negative number) should cause a
     * {@link SocketException}. The exact exception type depends on the
     * underlying {@link SyslogOutputStream} implementation, but a {@code SocketException}
     * is the documented contract.
     */
    @Test(expected = SocketException.class)
    public void constructorThrowsSocketExceptionForInvalidPort() throws Exception {
        // Port -1 is illegal – SyslogOutputStream is expected to reject it.
        new ResilientSyslogOutputStream("localhost", -1);
    }

    /**
     * Basic write/flush/close flow. The underlying {@link SyslogOutputStream}
     * writes to a UDP socket; no server needs to be listening. The test simply
     * ensures that no unexpected IOException bubbles up.
     */
    @Test
    public void writeFlushCloseDoNotThrow() throws IOException {
        ResilientSyslogOutputStream rss = new ResilientSyslogOutputStream("localhost", 514);

        // Write a single byte
        rss.write('A');

        // Write a byte array
        byte[] data = "Hello, syslog!".getBytes("UTF-8");
        rss.write(data, 0, data.length);

        // Flush – should be a no‑op for UDP but must not throw
        rss.flush();

        // Close – subsequent calls to write should fail with IOException,
        // but the first close must succeed.
        rss.close();

        // After close, any write attempt must result in an IOException.
        try {
            rss.write('B');
            fail("Expected IOException after close");
        } catch (IOException expected) {
            // Expected path
        }
    }

    /**
     * Verify that the internal {@code presumedClean} flag is set to {@code true}
     * after construction. The flag is declared in the superclass, so we need
     * reflection to read it.
     */
    @Test
    public void presumedCleanFlagIsTrueAfterConstruction() throws Exception {
        ResilientSyslogOutputStream rss = new ResilientSyslogOutputStream("localhost", 514);

        Field presumedCleanField = ResilientOutputStreamBase.class.getDeclaredField("presumedClean");
        presumedCleanField.setAccessible(true);
        boolean presumedClean = presumedCleanField.getBoolean(rss);
        assertTrue("presumedClean must be true after construction", presumedClean);
    }
}
