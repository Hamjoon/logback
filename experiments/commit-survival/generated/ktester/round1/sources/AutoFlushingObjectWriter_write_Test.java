package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.*;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AutoFlushingObjectWriter_write_Test {

    private InstrumentedObjectOutputStream objectOutputStream;

    private AutoFlushingObjectWriter objectWriter;

    /* --------------------------------------------------------------------- */
    private static class InstrumentedObjectOutputStream extends ObjectOutputStream {

        protected InstrumentedObjectOutputStream() throws IOException, SecurityException {
            super();
        }

        @Override
        protected void writeObjectOverride(final Object obj) throws IOException {
            // No‑op – we only care that the method is invoked.
        }

        @Override
        public void flush() throws IOException {
            // No‑op – verification is done via the spy.
        }

        @Override
        public void reset() throws IOException {
            // No‑op – verification is done via the spy.
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Spy on a concrete ObjectOutputStream implementation so we can verify call order.
        objectOutputStream = spy(new InstrumentedObjectOutputStream());
        // Use a reset frequency of 2 – matches the examples in the original tests.
        objectWriter = new AutoFlushingObjectWriter(objectOutputStream, 2);
    }

    @Test
    void writesToUnderlyingObjectOutputStream() throws IOException {
        // given
        String payload = "foo";
        // when
        objectWriter.write(payload);
        // then
        verify(objectOutputStream).writeObjectOverride(payload);
    }

    @Test
    void flushesAfterWrite() throws IOException {
        // given
        String payload = "foo";
        // when
        objectWriter.write(payload);
        // then
        InOrder inOrder = inOrder(objectOutputStream);
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        inOrder.verify(objectOutputStream).flush();
    }

    @Test
    void resetsObjectOutputStreamAccordingToGivenResetFrequency() throws IOException {
        // given
        String payload = "foo";
        // when – invoke write four times; with resetFrequency = 2 a reset should occur
        // after every second write.
        // 1
        objectWriter.write(payload);
        // 2 → reset
        objectWriter.write(payload);
        // 3
        objectWriter.write(payload);
        // 4 → reset
        objectWriter.write(payload);
        // then
        InOrder inOrder = inOrder(objectOutputStream);
        // 1
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // 2
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // after 2
        inOrder.verify(objectOutputStream).reset();
        // 3
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // 4
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // after 4
        inOrder.verify(objectOutputStream).reset();
    }

    /**
     * Normal operation – verify that writeObject, flush and the reset logic
     * (triggered by preventMemoryLeak) are all executed.
     */
    @Test
    void normalOperationInvokesAllSteps() throws IOException {
        String payload = "testString";
        objectWriter.write(payload);
        // verify writeObject and flush
        verify(objectOutputStream).writeObjectOverride(payload);
        verify(objectOutputStream).flush();
        // With resetFrequency = 2 and only one call, reset should NOT happen yet.
        verify(objectOutputStream, never()).reset();
    }

    /**
     * Passing {@code null} should be accepted – the stream receives a null
     * reference and the usual flush/reset behaviour occurs.
     */
    @Test
    void writeAcceptsNullObject() throws IOException {
        objectWriter.write(null);
        verify(objectOutputStream).writeObjectOverride(null);
        verify(objectOutputStream).flush();
        // first call, no reset yet
        verify(objectOutputStream, never()).reset();
    }

    /**
     * Simulate an {@link IOException} thrown by {@code writeObject}.
     * The exception must propagate and neither {@code flush()} nor the reset logic
     * should be invoked.
     */
    @Test
    void writeObjectThrowsIOExceptionPropagates() throws IOException {
        ObjectOutputStream mockStream = mock(ObjectOutputStream.class);
        doThrow(new IOException("writeObject failure")).when(mockStream).writeObject(any());
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 2);
        IOException ex = assertThrows(IOException.class, () -> writer.write("anyObject"));
        assertEquals("writeObject failure", ex.getMessage());
        // verify that flush and reset were never called
        verify(mockStream, never()).flush();
        verify(mockStream, never()).reset();
    }

    /**
     * Simulate an {@link IOException} thrown by {@code flush()} after a successful
     * writeObject. The exception must propagate and the reset logic must NOT be executed.
     */
    @Test
    void flushThrowsIOExceptionPropagates() throws IOException {
        ObjectOutputStream mockStream = mock(ObjectOutputStream.class);
        // writeObject succeeds
        doNothing().when(mockStream).writeObject(any());
        // flush throws
        doThrow(new IOException("flush failure")).when(mockStream).flush();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 2);
        IOException ex = assertThrows(IOException.class, () -> writer.write("anyObject"));
        assertEquals("flush failure", ex.getMessage());
        // verify order: writeObject first, then flush (which throws)
        InOrder inOrder = inOrder(mockStream);
        inOrder.verify(mockStream).writeObject("anyObject");
        inOrder.verify(mockStream).flush();
        // reset must never be called because preventMemoryLeak is not reached
        verify(mockStream, never()).reset();
    }

    /**
     * Simulate an {@link IOException} thrown by the reset logic (i.e. by
     * {@link ObjectOutputStream#reset()}) which is invoked from
     * {@code preventMemoryLeak()}. The exception should propagate after writeObject
     * and flush have succeeded.
     */
    @Test
    void preventMemoryLeakThrowsIOExceptionPropagates() throws IOException {
        // Use a real writer with resetFrequency = 1 so that reset is called on every write.
        ObjectOutputStream mockStream = mock(ObjectOutputStream.class);
        doNothing().when(mockStream).writeObject(any());
        doNothing().when(mockStream).flush();
        // make reset throw
        doThrow(new IOException("reset failure")).when(mockStream).reset();
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 1);
        IOException ex = assertThrows(IOException.class, () -> writer.write("anyObject"));
        assertEquals("reset failure", ex.getMessage());
        // verify that writeObject and flush happened before the exception
        InOrder inOrder = inOrder(mockStream);
        inOrder.verify(mockStream).writeObject("anyObject");
        inOrder.verify(mockStream).flush();
        // throws
        inOrder.verify(mockStream).reset();
    }

    /**
     * Non‑serializable object should cause a {@link NotSerializableException}
     * from the underlying stream. No flush or reset must be performed.
     */
    @Test
    void nonSerializableObjectThrowsNotSerializableException() throws IOException {
        // Use a real ObjectOutputStream that performs real serialization.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream realStream = new ObjectOutputStream(baos);
        // Spy so we can verify method calls
        ObjectOutputStream spyStream = spy(realStream);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(spyStream, 2);
        NotSerializableException ex = assertThrows(NotSerializableException.class, () -> writer.write(new Object()));
        // The exact message is not important; we only care that the exception type matches.
        // verify that flush and reset were never reached
        verify(spyStream, never()).flush();
        verify(spyStream, never()).reset();
    }

    /**
     * Multiple sequential writes – each call must invoke writeObject,
     * flush and the reset logic independently.
     */
    @Test
    void multipleSequentialWritesAllStepsExecuted() throws IOException {
        String[] payloads = { "first", "second", "third" };
        // resetFrequency = 1 forces a reset after every write
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(objectOutputStream, 1);
        for (String p : payloads) {
            writer.write(p);
        }
        // verify order for each payload
        InOrder inOrder = inOrder(objectOutputStream);
        for (String p : payloads) {
            inOrder.verify(objectOutputStream).writeObjectOverride(p);
            inOrder.verify(objectOutputStream).flush();
            inOrder.verify(objectOutputStream).reset();
        }
    }

    /**
     * Simulate a {@link RuntimeException} (e.g., NullPointerException) thrown
     * by {@code writeObject}. The exception must propagate and later steps must be skipped.
     */
    @Test
    void writeObjectThrowsRuntimeExceptionPropagates() throws IOException {
        ObjectOutputStream mockStream = mock(ObjectOutputStream.class);
        doThrow(new NullPointerException("NPE in writeObject")).when(mockStream).writeObject(any());
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 2);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> writer.write("anyObject"));
        assertEquals("NPE in writeObject", ex.getMessage());
        // flush and reset must never be called
        verify(mockStream, never()).flush();
        verify(mockStream, never()).reset();
    }

    /**
     * Parameterized test for normal operation with different serializable values.
     */
    @ParameterizedTest
    @ValueSource(strings = { "alpha", "beta", "gamma" })
    void writeVariousSerializableObjects(String value) throws IOException {
        objectWriter.write(value);
        verify(objectOutputStream).writeObjectOverride(value);
        verify(objectOutputStream).flush();
        // No reset yet because resetFrequency is 2 and we call the method only once per test.
        verify(objectOutputStream, never()).reset();
        // reset interactions for the next iteration
        clearInvocations(objectOutputStream);
    }
}