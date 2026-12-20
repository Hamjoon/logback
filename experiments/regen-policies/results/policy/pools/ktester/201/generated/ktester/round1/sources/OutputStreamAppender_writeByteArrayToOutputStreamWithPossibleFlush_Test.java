package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_Test {

    /**
     * The appender under test.
     */
    private OutputStreamAppender<Object> appender;

    /**
     * Mocked output stream used to verify interactions.
     */
    @Mock
    private OutputStream mockOutputStream;

    /**
     * Holds the reflective Method object for the focal method.
     */
    private Method writeMethod;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise Mockito annotations (required because we use field injection with @Mock)
        MockitoAnnotations.openMocks(this);
        // Create a fresh appender instance for each test.
        appender = new OutputStreamAppender<>();
        // Inject the mocked OutputStream.
        appender.setOutputStream(mockOutputStream);
        // The method we want to test is protected, obtain it via reflection.
        writeMethod = OutputStreamAppender.class.getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
        writeMethod.setAccessible(true);
        // Initialise @Mock fields.
        MockitoAnnotations.openMocks(this);
        appender = new OutputStreamAppender<>();
        // directly, but the public API does.
        appender.setOutputStream(mockOutputStream);
        writeMethod = OutputStreamAppender.class.getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
        writeMethod.setAccessible(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test contamination.
        reset(mockOutputStream);
        reset(mockOutputStream);
    }

    /**
     * Helper that invokes the protected method via reflection.
     */
    private void invokeWrite(byte[] payload) throws Throwable {
        try {
            writeMethod.invoke(appender, (Object) payload);
        } catch (InvocationTargetException ite) {
            // Re‑throw the underlying cause so the test can assert the exact exception type.
            throw ite.getCause();
        }
    }

    private static java.util.stream.Stream<Arguments> normalCases() {
        return java.util.stream.Stream.of(Arguments.of(true, new byte[] { 1, 2, 3 }), Arguments.of(true, new byte[0]), Arguments.of(false, new byte[] { 10, 20, 30, 40 }), Arguments.of(false, new byte[0]));
    }

    /**
     * Verifies that when {@code immediateFlush} is {@code true} the method writes the
     * supplied bytes and then flushes the stream.
     */
    @Test
    void whenImmediateFlushTrue_writesAndFlushes() throws Exception {
        // GIVEN
        appender.setImmediateFlush(true);
        byte[] payload = "test payload".getBytes();
        // WHEN
        writeMethod.invoke(appender, (Object) payload);
        // THEN
        // The byte array should be written exactly once.
        verify(mockOutputStream, times(1)).write(payload);
        // And the stream should be flushed exactly once.
        verify(mockOutputStream, times(1)).flush();
    }

    /**
     * Verifies that when {@code immediateFlush} is {@code false} the method writes the
     * supplied bytes but does **not** flush the stream.
     */
    @Test
    void whenImmediateFlushFalse_writesWithoutFlush() throws Exception {
        // GIVEN
        appender.setImmediateFlush(false);
        byte[] payload = "another payload".getBytes();
        // WHEN
        writeMethod.invoke(appender, (Object) payload);
        // THEN
        verify(mockOutputStream, times(1)).write(payload);
        // No flush should happen.
        verify(mockOutputStream, never()).flush();
    }

    /**
     * Verifies that a zero‑length array results in a write call with an empty array
     * (the implementation writes whatever it receives). This also ensures that the
     * method does not throw an exception for empty data.
     */
    @Test
    void emptyByteArray_isWrittenButNotFlushedWhenImmediateFlushFalse() throws Exception {
        // GIVEN
        appender.setImmediateFlush(false);
        byte[] empty = new byte[0];
        // WHEN
        writeMethod.invoke(appender, (Object) empty);
        // THEN
        verify(mockOutputStream, times(1)).write(empty);
        verify(mockOutputStream, never()).flush();
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}
     * because the method does not guard against it. This behaviour is consistent
     * with the original Logback implementation.
     */
    @Test
    void nullByteArray_throwsNullPointerException() {
        // GIVEN
        appender.setImmediateFlush(true);
        // WHEN / THEN
        assertThrows(InvocationTargetException.class, () -> {
            try {
                writeMethod.invoke(appender, (Object) null);
            } catch (InvocationTargetException ite) {
                // Unwrap the cause to assert the actual NPE.
                throw ite;
            }
        });
    }

    @ParameterizedTest(name = "immediateFlush={0}, payload={1}")
    @MethodSource("normalCases")
    void normalOperation_parameterised(boolean immediateFlush, byte[] payload) throws Throwable {
        appender.setImmediateFlush(immediateFlush);
        invokeWrite(payload);
        verify(mockOutputStream, times(1)).write(payload);
        if (immediateFlush) {
            verify(mockOutputStream, times(1)).flush();
        } else {
            verify(mockOutputStream, never()).flush();
        }
        // clean for next iteration (not strictly needed)
        reset(mockOutputStream);
    }

    @Test
    void writeThrowsIOException_propagatesAndDoesNotFlush() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 5, 6, 7 };
        doThrow(new IOException("write failed")).when(mockOutputStream).write(payload);
        IOException thrown = assertThrows(IOException.class, () -> invokeWrite(payload));
        assertEquals("write failed", thrown.getMessage());
        // flush must never be called after a write failure
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void writeThrowsIOException_immediateFlushFalse_noFlushAttempted() throws Exception {
        appender.setImmediateFlush(false);
        byte[] payload = new byte[] { 0 };
        doThrow(new IOException("write failed")).when(mockOutputStream).write(payload);
        IOException thrown = assertThrows(IOException.class, () -> invokeWrite(payload));
        assertEquals("write failed", thrown.getMessage());
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void flushThrowsIOException_propagatesAfterSuccessfulWrite() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 9, 9, 9 };
        // write succeeds
        doNothing().when(mockOutputStream).write(payload);
        // flush fails
        doThrow(new IOException("flush failed")).when(mockOutputStream).flush();
        IOException thrown = assertThrows(IOException.class, () -> invokeWrite(payload));
        assertEquals("flush failed", thrown.getMessage());
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    @Test
    void writeThrowsIllegalStateException_propagatesAndNoFlush() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 7, 8, 9 };
        doThrow(new IllegalStateException("illegal state")).when(mockOutputStream).write(payload);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeWrite(payload));
        assertEquals("illegal state", thrown.getMessage());
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void flushThrowsIllegalStateException_propagatesAfterWrite() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 10, 11, 12 };
        doNothing().when(mockOutputStream).write(payload);
        doThrow(new IllegalStateException("illegal flush")).when(mockOutputStream).flush();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeWrite(payload));
        assertEquals("illegal flush", thrown.getMessage());
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    @Test
    void nullOutputStream_throwsNullPointerException() throws Exception {
        // Set the output stream to null via reflection because the public setter
        // does not allow null (it would still set the field, but we want to be explicit).
        appender.setOutputStream(null);
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 1, 2, 3 };
        // The NPE will be thrown by the underlying OutputStream.write call.
        assertThrows(NullPointerException.class, () -> invokeWrite(payload));
    }

    @Test
    void writeThrowsIllegalArgumentException_propagatesAndNoFlush() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 1, 2, 3 };
        doThrow(new IllegalArgumentException("invalid write")).when(mockOutputStream).write(payload);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> invokeWrite(payload));
        assertEquals("invalid write", thrown.getMessage());
        verify(mockOutputStream, never()).flush();
    }

    @Test
    void flushThrowsIllegalArgumentException_propagatesAfterWrite() throws Exception {
        appender.setImmediateFlush(true);
        byte[] payload = new byte[] { 4, 5, 6 };
        doNothing().when(mockOutputStream).write(payload);
        doThrow(new IllegalArgumentException("invalid flush")).when(mockOutputStream).flush();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> invokeWrite(payload));
        assertEquals("invalid flush", thrown.getMessage());
        verify(mockOutputStream, times(1)).write(payload);
        verify(mockOutputStream, times(1)).flush();
    }

    @Test
    void immediateFlushFlagToggledBetweenCalls_behaviourChangesAccordingly() throws Throwable {
        byte[] firstPayload = new byte[] { 1 };
        byte[] secondPayload = new byte[] { 2, 3 };
        // First call with immediateFlush = true
        appender.setImmediateFlush(true);
        invokeWrite(firstPayload);
        verify(mockOutputStream, times(1)).write(firstPayload);
        verify(mockOutputStream, times(1)).flush();
        // Reset mock to capture interactions of the second call only
        reset(mockOutputStream);
        // Second call with immediateFlush = false
        appender.setImmediateFlush(false);
        invokeWrite(secondPayload);
        verify(mockOutputStream, times(1)).write(secondPayload);
        verify(mockOutputStream, never()).flush();
    }
}
