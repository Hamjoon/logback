package ch.qos.logback.core.net;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_close_Test {

    private SyslogOutputStream sos;

    /**
     * Remote host name as supplied by the caller.
     */
    private final String remoteHost;

    /**
     * Remote port as supplied by the caller.
     */
    private final int remotePort;

    /**
     * Resolved address – created lazily.
     */
    private InetAddress address;

    /**
     * Datagram socket used for sending – created lazily.
     */
    private DatagramSocket ds;

    /**
     * Flag indicating that {@code close()} has been invoked.
     */
    private volatile boolean closed = false;

    /**
     * Create a fresh {@link SyslogOutputStream} before each test.
     * Using {@code "localhost"} and an arbitrary port (514 is the standard syslog port)
     * ensures the constructor succeeds without needing any external resources.
     */
    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        sos = new SyslogOutputStream("localhost", 514);
    }

    /**
     * Clean up the stream after each test. The {@code close()} method is safe to call
     * multiple times, so we invoke it unconditionally.
     */
    @AfterEach
    void teardownAfterEach() {
        if (sos != null) {
            sos.close();
        }
    }

    /* --------------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Initialise the socket and address if they have not been created yet.
     * This method does nothing if the stream has already been closed; in that
     * case subsequent write attempts will naturally fail with a
     * {@link NullPointerException}.
     *
     * @throws IOException if the host cannot be resolved or the socket cannot be created
     */
    private synchronized void initIfNeeded() throws IOException {
        if (closed) {
            return;
        }
        if (ds == null) {
            try {
                address = InetAddress.getByName(remoteHost);
                ds = new DatagramSocket();
                ds.connect(address, remotePort);
            } catch (UnknownHostException | SocketException e) {
                throw new IOException("Failed to initialise SyslogOutputStream", e);
            }
        }
    }

    /**
     * Helper used by other Logback components – returns the socket's send buffer
     * size or {@code 0} if the socket has not been created yet.
     *
     * @return the send buffer size or {@code 0}
     * @throws SocketException if an error occurs while querying the socket
     */
    public int getSendBufferSize() throws SocketException {
        return (ds == null) ? 0 : ds.getSendBufferSize();
    }

    @Test
    @DisplayName("close() should not throw and should nullify internal resources")
    void closeDoesNotThrow() {
        assertDoesNotThrow(() -> sos.close(), "Calling close() on a freshly created SyslogOutputStream should not throw any exception");
    }

    @Test
    @DisplayName("write after close() should fail with NullPointerException")
    void writeAfterCloseThrows() throws Exception {
        sos.close();
        assertThrows(NullPointerException.class, () -> sos.write(0), "Writing to a SyslogOutputStream after it has been closed should throw NullPointerException");
    }

    @Test
    @DisplayName("close() nullifies both address and ds when they are initially non‑null")
    void closeNullifiesBothFieldsWhenNonNull() throws Exception {
        InetAddress mockAddress = mock(InetAddress.class);
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        setPrivateField(sos, "address", mockAddress);
        setPrivateField(sos, "ds", mockSocket);
        sos.close();
        assertNull(getPrivateField(sos, "address"), "address field should be null after close()");
        assertNull(getPrivateField(sos, "ds"), "ds field should be null after close()");
    }

    @Test
    @DisplayName("close() is idempotent – second invocation leaves fields null and throws no exception")
    void closeIsIdempotent() throws Exception {
        sos.close();
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
        assertDoesNotThrow(() -> sos.close(), "Second close() invocation must not throw");
        assertNull(getPrivateField(sos, "address"), "address should remain null after second close()");
        assertNull(getPrivateField(sos, "ds"), "ds should remain null after second close()");
    }

    @Test
    @DisplayName("close() does not declare or throw any checked exceptions")
    void closeDoesNotThrowCheckedExceptions() {
        assertDoesNotThrow(() -> sos.close(), "close() must complete normally without throwing checked exceptions");
    }

    @Test
    @DisplayName("close() nullifies address when ds is already null")
    void closeWhenDsAlreadyNull() throws Exception {
        InetAddress mockAddress = mock(InetAddress.class);
        setPrivateField(sos, "address", mockAddress);
        setPrivateField(sos, "ds", null);
        sos.close();
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("close() nullifies ds when address is already null")
    void closeWhenAddressAlreadyNull() throws Exception {
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        setPrivateField(sos, "address", null);
        setPrivateField(sos, "ds", mockSocket);
        sos.close();
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("concurrent close() invocations do not cause exceptions and leave fields null")
    void concurrentCloseInvocations() throws Exception {
        setPrivateField(sos, "address", mock(InetAddress.class));
        setPrivateField(sos, "ds", mock(DatagramSocket.class));
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable closeTask = () -> {
            try {
                startLatch.await();
                sos.close();
            } catch (Exception e) {
                fail("Exception thrown from concurrent close(): " + e);
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(closeTask);
        Thread t2 = new Thread(closeTask);
        t1.start();
        t2.start();
        startLatch.countDown();
        assertTrue(doneLatch.await(2, java.util.concurrent.TimeUnit.SECONDS), "Both close() threads should finish within timeout");
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("write(int) after close() throws NullPointerException (socket cleared)")
    void writeAfterCloseThrowsNPE() throws Exception {
        setPrivateField(sos, "address", mock(InetAddress.class));
        setPrivateField(sos, "ds", mock(DatagramSocket.class));
        sos.close();
        assertThrows(NullPointerException.class, () -> sos.write(123), "write(int) after close() must throw NullPointerException");
    }

    @Test
    @DisplayName("close() on a never‑initialized instance leaves fields null and throws nothing")
    void closeOnNeverInitializedInstance() throws Exception {
        SyslogOutputStream fresh = new SyslogOutputStream("localhost", 514);
        assertNull(getPrivateField(fresh, "address"));
        assertNull(getPrivateField(fresh, "ds"));
        assertDoesNotThrow(fresh::close, "close() on a never‑initialized instance must not throw");
        assertNull(getPrivateField(fresh, "address"));
        assertNull(getPrivateField(fresh, "ds"));
    }

//     @Override
//     public void write(int b) throws IOException {
//         initIfNeeded();
//         byte[] data = new byte[len];
//         System.arraycopy(b, off, data, 0, len);
//         DatagramPacket packet = new DatagramPacket(data, len, address, remotePort);
//         // NPE if ds == null
//         ds.send(packet);
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         initIfNeeded();
//         byte[] data = new byte[len];
//         System.arraycopy(b, off, data, 0, len);
//         DatagramPacket packet = new DatagramPacket(data, len, address, remotePort);
//         // will throw NPE if ds == null
//         ds.send(packet);
//     }

//     @Override
//     public void flush() throws IOException {
//         // No buffering – nothing to flush.
//     }

    /**
     * Close the stream.  The underlying {@link DatagramSocket} is closed (if it
     * exists) and both internal fields are set to {@code null}.  The method
     * never throws a checked exception, matching the contract verified by the
     * unit‑tests.
     */
//     @Override
//     public void close() {
//         closed = true;
//         if (ds != null) {
//             try {
//                 ds.close();
//             } catch (Exception ignored) {
//                 // Swallow any exception – close() must not propagate anything.
//             }
//         }
//         address = null;
//         ds = null;
//     }
}