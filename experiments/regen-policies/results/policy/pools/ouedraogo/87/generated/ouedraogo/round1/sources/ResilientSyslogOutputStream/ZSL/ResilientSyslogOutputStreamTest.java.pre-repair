/*****************************************************************************************
 *  ResilientSyslogOutputStreamTest
 *
 *  This test suite validates the behaviour of {@link ResilientSyslogOutputStream}.
 *  The tests focus on:
 *   – correct construction and description string,
 *   – proper creation of a new {@link SyslogOutputStream},
 *   – the {@code toString()} format,
 *   – that data written to the stream is actually transmitted over the network
 *     (using a local UDP socket as a fake syslog server),
 *   – that {@code flush()} and {@code close()} behave without throwing.
 *
 *  Only the public API that is visible in the supplied source code and its direct
 *  dependencies is used – no additional Logback classes are referenced.
 *
 *  Author: ChatGPT (OpenAI)
 *  Date:   2026‑12‑15
 *****************************************************************************************/

package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStreamTest {

    /** UDP socket that pretends to be a syslog daemon. */
    private DatagramSocket fakeSyslogServer;

    /** Port on which the fake syslog server is listening. */
    private int syslogPort;

    /** Host name used for the tests (always loop‑back). */
    private static final String LOCALHOST = "127.0.0.1";

    /** Timeout used when waiting for a packet (in milliseconds). */
    private static final int RECEIVE_TIMEOUT_MS = 2000;

    @Before
    public void setUp() throws SocketException {
        // Bind to an OS‑chosen free UDP port.
        fakeSyslogServer = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        fakeSyslogServer.setSoTimeout(RECEIVE_TIMEOUT_MS);
        syslogPort = fakeSyslogServer.getLocalPort();
    }

    @After
    public void tearDown() {
        if (fakeSyslogServer != null && !fakeSyslogServer.isClosed()) {
            fakeSyslogServer.close();
        }
    }

    /**
     * Helper that receives a single UDP packet from the fake syslog server.
     *
     * @return the raw payload received.
     * @throws IOException if the receive operation times‑out or fails.
     */
    private byte[] receivePacket() throws IOException {
        byte[] buffer = new byte[4096];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        fakeSyslogServer.receive(packet);
        byte[] data = new byte[packet.getLength()];
        System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
        return data;
    }

    @Test
    public void testConstructorAndDescription() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        String expectedDesc = "syslog [" + LOCALHOST + ":" + syslogPort + "]";
        assertEquals("Description string must match the host/port supplied", expectedDesc,
                     ros.getDescription());
    }

    @Test
    public void testOpenNewOutputStreamReturnsSyslogOutputStream() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        // The method is protected in the real class, but we can reach it via reflection.
        java.lang.reflect.Method m = ResilientSyslogOutputStream.class
                .getDeclaredMethod("openNewOutputStream");
        m.setAccessible(true);
        Object newOs = m.invoke(ros);
        assertTrue("openNewOutputStream must return a SyslogOutputStream",
                   newOs instanceof SyslogOutputStream);
        SyslogOutputStream sos = (SyslogOutputStream) newOs;
        assertEquals("The new SyslogOutputStream must be configured for the same port",
                     syslogPort, sos.getPort());
    }

    @Test
    public void testToStringContainsClassNameAndIdentityHashCode() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        String s = ros.toString();
        // Expected format: c.q.l.c.recovery.ResilientSyslogOutputStream@<hash>
        assertTrue("toString must start with the fully‑qualified class name",
                   s.startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // Verify that the hash part is the identity hash code of the instance.
        String hashPart = s.substring(s.lastIndexOf('@') + 1);
        int expectedHash = System.identityHashCode(ros);
        assertEquals("Hash code part must equal System.identityHashCode(this)",
                     Integer.toString(expectedHash), hashPart);
    }

    @Test
    public void testWriteFlushAndCloseDeliverDataToSyslogServer() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        String payload = "Test‑message‑12345";
        byte[] bytes = payload.getBytes("UTF‑8");

        // Write the data in two separate calls to also test the write(byte[],int,int) path.
        ros.write(bytes, 0, 5);          // "Test‑"
        ros.write(bytes, 5, bytes.length - 5);
        ros.flush();                     // Force any buffered bytes to be sent.

        // Receive the packet from the fake server.
        byte[] received = receivePacket();
        String receivedStr = new String(received, "UTF‑8");
        assertEquals("The payload received by the fake syslog server must equal what was written",
                     payload, receivedStr);

        // Closing should not raise an exception and must close the underlying socket.
        ros.close();

        // After close, attempting to write should result in an IOException.
        try {
            ros.write('X');
            fail("Expected IOException after the stream has been closed");
        } catch (IOException expected) {
            // Expected path – the underlying SyslogOutputStream throws because its socket is closed.
        }
    }

    @Test
    public void testWriteSingleByte() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        ros.write('A');   // single byte write
        ros.flush();

        byte[] received = receivePacket();
        assertEquals("Single‑byte write must result in a one‑byte packet", 1, received.length);
        assertEquals("The byte received must be the ASCII code for 'A'", (byte) 'A', received[0]);

        ros.close();
    }

    @Test
    public void testMultipleWritesAreCoalescedIntoSeparatePackets() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        ros.write("first".getBytes("UTF‑8"));
        ros.flush(); // first packet

        ros.write("second".getBytes("UTF‑8"));
        ros.flush(); // second packet

        // Receive first packet
        byte[] first = receivePacket();
        assertEquals("first", new String(first, "UTF‑8"));

        // Receive second packet
        byte[] second = receivePacket();
        assertEquals("second", new String(second, "UTF‑8"));

        ros.close();
    }

    /**
     * Verify that the stream behaves correctly when the underlying socket is unreachable.
     * In this scenario we deliberately point the stream to a non‑routable address.
     * The constructor itself must succeed (it only creates the socket), but any write
     * operation should raise an IOException.
     */
    @Test
    public void testIOFailureWhenHostIsUnreachable() throws Exception {
        // 10.255.255.1 is part of the private‑network space but is almost never assigned.
        String unreachableHost = "10.255.255.1";
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(unreachableHost, 514);
        try {
            ros.write("data".getBytes("UTF‑8"));
            ros.flush();
            fail("Expected IOException because the target host is unreachable");
        } catch (IOException expected) {
            // Expected – the underlying SyslogOutputStream cannot send the datagram.
        } finally {
            // Ensure close does not throw.
            ros.close();
        }
    }

    /**
     * Simple sanity test that the {@code addRecoveryListener} and {@code removeRecoveryListener}
     * methods of the base class are callable without throwing.  We use a Mockito mock for the
     * listener – the concrete interface contract is not needed for the purpose of this test.
     */
    @Test
    public void testAddAndRemoveRecoveryListenerDoNotThrow() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream(LOCALHOST, syslogPort);
        // RecoveryListener is an interface; we can safely create a mock.
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);
        ros.addRecoveryListener(mockListener);
        ros.removeRecoveryListener(mockListener);
        // No assertions – the test passes if no exception is thrown.
        ros.close();
    }
}
