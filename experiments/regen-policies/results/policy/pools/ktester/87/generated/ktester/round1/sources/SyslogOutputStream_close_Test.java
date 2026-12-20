package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_close_Test {

    private SyslogOutputStream sos;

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

    @Test
    @DisplayName("Both fields non‑null → close() clears them")
    void closeClearsBothFieldsWhenPreviouslySet() throws Exception {
        // Arrange: set both private fields to non‑null values via reflection.
        InetAddress addr = InetAddress.getByName("localhost");
        DatagramSocket ds = mock(DatagramSocket.class);
        setPrivateField(sos, "address", addr);
        setPrivateField(sos, "ds", ds);
        // Act
        sos.close();
        // Assert: both fields must be null.
        assertNull(getPrivateField(sos, "address"), "address field should be null after close()");
        assertNull(getPrivateField(sos, "ds"), "ds field should be null after close()");
    }

    @Test
    @DisplayName("Fields already null → close() is safe")
    void closeWhenFieldsAlreadyNull() throws Exception {
        // Preconditions: freshly constructed instance already has null fields.
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
        // Act & Assert: close() must not throw and fields stay null.
        assertDoesNotThrow(() -> sos.close(), "close() on already‑null fields should not throw");
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("Idempotent close() – second invocation leaves fields null")
    void closeIsIdempotent() throws Exception {
        // Arrange: set both fields to non‑null.
        InetAddress addr = InetAddress.getByName("localhost");
        DatagramSocket ds = mock(DatagramSocket.class);
        setPrivateField(sos, "address", addr);
        setPrivateField(sos, "ds", ds);
        // First close.
        sos.close();
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
        // Second close – should be a no‑op and not throw.
        assertDoesNotThrow(() -> sos.close(), "Second close() should not throw");
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("Only address non‑null → close() clears both fields")
    void closeClearsAddressOnly() throws Exception {
        // Arrange: only address is set.
        InetAddress addr = InetAddress.getByName("localhost");
        setPrivateField(sos, "address", addr);
        // ds remains null.
        // Act
        sos.close();
        // Assert
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("Only DatagramSocket non‑null → close() clears both fields")
    void closeClearsDatagramSocketOnly() throws Exception {
        // Arrange: only ds is set.
        DatagramSocket ds = mock(DatagramSocket.class);
        setPrivateField(sos, "ds", ds);
        // address remains null.
        // Act
        sos.close();
        // Assert
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("close() does NOT invoke DatagramSocket.close()")
    void closeDoesNotCloseUnderlyingSocket() throws Exception {
        // Arrange: inject a mock DatagramSocket.
        DatagramSocket ds = mock(DatagramSocket.class);
        setPrivateField(sos, "ds", ds);
        setPrivateField(sos, "address", InetAddress.getByName("localhost"));
        // Act
        sos.close();
        // Assert: the mock's close() method was never called.
        verify(ds, never()).close();
        // Also ensure the reference was cleared.
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("Concurrent close() invocations – fields end up null, no exception")
    void closeConcurrentInvocations() throws Exception {
        // Arrange: both fields non‑null.
        InetAddress addr = InetAddress.getByName("localhost");
        DatagramSocket ds = mock(DatagramSocket.class);
        setPrivateField(sos, "address", addr);
        setPrivateField(sos, "ds", ds);
        // Use two threads that call close() simultaneously.
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> task = () -> {
            // wait for the signal to start
            startLatch.await();
            sos.close();
            return null;
        };
        Future<Void> f1 = executor.submit(task);
        Future<Void> f2 = executor.submit(task);
        // Release both threads.
        startLatch.countDown();
        // Wait for completion and ensure no exception escaped.
        assertDoesNotThrow(() -> {
            f1.get(2, TimeUnit.SECONDS);
            f2.get(2, TimeUnit.SECONDS);
        }, "Concurrent close() calls should not throw");
        // Assert final state.
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
        executor.shutdownNow();
    }
}
