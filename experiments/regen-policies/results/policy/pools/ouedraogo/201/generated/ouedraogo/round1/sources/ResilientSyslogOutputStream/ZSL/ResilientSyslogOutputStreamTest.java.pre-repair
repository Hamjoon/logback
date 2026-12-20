package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.junit.Before;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ResilientSyslogOutputStreamTest {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 514; // standard syslog port – UDP, no server required

    private ResilientSyslogOutputStream resilientStream;

    @Before
    public void setUp() throws Exception {
        // The constructor may throw UnknownHostException or SocketException,
        // but using localhost and a valid UDP port should succeed on any JVM.
        resilientStream = new ResilientSyslogOutputStream(HOST, PORT);
    }

    /**
     * Verify that the constructor correctly initialises the visible fields
     * and the internal state inherited from {@link ResilientOutputStreamBase}.
     */
    @Test
    public void testConstructorInitialisesFields() throws Exception {
        // visible package‑private fields
        assertEquals("host should be stored", HOST, resilientStream.syslogHost);
        assertEquals("port should be stored", PORT, resilientStream.port);

        // the underlying OutputStream must be a SyslogOutputStream
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        Object os = osField.get(resilientStream);
        assertTrue("underlying os must be SyslogOutputStream", os instanceof SyslogOutputStream);

        // the presumedClean flag (protected in the base class) must be true after construction
        Field cleanField = ResilientOutputStreamBase.class.getDeclaredField("presumedClean");
        cleanField.setAccessible(true);
        boolean presumedClean = (boolean) cleanField.get(resilientStream);
        assertTrue("presumedClean should be true after successful construction", presumedClean);
    }

    /**
     * The description string must follow the exact format defined in {@code getDescription()}.
     */
    @Test
    public void testGetDescription() {
        String expected = "syslog [" + HOST + ":" + PORT + "]";
        assertEquals("description must match expected format", expected, resilientStream.getDescription());
    }

    /**
     * The {@code openNewOutputStream()} method should create a brand‑new
     * {@link SyslogOutputStream} that points to the same host/port.
     */
    @Test
    public void testOpenNewOutputStream() throws IOException {
        // The method has package visibility, therefore we can call it directly.
        OutputStream newOs = resilientStream.openNewOutputStream();
        assertNotNull("openNewOutputStream must not return null", newOs);
        assertTrue("must be an instance of SyslogOutputStream", newOs instanceof SyslogOutputStream);

        // Verify that the new stream uses the same port (the host is not exposed by the API,
        // but the port is sufficient for our sanity check).
        int actualPort = ((SyslogOutputStream) newOs).getPort();
        assertEquals("new stream must use the same port", PORT, actualPort);
    }

    /**
     * The {@code toString()} implementation must contain the class name
     * and the identity hash code of the instance.
     */
    @Test
    public void testToStringFormat() {
        String s = resilientStream.toString();
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString must start with the expected prefix", s.startsWith(expectedPrefix));

        // The suffix after '@' should be the identity hash code.
        String hashPart = s.substring(expectedPrefix.length());
        int expectedHash = System.identityHashCode(resilientStream);
        assertEquals("hash code part must match System.identityHashCode()", Integer.toString(expectedHash), hashPart);
    }

    /**
     * Basic write/flush/close workflow must not raise any exception.
     */
    @Test
    public void testWriteFlushCloseWorkflow() throws IOException {
        byte[] payload = "Test message for syslog".getBytes("UTF-8");

        // write the whole array
        resilientStream.write(payload);
        // write a sub‑range
        resilientStream.write(payload, 5, 10);
        // write a single byte
        resilientStream.write('A');

        // flush – SyslogOutputStream may throw IOException if the socket is broken;
        // the resilient wrapper should swallow it and keep the stream usable.
        resilientStream.flush();

        // close – should be safe to call multiple times
        resilientStream.close();
    }

    /**
     * After closing the stream, any further write operation should result in an {@link IOException}.
     * This behaviour is defined by {@link java.io.OutputStream} and is preserved by
     * {@link ResilientOutputStreamBase}.
     */
    @Test(expected = IOException.class)
    public void testWriteAfterCloseThrowsException() throws IOException {
        resilientStream.close();
        resilientStream.write('X'); // should throw
    }

    /**
     * Simulate an I/O failure using {@code postIOFailure} and verify that the stream recovers
     * by opening a fresh {@link SyslogOutputStream}.  The recovery is observable by checking that
     * the internal {@code os} reference changes after the failure.
     */
    @Test
    public void testPostIOFailureTriggersRecovery() throws Exception {
        // Capture the original underlying OutputStream
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        Object originalOs = osField.get(resilientStream);

        // Force a failure
        resilientStream.postIOFailure(new IOException("simulated failure"));

        // The implementation of ResilientOutputStreamBase lazily opens a new stream on the next write.
        // Trigger a write to cause the lazy re‑initialisation.
        resilientStream.write('R');

        Object recoveredOs = osField.get(resilientStream);
        assertNotSame("Underlying OutputStream should be replaced after a failure", originalOs, recoveredOs);
        assertTrue("Recovered OutputStream must be a SyslogOutputStream", recoveredOs instanceof SyslogOutputStream);
    }

    /**
     * Verify that adding and removing a {@link RecoveryListener} does not throw.
     * Since the concrete listener implementation is not part of the public API,
     * we use a minimal anonymous implementation.
     */
    @Test
    public void testRecoveryListenerAddRemove() {
        RecoveryListener listener = new RecoveryListener() {
            @Override public void addError(String msg) {}
            @Override public void addInfo(String msg) {}
            @Override public void addWarn(String msg) {}
            @Override public void addStatus(Status status) {}
        };
        // No exception should be thrown
        resilientStream.addRecoveryListener(listener);
        resilientStream.removeRecoveryListener(listener);
    }
}
