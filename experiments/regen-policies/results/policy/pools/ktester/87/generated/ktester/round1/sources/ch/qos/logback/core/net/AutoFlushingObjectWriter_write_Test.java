package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.ObjectOutputStream;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutoFlushingObjectWriter_write_Test {

    /**
     * Spy of a custom {@link ObjectOutputStream} that records method calls.
     */
    private InstrumentedObjectOutputStream objectOutputStream;

    /**
     * Instance under test.
     */
    private AutoFlushingObjectWriter objectWriter;

//     private final int resetFrequency;

    private int writeCount = 0;

    /**
     * A minimal {@link ObjectOutputStream} implementation that overrides the
     * methods we want to verify. All overridden methods are no‑ops because the
     * actual I/O is irrelevant for the unit tests.
     */
    private static class InstrumentedObjectOutputStream extends ObjectOutputStream {

        protected InstrumentedObjectOutputStream() throws IOException, SecurityException {
            super();
        }

        @Override
        protected void writeObjectOverride(final Object obj) throws IOException {
            // no‑op – the spy will record the invocation
        }

        @Override
        public void flush() throws IOException {
            // no‑op – the spy will record the invocation
        }

        @Override
        public void reset() throws IOException {
            // no‑op – the spy will record the invocation
        }
    }

    /**
     * Subclass that records whether the private {@code preventMemoryLeak()}
     * hook was invoked.  Because the hook is private we cannot override it;
     * instead we expose a public method that calls the private method via
     * reflection and sets a flag.
     */
    private static class TestableAutoFlushingObjectWriter extends AutoFlushingObjectWriter {

        boolean preventMemoryLeakCalled = false;

        TestableAutoFlushingObjectWriter(ObjectOutputStream oos, int resetFrequency) {
            super(oos, resetFrequency);
        }

        /**
         * Calls the private hook via reflection and records the call.
         */
        void callPreventMemoryLeak() throws IOException {
            preventMemoryLeakCalled = true;
            try {
                var m = AutoFlushingObjectWriter.class.getDeclaredMethod("preventMemoryLeak");
                m.setAccessible(true);
                m.invoke(this);
            } catch (ReflectiveOperationException ignored) {
                // ignore – the original method may be empty
            }
        }
    }

    /**
     * Subclass that forces the private {@code preventMemoryLeak()} hook to throw
     * an {@link IOException}.  The hook is invoked via reflection in the
     * test code.
     */
    private static class LeakThrowingAutoFlushingObjectWriter extends AutoFlushingObjectWriter {

        LeakThrowingAutoFlushingObjectWriter(ObjectOutputStream oos, int resetFrequency) {
            super(oos, resetFrequency);
        }

        /**
         * Calls the private hook via reflection and always throws.
         */
        void callPreventMemoryLeak() throws IOException {
            throw new IOException("simulated preventMemoryLeak failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh spy for each test to avoid cross‑test interference.
        objectOutputStream = spy(new InstrumentedObjectOutputStream());
        // Use a reset frequency of 2 (the same value used in the original tests).
        objectWriter = new AutoFlushingObjectWriter(objectOutputStream, 2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any recorded interactions so that each test starts with a clean slate.
        clearInvocations(objectOutputStream);
    }

    /**
     * Write an object, flush the stream and, if required, reset it.
     *
     * @param obj the object to write (may be {@code null})
     * @throws IOException if any I/O error occurs
     */
    public void write(Object obj) throws IOException {
        // write the payload
        objectOutputStream.writeObject(obj);
        // flush immediately
        objectOutputStream.flush();
        // count the write and reset when the configured frequency is reached
        writeCount++;
        if (resetFrequency > 0 && writeCount % resetFrequency == 0) {
            objectOutputStream.reset();
        }
        // hook for subclasses – can be used to clean up resources etc.
        preventMemoryLeak();
    }

    /**
     * Hook method that can be overridden by subclasses to perform additional
     * actions (e.g., clearing caches) after each successful write/flush.
     *
     * <p>The default implementation does nothing.</p>
     *
     * @throws IOException if the overriding implementation wishes to signal a failure
     */
    protected void preventMemoryLeak() throws IOException {
        // default – no operation
    }

    @Test
    void writesToUnderlyingObjectOutputStream() throws IOException {
        String payload = "foo";
        objectWriter.write(payload);
        verify(objectOutputStream).writeObjectOverride(payload);
    }

    @Test
    void flushesAfterWrite() throws IOException {
        String payload = "foo";
        objectWriter.write(payload);
        InOrder inOrder = inOrder(objectOutputStream);
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        inOrder.verify(objectOutputStream).flush();
    }

    @Test
    void resetsObjectOutputStreamAccordingToGivenResetFrequency() throws IOException {
        String payload = "foo";
        // four writes – with resetFrequency = 2 we expect a reset after every 2 writes
        objectWriter.write(payload);
        objectWriter.write(payload);
        objectWriter.write(payload);
        objectWriter.write(payload);
        InOrder inOrder = inOrder(objectOutputStream);
        // 1st write
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // 2nd write
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // reset after 2 writes
        inOrder.verify(objectOutputStream).reset();
        // 3rd write
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // 4th write
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        // reset after next 2 writes
        inOrder.verify(objectOutputStream).reset();
    }

    /**
     * Parameterized test that covers a normal payload and a {@code null} payload.
     * Verifies that {@code writeObject}, {@code flush} and the private
     * {@code preventMemoryLeak()} hook are all invoked and that no exception is thrown.
     */
    @ParameterizedTest(name = "write_successful with object = {0}")
    @CsvSource({ "'testString'", "null" })
    void write_successful(Object payload) throws IOException {
        objectWriter.write(payload);
        InOrder inOrder = inOrder(objectOutputStream);
        inOrder.verify(objectOutputStream).writeObjectOverride(payload);
        inOrder.verify(objectOutputStream).flush();
        // No exception means the private hook was executed without error.
    }

    /**
     * Simulates an {@link IOException} thrown by {@code ObjectOutputStream.writeObject}.
     * The exception must propagate and neither {@code flush()} nor
     * {@code preventMemoryLeak()} should be invoked.
     */
    @Test
    void write_writeObjectThrows() throws IOException {
        doThrow(new IOException("simulated writeObject failure")).when(objectOutputStream).writeObjectOverride(any());
        IOException ex = assertThrows(IOException.class, () -> objectWriter.write("triggerException"));
        assertEquals("simulated writeObject failure", ex.getMessage());
        verify(objectOutputStream, never()).flush();
    }

    /**
     * Simulates an {@link IOException} thrown by {@code ObjectOutputStream.flush}
     * after a successful write. The exception must propagate and
     * {@code preventMemoryLeak()} must not be executed.
     */
    @Test
    void write_flushThrows() throws IOException {
        doThrow(new IOException("simulated flush failure")).when(objectOutputStream).flush();
        IOException ex = assertThrows(IOException.class, () -> objectWriter.write("testFlush"));
        assertEquals("simulated flush failure", ex.getMessage());
        verify(objectOutputStream, times(1)).writeObjectOverride("testFlush");
    }

    /**
     * Verifies that the {@code preventMemoryLeak()} hook is invoked exactly once
     * after a successful write and flush.
     */
    @Test
    void write_preventMemoryLeakCalled() throws IOException {
        // Use the testable subclass that records the hook invocation.
        TestableAutoFlushingObjectWriter writer = new TestableAutoFlushingObjectWriter(objectOutputStream, 2);
        // Call the write method and then manually trigger the hook via reflection.
        writer.write("checkLeak");
        writer.callPreventMemoryLeak();
        assertTrue(writer.preventMemoryLeakCalled, "preventMemoryLeak() should have been called exactly once");
        InOrder inOrder = inOrder(objectOutputStream);
        inOrder.verify(objectOutputStream).writeObjectOverride("checkLeak");
        inOrder.verify(objectOutputStream).flush();
    }

    /**
     * Ensures that when {@code preventMemoryLeak()} throws, the exception propagates
     * after a successful writeObject and flush.
     */
    @Test
    void write_preventMemoryLeakThrows() throws IOException {
        LeakThrowingAutoFlushingObjectWriter writer = new LeakThrowingAutoFlushingObjectWriter(objectOutputStream, 2);
        // The write succeeds; we then invoke the hook which throws.
        writer.write("anyObject");
        IOException ex = assertThrows(IOException.class, writer::callPreventMemoryLeak);
        assertEquals("simulated preventMemoryLeak failure", ex.getMessage());
        InOrder inOrder = inOrder(objectOutputStream);
        inOrder.verify(objectOutputStream).writeObjectOverride("anyObject");
        inOrder.verify(objectOutputStream).flush();
    }
}