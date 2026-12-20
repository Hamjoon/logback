package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ResilientSyslogOutputStream}.
 *
 * The tests focus on the behaviour that can be exercised without requiring a real
 * syslog server.  They verify:
 * <ul>
 *   <li>Construction with a valid host/port does not throw.</li>
 *   <li>Construction with an invalid host throws {@link UnknownHostException}.</li>
 *   <li>{@link ResilientSyslogOutputStream#getDescription()} returns the expected string.</li>
 *   <li>{@link ResilientSyslogOutputStream#openNewOutputStream()} returns a fresh {@link SyslogOutputStream}
 *       configured with the same host and port.</li>
 *   <li>{@link ResilientSyslogOutputStream#toString()} follows the documented format.</li>
 *   <li>Basic write/flush operations delegate to the underlying stream without raising unexpected exceptions.</li>
 * </ul>
 *
 * All tests are written using JUnit 4 and rely only on the public API shown in the
 * supplied source code and its immediate dependencies.
 */
public class ResilientSyslogOutputStreamTest {

    /**
     * Helper that creates a {@link ResilientSyslogOutputStream} targeting the local host.
     * The chosen port (5140) is unlikely to be in use on a CI machine but does not need
     * a listening syslog daemon – the constructor only creates a socket, it does not
     * attempt a connection.
     */
    private ResilientSyslogOutputStream createLocalInstance() throws Exception {
        // “localhost” always resolves; 5140 is an arbitrary non‑privileged port.
        return new ResilientSyslogOutputStream("localhost", 5140);
    }

    @Test
    public void constructorWithValidHostAndPortDoesNotThrow() throws Exception {
        // No exception means the test passes.
        ResilientSyslogOutputStream ros = createLocalInstance();
        assertNotNull("Instance should be created", ros);
        // Verify that the description reflects the supplied arguments.
        assertEquals("syslog [localhost:5140]", ros.getDescription());
        // Clean up.
        ros.close();
    }

    @Test(expected = UnknownHostException.class)
    public void constructorWithInvalidHostThrowsUnknownHostException() throws Exception {
        // “nonexistent.invalid.host” is guaranteed not to resolve.
        new ResilientSyslogOutputStream("nonexistent.invalid.host", 1234);
    }

    @Test
    public void getDescriptionProducesCorrectString() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("myhost.example", 9999);
        String description = ros.getDescription();
        assertEquals("syslog [myhost.example:9999]", description);
        ros.close();
    }

    @Test
    public void openNewOutputStreamReturnsFreshSyslogOutputStream() throws Exception {
        ResilientSyslogOutputStream ros = createLocalInstance();

        // The method is package‑private; we are in the same package, so we can call it directly.
        OutputStream newOs = ros.openNewOutputStream();

        assertNotNull("openNewOutputStream should not return null", newOs);
        assertTrue("Returned stream must be a SyslogOutputStream",
                newOs instanceof SyslogOutputStream);

        SyslogOutputStream syslogOs = (SyslogOutputStream) newOs;
        assertEquals("Port of the new SyslogOutputStream must match the constructor argument",
                5140, syslogOs.getPort());

        // Clean up both streams.
        newOs.close();
        ros.close();
    }

    @Test
    public void toStringFollowsExpectedPattern() throws Exception {
        ResilientSyslogOutputStream ros = createLocalInstance();
        String s = ros.toString();

        // Expected format: c.q.l.c.recovery.ResilientSyslogOutputStream@<identityHashCode>
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString should start with the fully‑qualified class name and '@'",
                s.startsWith(expectedPrefix));

        String hashPart = s.substring(expectedPrefix.length());
        // The hash part should be a decimal integer (the identity hash code).
        assertThat("Identity hash code part should be numeric",
                hashPart, Matchers.matchesPattern("\\d+"));

        ros.close();
    }

    @Test
    public void writeAndFlushDelegateToUnderlyingStreamWithoutException() throws Exception {
        ResilientSyslogOutputStream ros = createLocalInstance();

        // Write a small payload.
        byte[] payload = "test".getBytes("UTF-8");
        ros.write(payload);
        ros.flush();

        // If no exception is thrown, the delegation succeeded.
        // There is no observable side‑effect we can assert without a real syslog server.
        ros.close();
    }

    @Test
    public void writeSingleByteDelegation() throws Exception {
        ResilientSyslogOutputStream ros = createLocalInstance();

        // Write a single byte (the ASCII code for 'A')
        ros.write('A');
        ros.flush();

        // Again, success is the absence of an exception.
        ros.close();
    }
}
