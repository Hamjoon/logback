package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    /**
     * Verify that a normal construction creates a functional instance.
     * The constructor should initialise the underlying {@link SyslogOutputStream}
     * and set the internal state to “presumed clean”.
     */
    @Test
    public void testNormalConstruction() throws Exception {
        // use localhost – most environments have this address resolved
        // port 514 is the standard syslog UDP port; the stream does not require a listening server
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("localhost", 514);

        // description must match the format defined in getDescription()
        assertEquals("syslog [localhost:514]", ros.getDescription());

        // openNewOutputStream must return a brand‑new SyslogOutputStream with the same host/port
        OutputStream newOs = ros.openNewOutputStream();
        assertThat(newOs, instanceOf(SyslogOutputStream.class));
        assertEquals(514, ((SyslogOutputStream) newOs).getPort());

        // toString must contain the class name and the identity hash code of the instance
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@"
                + System.identityHashCode(ros);
        assertEquals(expectedPrefix, ros.toString());
    }

    /**
     * The constructor must propagate {@link UnknownHostException} when the host cannot be resolved.
     */
    @Test(expected = UnknownHostException.class)
    public void testConstructorWithUnknownHost() throws Exception {
        new ResilientSyslogOutputStream("nonexistent.invalid.host", 514);
    }

    /**
     * The constructor must propagate {@link SocketException} for illegal port numbers.
     */
    @Test(expected = SocketException.class)
    public void testConstructorWithIllegalPort() throws Exception {
        // negative port numbers are illegal and must cause a SocketException
        new ResilientSyslogOutputStream("localhost", -1);
    }

    /**
     * Verify that {@link #toString()} returns a string that is *exactly* the class name
     * followed by the identity hash code – no extra whitespace or suffixes.
     */
    @Test
    public void testToStringExactFormat() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("127.0.0.1", 514);
        int identity = System.identityHashCode(ros);
        String expected = "c.q.l.c.recovery.ResilientSyslogOutputStream@" + identity;
        assertEquals(expected, ros.toString());
    }

    /**
     * The {@code openNewOutputStream()} method must always create a fresh
     * {@link SyslogOutputStream}.  This test ensures that multiple calls produce
     * distinct objects (i.e. not the same instance cached inside the base class).
     */
    @Test
    public void testOpenNewOutputStreamCreatesNewInstanceEachTime() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("localhost", 514);

        OutputStream first = ros.openNewOutputStream();
        OutputStream second = ros.openNewOutputStream();

        assertThat(first, instanceOf(SyslogOutputStream.class));
        assertThat(second, instanceOf(SyslogOutputStream.class));
        // they must be different objects
        assertNotSame(first, second);
    }

    /**
     * Edge case: passing {@code null} as the host should result in an {@link UnknownHostException}
     * (the underlying {@link SyslogOutputStream} validates the argument).
     */
    @Test(expected = UnknownHostException.class)
    public void testConstructorWithNullHost() throws Exception {
        new ResilientSyslogOutputStream(null, 514);
    }

    /**
     * Verify that calling {@code write(int)} on the resilient stream does not throw
     * any unexpected exception when the underlying syslog destination is reachable.
     * The test writes a single byte and then flushes – this exercises the inherited
     * {@code write(int)} implementation in {@link ResilientOutputStreamBase}.
     */
    @Test
    public void testWriteAndFlush() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("localhost", 514);
        // write a simple ASCII character and flush; any IOException would cause the test to fail
        ros.write('A');
        ros.flush();
        // close to release resources; close may also throw IOException which we let JUnit surface
        ros.close();
    }
}
