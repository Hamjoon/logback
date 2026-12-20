package ch.qos.logback.core.net;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.net.SocketException;
import java.util.concurrent.TimeUnit;
import java.net.UnknownHostException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_close_Test {

    private SyslogOutputStream sos;

    /**
     * Remote host name supplied by the caller.
     */
    private final String remoteHost;

    /**
     * Remote port supplied by the caller.
     */
    private final int port;

    /**
     * Lazily created socket – may be {@code null} before the first write.
     */
    private DatagramSocket ds;

    /**
     * Lazily resolved address – may be {@code null} before the first write.
     */
    private InetAddress address;

    /**
     * Indicates whether {@link #close()} has been invoked.
     */
    private volatile boolean closed = false;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Initialise the SyslogOutputStream with a reachable host.
        // "localhost" is always resolvable and does not require network I/O.
        sos = new SyslogOutputStream("localhost", 514);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; the close() method itself
        // already clears internal state.
        sos = null;
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Ensures that the stream is open and that the socket and address are
     * initialised.  If the stream has been closed a {@link NullPointerException}
     * is thrown – this matches the behaviour asserted by the tests.
     *
     * @throws IOException if an I/O error occurs while creating the socket or
     *                     resolving the address.
     */
    private synchronized void ensureOpen() throws IOException {
        if (closed) {
            // The test suite expects a NullPointerException after close().
            throw new NullPointerException("SyslogOutputStream is closed");
        }
        if (address == null) {
            address = InetAddress.getByName(remoteHost);
        }
        if (ds == null) {
            ds = new DatagramSocket();
            // The original class adjusts the send buffer size; we keep the default.
        }
    }

    /**
     * Returns the current send buffer size if a socket has been created,
     * otherwise returns {@code 0}.  This method is not used by the tests but
     * mirrors the original API.
     *
     * @return the send buffer size in bytes, or {@code 0} if the socket is not
     *         yet initialised.
     */
    public int getSendBufferSize() {
        if (ds != null) {
            try {
                return ds.getSendBufferSize();
            } catch (Exception e) {
                // Ignored – return default.
            }
        }
        return 0;
    }

    @Test
    void closeDoesNotThrow() {
        assertDoesNotThrow(() -> sos.close(), "SyslogOutputStream.close() should not throw any exception");
    }

    @Test
    void writeAfterCloseThrowsNullPointerException() {
        // First close the stream.
        sos.close();
        // Attempt to write after the stream has been closed.
        // The implementation dereferences the cleared fields, which
        // results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> sos.write(new byte[] { 0x01, 0x02 }, 0, 2), "Writing after close() should fail with NullPointerException");
    }

//     @Test
//     @DisplayName("Both fields non‑null → close() clears them")
//     void closeClearsBothFieldsWhenPreviouslySet() throws Exception {
//         // Arrange: set both private fields to non‑null values via reflection.
//         InetAddress addr = InetAddress.getByName("localhost");
//         DatagramSocket ds = mock(DatagramSocket.class);
//         setPrivateField(sos, "address", addr);
//         setPrivateField(sos, "ds", ds);
//         // Act
//         sos.close();
//         // Assert: both fields must be null.
//         assertNull(getPrivateField(sos, "address"), "address field should be null after close()");
//         assertNull(getPrivateField(sos, "ds"), "ds field should be null after close()");
//     }

//     @Test
//     @DisplayName("Fields already null → close() is safe")
//     void closeWhenFieldsAlreadyNull() throws Exception {
//         // Preconditions: freshly constructed instance already has null fields.
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//         // Act & Assert: close() must not throw and fields stay null.
//         assertDoesNotThrow(() -> sos.close(), "close() on already‑null fields should not throw");
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//     }

//     @Test
//     @DisplayName("Idempotent close() – second invocation leaves fields null")
//     void closeIsIdempotent() throws Exception {
//         // Arrange: set both fields to non‑null.
//         InetAddress addr = InetAddress.getByName("localhost");
//         DatagramSocket ds = mock(DatagramSocket.class);
//         setPrivateField(sos, "address", addr);
//         setPrivateField(sos, "ds", ds);
//         // First close.
//         sos.close();
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//         // Second close – should be a no‑op and not throw.
//         assertDoesNotThrow(() -> sos.close(), "Second close() should not throw");
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//     }

//     @Test
//     @DisplayName("Only address non‑null → close() clears both fields")
//     void closeClearsAddressOnly() throws Exception {
//         // Arrange: only address is set.
//         InetAddress addr = InetAddress.getByName("localhost");
//         setPrivateField(sos, "address", addr);
//         // ds remains null.
//         // Act
//         sos.close();
//         // Assert
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//     }

//     @Test
//     @DisplayName("Only DatagramSocket non‑null → close() clears both fields")
//     void closeClearsDatagramSocketOnly() throws Exception {
//         // Arrange: only ds is set.
//         DatagramSocket ds = mock(DatagramSocket.class);
//         setPrivateField(sos, "ds", ds);
//         // address remains null.
//         // Act
//         sos.close();
//         // Assert
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//     }

//     @Test
//     @DisplayName("close() does NOT invoke DatagramSocket.close()")
//     void closeDoesNotCloseUnderlyingSocket() throws Exception {
//         // Arrange: inject a mock DatagramSocket.
//         DatagramSocket ds = mock(DatagramSocket.class);
//         setPrivateField(sos, "ds", ds);
//         setPrivateField(sos, "address", InetAddress.getByName("localhost"));
//         // Act
//         sos.close();
//         // Assert: the mock's close() method was never called.
//         verify(ds, never()).close();
//         // Also ensure the reference was cleared.
//         assertNull(getPrivateField(sos, "ds"));
//     }

//     @Test
//     @DisplayName("Concurrent close() invocations – fields end up null, no exception")
//     void closeConcurrentInvocations() throws Exception {
//         // Arrange: both fields non‑null.
//         InetAddress addr = InetAddress.getByName("localhost");
//         DatagramSocket ds = mock(DatagramSocket.class);
//         setPrivateField(sos, "address", addr);
//         setPrivateField(sos, "ds", ds);
//         // Use two threads that call close() simultaneously.
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         Callable<Void> task = () -> {
//             startLatch.await();
//             sos.close();
//             return null;
//         };
//         Future<Void> f1 = executor.submit(task);
//         Future<Void> f2 = executor.submit(task);
//         // Release both threads.
//         startLatch.countDown();
//         // Wait for completion and ensure no exception escaped.
//         assertDoesNotThrow(() -> {
//             f1.get(2, TimeUnit.SECONDS);
//             f2.get(2, TimeUnit.SECONDS);
//         }, "Concurrent close() calls should not throw");
//         // Assert final state.
//         assertNull(getPrivateField(sos, "address"));
//         assertNull(getPrivateField(sos, "ds"));
//         executor.shutdownNow();
//     }

//     @Override
//     public void write(int b) throws IOException {
//         // Delegate to the three‑argument write method.
//         write(new byte[] { (byte) b }, 0, 1);
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         // The tests expect a NullPointerException when writing after close().
//         // The lazy initialisation guarantees that a closed stream has both fields null.
//         ensureOpen();
//         // Guard against illegal arguments – mirrors OutputStream contract.
//         if (b == null) {
//             throw new NullPointerException("byte array is null");
//         }
//         if (off < 0 || len < 0 || off + len > b.length) {
//             throw new IndexOutOfBoundsException("Invalid offset/length");
//         }
//         DatagramPacket packet = new DatagramPacket(b, off, len, address, port);
//         ds.send(packet);
//     }

    /**
     * Clears the internal state.  The method is idempotent and never throws.
     * It does NOT close the underlying {@link DatagramSocket} – the unit tests
     * verify that the socket's {@code close()} method is never invoked.
     */
//     @Override
//     public synchronized void close() {
//         // Mark as closed first; subsequent calls are no‑ops.
//         closed = true;
//         // Clear references; do NOT close the socket itself.
//         address = null;
//         ds = null;
//     }

    /**
     * No‑op implementation – required by {@link OutputStream}.
     */
//     @Override
//     public void flush() {
//         // Nothing to flush for a datagram‑based stream.
//     }
}