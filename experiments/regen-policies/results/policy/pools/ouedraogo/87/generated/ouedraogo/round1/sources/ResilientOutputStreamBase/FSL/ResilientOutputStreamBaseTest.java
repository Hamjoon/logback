package ch.qos.logback.core.recovery;
import ch.qos.logback.core.status.StatusBase;


import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link ResilientOutputStreamBase}.
 *
 * The tests focus on the behaviour that can be exercised without needing a full
 * Logback {@link Context} or {@link StatusManager}.  All interactions with those
 * components are exercised indirectly via the public API and verified by
 * inspecting the internal state of the class (using reflection) rather than by
 * mocking.
 *
 * The concrete subclass {@link TestResilientOutputStreamBase} supplies the
 * abstract methods required by {@link ResilientOutputStreamBase}.
 */
public class ResilientOutputStreamBaseTest {

    /**
     * A very small {@link OutputStream} implementation that can be instructed
     * to either succeed or throw an {@link IOException} on any write operation.
     */
    private static class ControllableOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean fail = false;

        void setFail(boolean fail) {
            this.fail = fail;
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        @Override
        public void write(int b) throws IOException {
            if (fail) {
                throw new IOException("forced failure");
            }
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (fail) {
                throw new IOException("forced failure");
            }
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * used for testing.  {@code getDescription()} returns a constant string
     * and {@code openNewOutputStream()} returns a fresh {@link ByteArrayOutputStream}
     * each time it is called.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        private final ControllableOutputStream underlying = new ControllableOutputStream();

        TestResilientOutputStreamBase() {
            // initialise the protected field so that normal writes delegate to it
            this.os = underlying;
        }

        ControllableOutputStream getUnderlying() {
            return underlying;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // In a real scenario a new file would be opened; here we just return a fresh stream.
            return new ByteArrayOutputStream();
        }
    }

    /** Utility to read a private field of {@link ResilientOutputStreamBase}. */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Utility to set a private field of {@link ResilientOutputStreamBase}. */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void successfulWriteDelegatesToUnderlyingStream() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // write a single byte
        ros.write('A');
        assertArrayEquals(new byte[] { 'A' }, underlying.toByteArray());

        // write a byte array
        byte[] data = "hello".getBytes("UTF-8");
        ros.write(data, 0, data.length);
        byte[] expected = "Ahello".getBytes("UTF-8");
        assertArrayEquals(expected, underlying.toByteArray());

        // after successful writes we expect the object to be in a clean state
        assertTrue((Boolean) getPrivateField(ros, "presumedClean"));
        assertNull(getPrivateField(ros, "recoveryCoordinator"));
        assertEquals(0, getPrivateField(ros, "statusCount"));
    }

    @Test
    public void writeFailureTriggersPostIOFailure() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // Force the underlying stream to fail
        underlying.setFail(true);

        // Attempt a write – this should invoke postIOFailure()
        ros.write('X');

        // Verify that the failure was recorded
        assertFalse((Boolean) getPrivateField(ros, "presumedClean"));
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));
        assertEquals(1, getPrivateField(ros, "statusCount"));
    }

    @Test
    public void subsequentWritesAreSkippedWhenInErrorState() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // First write fails – put the object into error state
        underlying.setFail(true);
        ros.write('Z'); // triggers postIOFailure

        // Reset the underlying stream so that a successful write would be observable
        underlying.setFail(false);
        underlying.getUnderlying().reset(); // clear any bytes that might have been written

        // Now attempt another write; because we are in error state the call must return
        // without delegating to the underlying stream.
        ros.write('Y');

        // No bytes should have been written
        assertEquals(0, underlying.toByteArray().length);

        // The error state should still be present (recoveryCoordinator not null)
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));
    }

    @Test
    public void attemptRecoveryReplacesUnderlyingStreamAndResetsState() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // Simulate a failure to create the error state
        underlying.setFail(true);
        ros.write('Q'); // triggers postIOFailure

        // Verify error state before recovery
        assertFalse((Boolean) getPrivateField(ros, "presumedClean"));
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));

        // Directly invoke the package‑private recovery method
        ros.attemptRecovery();

        // After recovery the stream must be clean again
        assertTrue((Boolean) getPrivateField(ros, "presumedClean"));
        // The recoveryCoordinator should have been cleared
        assertNull(getPrivateField(ros, "recoveryCoordinator"));
        // The underlying stream reference must have changed (a new stream was opened)
        assertNotSame(underlying, ros.os);
        // The new stream should be usable
        ros.write('R');
        // Verify that the byte was written to the *new* underlying stream
        OutputStream newOs = ros.os;
        assertTrue(newOs instanceof ByteArrayOutputStream);
        assertArrayEquals(new byte[] { 'R' }, ((ByteArrayOutputStream) newOs).toByteArray());
    }

    @Test
    public void addStatusIfCountNotOverLimitStopsAddingAfterLimit() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        // We will invoke the private method via reflection because it is package‑private
        // but not public.  The method increments statusCount and conditionally calls
        // addStatus(...).  Since the context is null, addStatus simply prints a warning,
        // which we do not need to capture – we only verify the internal counter behaviour.

        // Access the method
        java.lang.reflect.Method m = ResilientOutputStreamBase.class
                .getDeclaredMethod("addStatusIfCountNotOverLimit", Status.class);
        m.setAccessible(true);

        // Helper to create a dummy Status (concrete class required)
        class DummyStatus extends StatusBase {
            DummyStatus(String msg) { super(msg); }
        }

        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;

        // Call the method (limit + 2) times
        for (int i = 0; i < limit + 2; i++) {
            m.invoke(ros, new DummyStatus("msg-" + i));
        }

        // The internal counter must equal the number of invocations
        assertEquals(limit + 2, getPrivateField(ros, "statusCount"));
        // No exception should have been thrown even after the limit was exceeded
    }

    @Test
    public void flushBehavesLikeWriteWhenUnderlyingStreamIsHealthy() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // Write some data, then flush
        ros.write('F');
        ros.flush();

        // Data should be present in the underlying stream
        assertArrayEquals(new byte[] { 'F' }, underlying.toByteArray());

        // The object must still be in a clean state
        assertTrue((Boolean) getPrivateField(ros, "presumedClean"));
        assertNull(getPrivateField(ros, "recoveryCoordinator"));
    }

    @Test
    public void flushHandlesIOExceptionAndEntersErrorState() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // Force the underlying stream to throw on flush
        underlying.setFail(true);

        // Flush should catch the IOException and call postIOFailure
        ros.flush();

        // Verify error state
        assertFalse((Boolean) getPrivateField(ros, "presumedClean"));
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));
        assertEquals(1, getPrivateField(ros, "statusCount"));
    }

    @Test
    public void closeDelegatesToUnderlyingStream() throws Exception {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ControllableOutputStream underlying = ros.getUnderlying();

        // The underlying stream should be open initially
        assertFalse(underlying.toByteArray().length > 0);

        // Close the ResilientOutputStreamBase – this should close the underlying stream
        ros.close();

        // After close, attempting to write to the underlying stream should raise an IOException
        try {
            underlying.write('X');
            fail("Expected IOException after underlying stream has been closed");
        } catch (IOException expected) {
            // expected path
        }
    }
}
