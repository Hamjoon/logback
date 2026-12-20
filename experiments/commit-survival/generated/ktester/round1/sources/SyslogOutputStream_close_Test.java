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
import java.util.concurrent.CountDownLatch;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_close_Test {

    private SyslogOutputStream sos;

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

    @Test
    @DisplayName("close() should not throw and should nullify internal resources")
    void closeDoesNotThrow() {
        assertDoesNotThrow(() -> sos.close(), "Calling close() on a freshly created SyslogOutputStream should not throw any exception");
    }

    @Test
    @DisplayName("write after close() should fail with NullPointerException")
    void writeAfterCloseThrows() throws Exception {
        // First close the stream
        sos.close();
        // After close, any write operation should fail because the internal DatagramSocket is null.
        // The concrete implementation of write(int) in SyslogOutputStream dereferences the socket,
        // which results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> sos.write(0), "Writing to a SyslogOutputStream after it has been closed should throw NullPointerException");
    }

    @Test
    @DisplayName("close() nullifies both address and ds when they are initially non‑null")
    void closeNullifiesBothFieldsWhenNonNull() throws Exception {
        // Arrange: inject mock objects into the private fields
        InetAddress mockAddress = mock(InetAddress.class);
        DatagramSocket mockSocket = mock(DatagramSocket.class);
        setPrivateField(sos, "address", mockAddress);
        setPrivateField(sos, "ds", mockSocket);
        // Act
        sos.close();
        // Assert: both fields must be null
        assertNull(getPrivateField(sos, "address"), "address field should be null after close()");
        assertNull(getPrivateField(sos, "ds"), "ds field should be null after close()");
    }

    @Test
    @DisplayName("close() is idempotent – second invocation leaves fields null and throws no exception")
    void closeIsIdempotent() throws Exception {
        // First close – fields become null
        sos.close();
        // Verify they are null
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
        // Second close – should not throw and fields stay null
        assertDoesNotThrow(() -> sos.close(), "Second close() invocation must not throw");
        assertNull(getPrivateField(sos, "address"), "address should remain null after second close()");
        assertNull(getPrivateField(sos, "ds"), "ds should remain null after second close()");
    }

    @Test
    @DisplayName("close() does not declare or throw any checked exceptions")
    void closeDoesNotThrowCheckedExceptions() {
        // The method signature does not declare any checked exceptions.
        // Simply invoking it is enough to verify this contract.
        assertDoesNotThrow(() -> sos.close(), "close() must complete normally without throwing checked exceptions");
    }

    @Test
    @DisplayName("close() nullifies address when ds is already null")
    void closeWhenDsAlreadyNull() throws Exception {
        InetAddress mockAddress = mock(InetAddress.class);
        setPrivateField(sos, "address", mockAddress);
        // explicit for clarity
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
        // Pre‑populate both fields with mocks to make the test realistic
        setPrivateField(sos, "address", mock(InetAddress.class));
        setPrivateField(sos, "ds", mock(DatagramSocket.class));
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable closeTask = () -> {
            try {
                // wait for the go‑signal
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
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(2, java.util.concurrent.TimeUnit.SECONDS), "Both close() threads should finish within timeout");
        // Verify final state
        assertNull(getPrivateField(sos, "address"));
        assertNull(getPrivateField(sos, "ds"));
    }

    @Test
    @DisplayName("write(int) after close() throws NullPointerException (socket cleared)")
    void writeAfterCloseThrowsNPE() throws Exception {
        // Ensure fields are non‑null before closing
        setPrivateField(sos, "address", mock(InetAddress.class));
        setPrivateField(sos, "ds", mock(DatagramSocket.class));
        // Close the stream
        sos.close();
        // The write should now fail because ds is null
        assertThrows(NullPointerException.class, () -> sos.write(123), "write(int) after close() must throw NullPointerException");
    }

    @Test
    @DisplayName("close() on a never‑initialized instance leaves fields null and throws nothing")
    void closeOnNeverInitializedInstance() throws Exception {
        // Create a new instance but do NOT invoke any method that would initialise fields.
        SyslogOutputStream fresh = new SyslogOutputStream("localhost", 514);
        // Verify initial state via reflection (both should be null according to constructor behaviour)
        assertNull(getPrivateField(fresh, "address"));
        assertNull(getPrivateField(fresh, "ds"));
        // Close it
        assertDoesNotThrow(fresh::close, "close() on a never‑initialized instance must not throw");
        // State must still be null
        assertNull(getPrivateField(fresh, "address"));
        assertNull(getPrivateField(fresh, "ds"));
    }
}
