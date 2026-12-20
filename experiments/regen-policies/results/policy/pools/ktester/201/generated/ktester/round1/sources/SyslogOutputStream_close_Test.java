package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.lang.reflect.Field;

class SyslogOutputStream_close_Test {

    private SyslogOutputStream sos;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Construct a stream that points to localhost on a non‑privileged port.
        // The constructor is assumed to exist (host, port).
        sos = new SyslogOutputStream("localhost", 514);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the socket.
        if (sos != null) {
            sos.close();
        }
        sos = null;
    }

    /**
     * Returns the value of a private field using reflection.
     */
    private Object getPrivateField(String name) throws ReflectiveOperationException {
        Field f = SyslogOutputStream.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(sos);
    }

    /**
     * Asserts that the given private field is {@code null}.
     */
    private void assertFieldIsNull(String fieldName) throws ReflectiveOperationException {
        assertNull(getPrivateField(fieldName), "Expected private field '" + fieldName + "' to be null after close()");
    }

    /**
     * Asserts that the given private field is not {@code null}.
     */
    private void assertFieldIsNotNull(String fieldName) throws ReflectiveOperationException {
        assertNotNull(getPrivateField(fieldName), "Expected private field '" + fieldName + "' to be non‑null before close()");
    }

    @Test
    void closeShouldNullifyResources_andSubsequentWriteFails() throws IOException {
        // Sanity check: writing before close should not throw NPE.
        assertDoesNotThrow(() -> sos.write(0));
        // Invoke the method under test.
        sos.close();
        // After close, any attempt to write must fail because the internal
        // DatagramSocket (and address) have been cleared.
        assertThrows(NullPointerException.class, () -> sos.write(0));
    }

    @Test
    void closeCanBeCalledMultipleTimesWithoutException() {
        // First close – should succeed.
        assertDoesNotThrow(() -> sos.close());
        // Second close – the implementation simply nulls the fields again,
        // which must not raise an exception.
        assertDoesNotThrow(() -> sos.close());
    }

    /**
     * Group: closeResetsInternalState
     *
     * Verify that the internal fields {@code address} and {@code ds}
     * are cleared after invoking {@code close()}.
     */
    @Test
    void closeResetsInternalState_usingReflection() throws ReflectiveOperationException {
        // Pre‑condition: fields should be initialised by the constructor.
        assertFieldIsNotNull("address");
        assertFieldIsNotNull("ds");
        // Action: close the stream.
        sos.close();
        // Post‑condition: both fields must be null.
        assertFieldIsNull("address");
        assertFieldIsNull("ds");
    }

    /**
     * Group: closeResetsInternalState
     *
     * Ensure that calling {@code close()} on a freshly created instance
     * does not throw any exception.
     */
    @Test
    void closeOnFreshInstanceDoesNotThrow() {
        assertDoesNotThrow(() -> sos.close(), "close() should be safe to call on a newly created instance");
    }

    /**
     * Group: closeIsIdempotent
     *
     * The method should be safe to call multiple times – the internal state
     * stays null and no exception is raised.
     */
    @Test
    void closeIsIdempotent_multipleCalls() throws ReflectiveOperationException {
        // First call – normal behaviour.
        assertDoesNotThrow(() -> sos.close());
        assertFieldIsNull("address");
        assertFieldIsNull("ds");
        // Second call – should be a no‑op and not throw.
        assertDoesNotThrow(() -> sos.close());
        // Fields must still be null.
        assertFieldIsNull("address");
        assertFieldIsNull("ds");
    }

    /**
     * Group: closeAfterWriteDoesNotAffectSubsequentOperations
     *
     * After a successful write, closing the stream must render it unusable.
     * The subsequent write should fail with {@link NullPointerException}.
     */
    @Test
    void writeAfterCloseThrowsNPE() throws IOException {
        // Write a single byte – this should succeed because the socket is alive.
        assertDoesNotThrow(() -> sos.write(0));
        // Close the stream.
        sos.close();
        // Any further write must fail due to cleared internal resources.
        assertThrows(NullPointerException.class, () -> sos.write(0), "write(int) after close() should throw NullPointerException");
    }

    /**
     * Group: closeAfterWriteDoesNotAffectSubsequentOperations
     *
     * After closing, calling {@code flush()} must also fail because the
     * underlying {@link DatagramSocket} reference is null.
     */
    @Test
    void flushAfterCloseThrowsNPE() throws IOException {
        // Ensure the stream works before closing.
        assertDoesNotThrow(() -> sos.flush());
        // Close the stream.
        sos.close();
        // Flush should now throw NPE.
        assertThrows(NullPointerException.class, () -> sos.flush(), "flush() after close() should throw NullPointerException");
    }

    /**
     * Parameterised test that combines the two post‑close failure scenarios
     * (write and flush) to demonstrate the same expected behaviour.
     */
//     @ParameterizedTest
//     @EnumSource(value = PostCloseOperation.class)
//     void postCloseOperationsThrowNPE(PostCloseOperation op) throws IOException {
//         // Close the stream first.
//         sos.close();
//         // Execute the selected operation and verify NPE.
//         switch(op) {
//             case WRITE:
//                 assertThrows(NullPointerException.class, () -> sos.write(1));
//                 break;
//             case FLUSH:
//                 assertThrows(NullPointerException.class, () -> sos.flush());
//                 break;
//         }
//     }
}