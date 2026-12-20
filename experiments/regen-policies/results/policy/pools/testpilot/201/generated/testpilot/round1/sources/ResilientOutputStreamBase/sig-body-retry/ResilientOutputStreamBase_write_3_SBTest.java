package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ResilientOutputStreamBase#write(byte[], int, int)}.
 * The test covers the four logical branches inside the method:
 * <ul>
 *   <li>presumed error &amp; recovery not too soon → {@code attemptRecovery} is invoked</li>
 *   <li>presumed error &amp; recovery too soon → nothing is done</li>
 *   <li>no error &amp; write succeeds → {@code postSuccessfulWrite} is invoked</li>
 *   <li>no error &amp; write throws {@link IOException} → {@code postIOFailure} is invoked</li>
 * </ul>
 */
public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * Concrete test subclass exposing the protected hooks of {@link ResilientOutputStreamBase}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        // flags inspected by the test
        boolean presumedInError;
        boolean successfulWriteCalled;
        boolean ioFailureCalled;
        IOException ioFailureException;
        boolean attemptRecoveryCalled;

        TestResilientOutputStream(OutputStream os, Object rc) throws Exception {
            // set the protected OutputStream field via reflection (it is package‑private in the base)
            Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
            osField.setAccessible(true);
            osField.set(this, os);

            // set the private RecoveryCoordinator field via reflection
            Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
            rcField.setAccessible(true);
            rcField.set(this, rc);
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        @Override
        protected void postSuccessfulWrite() {
            successfulWriteCalled = true;
        }

        @Override
        public void postIOFailure(IOException e) {   // the method is public in the base class
            ioFailureCalled = true;
            ioFailureException = e;
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // not used in these tests
            return null;
        }
    }

    /**
     * Helper that creates an instance of the (private) {@code RecoveryCoordinator}
     * inner class with the supplied {@code retryDelay}.
     */
    private static Object createRecoveryCoordinator(ResilientOutputStreamBase ros, long retryDelay)
            throws Exception {
        Class<?> rcClass = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryCoordinator");
        Constructor<?> ctor = rcClass.getDeclaredConstructor(ResilientOutputStreamBase.class,
                long.class);
        ctor.setAccessible(true);
        return ctor.newInstance(ros, retryDelay);
    }

    @Test
    public void testWrite() throws Exception {
        byte[] data = "hello".getBytes();

        // --------------------------------------------------------------------
        // 1. Presumed error, recovery not too soon → attemptRecovery() is called
        // --------------------------------------------------------------------
        OutputStream mockOs1 = Mockito.mock(OutputStream.class);
        // retryDelay = 0 → isTooSoon() always false
        TestResilientOutputStream ros1 = new TestResilientOutputStream(
                mockOs1, null);
        Object rc1 = createRecoveryCoordinator(ros1, 0L);
        // inject the coordinator
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(ros1, rc1);

        ros1.presumedInError = true;

        ros1.write(data, 0, data.length);

        assertTrue("attemptRecovery should have been invoked", ros1.attemptRecoveryCalled);
        Mockito.verify(mockOs1, Mockito.never())
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // --------------------------------------------------------------------
        // 2. Presumed error, recovery too soon → nothing happens
        // --------------------------------------------------------------------
        ros1.attemptRecoveryCalled = false; // reset flag
        // retryDelay = Long.MAX_VALUE makes isTooSoon() true right after a failure mark
        Object rc2 = createRecoveryCoordinator(ros1, Long.MAX_VALUE);
        // mark a failure so that lastFailureTime = now
        Class<?> rcClass = rc2.getClass();
        rcClass.getDeclaredMethod("markFailure").invoke(rc2);
        rcField.set(ros1, rc2);

        ros1.write(data, 0, data.length);

        assertFalse("attemptRecovery must NOT be invoked when recovery is too soon",
                ros1.attemptRecoveryCalled);
        Mockito.verify(mockOs1, Mockito.never())
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // --------------------------------------------------------------------
        // 3. No error, write succeeds → postSuccessfulWrite() is called
        // --------------------------------------------------------------------
        OutputStream mockOs2 = Mockito.mock(OutputStream.class);
        TestResilientOutputStream ros2 = new TestResilientOutputStream(
                mockOs2, createRecoveryCoordinator(null, 0L));
        ros2.presumedInError = false;

        ros2.write(data, 1, data.length - 1); // write a sub‑range

        Mockito.verify(mockOs2).write(data, 1, data.length - 1);
        assertTrue("postSuccessfulWrite should have been invoked", ros2.successfulWriteCalled);
        assertFalse("attemptRecovery must NOT be invoked on successful write",
                ros2.attemptRecoveryCalled);
        assertFalse("postIOFailure must NOT be invoked on successful write",
                ros2.ioFailureCalled);

        // --------------------------------------------------------------------
        // 4. No error, write throws IOException → postIOFailure() is called
        // --------------------------------------------------------------------
        OutputStream mockOs3 = Mockito.mock(OutputStream.class);
        IOException boom = new IOException("boom");
        Mockito.doThrow(boom)
                .when(mockOs3)
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        TestResilientOutputStream ros3 = new TestResilientOutputStream(
                mockOs3, createRecoveryCoordinator(null, 0L));
        ros3.presumedInError = false;

        ros3.write(data, 0, data.length);

        assertTrue("postIOFailure should have been invoked", ros3.ioFailureCalled);
        assertNotNull("IOException passed to postIOFailure must not be null", ros3.ioFailureException);
        assertEquals("boom", ros3.ioFailureException.getMessage());
        assertFalse("postSuccessfulWrite must NOT be invoked after failure",
                ros3.successfulWriteCalled);
        assertFalse("attemptRecovery must NOT be invoked after failure",
                ros3.attemptRecoveryCalled);
    }
}
