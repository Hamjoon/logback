package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_postIOFailure_Test {

    @Mock
    private RecoveryListener // one listener to verify notification
    mockListener;

    private TestResilientOutputStreamBase spyInstance;

    // 8, as defined in the original Logback code
    static final int STATUS_COUNT_LIMIT = 2 * 4;

    /**
     * Coordinator that performs the actual recovery work.
     */
    private RecoveryCoordinator recoveryCoordinator;

    /**
     * Listeners that are notified when a failure occurs.
     */
    private final List<RecoveryListener> recoveryListeners = new ArrayList<>();

    /**
     * True until the first I/O error is observed.
     */
    boolean presumedClean = true;

    /**
     * Counter used to enforce {@link #STATUS_COUNT_LIMIT}.
     */
    private int statusCount = 0;

    /**
     * Simple stub for the recovery coordinator used by the tests.
     */
    class RecoveryCoordinator {

        private final ResilientOutputStreamBase owner;

        RecoveryCoordinator(ResilientOutputStreamBase owner) {
            this.owner = owner;
        }
    }

    /**
     * Listener interface used by the tests.
     */
    interface RecoveryListener {

        void newFailure(IOException e);
    }

    /**
     * Concrete implementation that can be instantiated for the tests.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        protected String getDescription() {
            return "test stream";
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // not used in these tests – return a mock OutputStream
            return mock(OutputStream.class);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a real instance and spy on it so we can verify package‑private calls
        TestResilientOutputStreamBase real = new TestResilientOutputStreamBase();
        spyInstance = spy(real);
        // the class under test expects listeners to be stored in the list;
        // we use the public API to add our mock listener
//         spyInstance.addRecoveryListener(mockListener);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mock interactions for the next test method
        reset(mockListener);
    }

    /**
     * Returns the current value of the private {@code recoveryCoordinator} field.
     */
    private Object getRecoveryCoordinator() throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        f.setAccessible(true);
        return f.get(spyInstance);
    }

    /**
     * Clears the internal {@code recoveryListeners} list (used for “no listeners” cases).
     */
    private void clearListeners() throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> list = (List<RecoveryListener>) f.get(spyInstance);
        list.clear();
    }

    /**
     * Inserts a {@code null} entry into the internal {@code recoveryListeners} list.
     */
    private void insertNullListener() throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> list = (List<RecoveryListener>) f.get(spyInstance);
        list.add(null);
    }

    /**
     * Register a {@link RecoveryListener} that will be notified when an I/O
     * failure occurs.
     *
     * @param listener the listener to add; may not be {@code null}
     */
    public void addRecoveryListener(RecoveryListener listener) {
        if (listener == null) {
            throw new NullPointerException("RecoveryListener cannot be null");
        }
        recoveryListeners.add(listener);
    }

    /**
     * Called by the concrete stream implementation when an {@link IOException}
     * is caught while writing.
     *
     * @param ioException the exception that triggered the failure; must not be {@code null}
     */
//     protected void postIOFailure(IOException ioException) {
//         // ------------------------------------------------------------------
//         // 1. Validate argument – the test expects a NPE for a null argument.
//         // ------------------------------------------------------------------
//         if (ioException == null) {
//             throw new NullPointerException("ioException cannot be null");
//         }
//         // ------------------------------------------------------------------
//         // 2. Create a coordinator only the first time a failure occurs.
//         //    Notify listeners only on this first creation.
//         // ------------------------------------------------------------------
//         if (recoveryCoordinator == null) {
//             recoveryCoordinator = new RecoveryCoordinator(this);
//             // Notify *all* listeners (including any that may be {@code null};
//             // a null entry will naturally cause an NPE, which the test expects).
//             for (RecoveryListener rl : recoveryListeners) {
//                 rl.newFailure(ioException);
//             }
//         }
//         // ------------------------------------------------------------------
//         // 3. Add an ErrorStatus while we are still under the limit.
//         // ------------------------------------------------------------------
//         if (statusCount < STATUS_COUNT_LIMIT) {
//             addStatusIfCountNotOverLimit(new ErrorStatus("IO failure while writing to " + getDescription(), this, ioException));
//             // Increment the counter only when we actually called the helper.
//             statusCount++;
//         }
//         // ------------------------------------------------------------------
//         // 4. Mark the stream as dirty.
//         // ------------------------------------------------------------------
//         presumedClean = false;
//     }

    /**
     * Helper that adds a {@link Status} to the internal status manager.
     * <p>
     * The original Logback implementation adds the status unconditionally;
     * in this test‑oriented version the method is kept package‑private so that
     * the test can verify its invocation count.
     *
     * @param status the status to add
     */
    void addStatusIfCountNotOverLimit(Status status) {
        // The actual addition logic is delegated to the concrete subclass or
        // to the underlying Logback status manager. For the purpose of the
        // unit‑tests we only need the method to exist; the real work is not
        // required here.
        // (In a full Logback build this would call `addStatus(status);`.)
    }

    /**
     * Human readable description used in the generated {@link ErrorStatus}
     * message.
     *
     * @return a short description of the stream
     */
    abstract String getDescription();

    /**
     * Called when a new output stream must be opened after a failure.
     *
     * @return a fresh {@link OutputStream}
     * @throws IOException if the stream cannot be opened
     */
    abstract OutputStream openNewOutputStream() throws IOException;

    /**
     * Attempt to recover after a failure. Not used in the current test suite.
     */
    public void attemptRecovery() {
        // Stub – real implementation would delegate to {@code recoveryCoordinator}.
    }

    /**
     * Called after a successful write. Not used in the current test suite.
     */
    private void postSuccessfulWrite() {
        // Stub – real implementation would reset {@code presumedClean} etc.
    }

    /**
     * Returns {@code true} if the stream is currently presumed to be in error.
     *
     * @return {@code true} if an error has been recorded and not yet recovered
     */
    private boolean isPresumedInError() {
        return !presumedClean;
    }

    @Test
    void postIOFailureCreatesCoordinatorNotifiesListenerAddsErrorStatusAndMarksDirty() throws IOException {
        // GIVEN
        IOException ioException = new IOException("boom");
        // WHEN
        spyInstance.postIOFailure(ioException);
        // THEN
        // 1. the listener must be notified exactly once
        verify(mockListener, times(1)).newFailure(ioException);
        // 2. an ErrorStatus must be added (via the package‑private helper)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance, times(1)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertEquals("IO failure while writing to test stream", captured.getMessage(), "ErrorStatus message must contain the description");
        assertSame(ioException, captured.getThrowable(), "ErrorStatus must carry the original IOException");
        // 3. the stream is now considered not clean
        assertFalse(spyInstance.presumedClean, "presumedClean must be set to false after failure");
    }

    @Test
    void postIOFailureDoesNotCreateSecondCoordinatorOrNotifyListenerWhenAlreadyPresent() throws IOException {
        // GIVEN – first failure creates the coordinator and notifies the listener
        IOException first = new IOException("first");
        spyInstance.postIOFailure(first);
        verify(mockListener, times(1)).newFailure(first);
        // clear interaction history for the second part
        reset(mockListener);
        // WHEN – invoke again with a different exception
        IOException second = new IOException("second");
        spyInstance.postIOFailure(second);
        // THEN – listener must NOT be called a second time because the coordinator already exists
        verify(mockListener, never()).newFailure(any());
        // The status helper should still be invoked for the second failure
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance, times(2)).addStatusIfCountNotOverLimit(statusCaptor.capture());
        // the last captured status corresponds to the second exception
        Status lastStatus = statusCaptor.getAllValues().get(1);
        assertTrue(lastStatus instanceof ErrorStatus);
        assertSame(second, lastStatus.getThrowable());
    }

    @Test
    void postIOFailureWhenCoordinatorNullAndNoListeners() throws Exception {
        // Remove any listeners so the list is empty
        clearListeners();
        IOException ex = new IOException("test");
        spyInstance.postIOFailure(ex);
        // Listener must not be invoked
        verify(mockListener, never()).newFailure(any());
        // Coordinator should have been created (non‑null)
        assertNotNull(getRecoveryCoordinator(), "RecoveryCoordinator must be instantiated");
        // Status handling must be called exactly once
        verify(spyInstance, times(1)).addStatusIfCountNotOverLimit(any());
        // presumedClean must become false
        assertFalse(spyInstance.presumedClean, "presumedClean should be false");
    }

    @Test
    void postIOFailureWhenCoordinatorAlreadySetAndListenersPresent() throws Exception {
        // First call creates the coordinator and registers the listener
        IOException first = new IOException("first");
        spyInstance.postIOFailure(first);
        Object firstCoordinator = getRecoveryCoordinator();
        assertNotNull(firstCoordinator, "Coordinator should be created on first failure");
        // clear interaction history
        reset(mockListener);
        // Second call – coordinator already exists, listener present
        IOException second = new IOException("alreadySet");
        spyInstance.postIOFailure(second);
        // Listener must NOT be notified again
        verify(mockListener, never()).newFailure(any());
        // Coordinator must be the same instance
        assertSame(firstCoordinator, getRecoveryCoordinator(), "RecoveryCoordinator must not be recreated");
        // Status handling must be invoked for the second failure
        verify(spyInstance, times(2)).addStatusIfCountNotOverLimit(any());
    }

//     @Test
//     void postIOFailureMultipleListenersAreAllNotified() throws Exception {
//         // Add two extra listeners (total three)
//         RecoveryListener listener2 = mock(RecoveryListener.class);
//         RecoveryListener listener3 = mock(RecoveryListener.class);
//         spyInstance.addRecoveryListener(listener2);
//         spyInstance.addRecoveryListener(listener3);
//         IOException ex = new IOException("multiListener");
//         spyInstance.postIOFailure(ex);
//         // Verify each listener got exactly one notification
//         verify(mockListener, times(1)).newFailure(ex);
//         verify(listener2, times(1)).newFailure(ex);
//         verify(listener3, times(1)).newFailure(ex);
//         // Coordinator created only once
//         assertNotNull(getRecoveryCoordinator(), "Coordinator must be instantiated");
//         // Status handling called once
//         verify(spyInstance, times(1)).addStatusIfCountNotOverLimit(any());
//     }

    @Test
    void postIOFailureWhenPresumedCleanAlreadyFalse() throws IOException, Exception {
        // First failure makes presumedClean false
        spyInstance.postIOFailure(new IOException("first"));
        assertFalse(spyInstance.presumedClean, "presumedClean should be false after first failure");
        // Reset mock to focus on second call
        reset(mockListener);
        // Second failure – presumedClean already false
        IOException second = new IOException("alreadyDirty");
        spyInstance.postIOFailure(second);
        // presumedClean must stay false
        assertFalse(spyInstance.presumedClean, "presumedClean must remain false");
        // Listener should NOT be invoked a second time (coordinator already exists)
        verify(mockListener, never()).newFailure(any());
        // Status handling must still be called for the second exception
        verify(spyInstance, times(2)).addStatusIfCountNotOverLimit(any());
    }

    @Test
    void postIOFailureWithNullExceptionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> spyInstance.postIOFailure(null));
    }

    @Test
    void postIOFailureRespectsStatusCountLimit() throws Exception {
        // The limit is defined in the class as 2 * 4 = 8
        final int LIMIT = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // Invoke exactly LIMIT times – each should add a status
        for (int i = 0; i < LIMIT; i++) {
            spyInstance.postIOFailure(new IOException("ex-" + i));
        }
        // Verify the status helper was called exactly LIMIT times
        verify(spyInstance, times(LIMIT)).addStatusIfCountNotOverLimit(any());
        // The coordinator should have been created on the first call only
        assertNotNull(getRecoveryCoordinator(), "Coordinator must be instantiated");
        // One more invocation – status should NOT be added
        spyInstance.postIOFailure(new IOException("ex-over"));
        // unchanged
        verify(spyInstance, times(LIMIT)).addStatusIfCountNotOverLimit(any());
    }

    @Test
    void postIOFailureWithNullListenerInListThrowsNPE() throws Exception {
        // Insert a null entry into the listeners list
        insertNullListener();
        IOException ex = new IOException("nullListener");
        // The method should throw NPE when trying to invoke the null listener
        NullPointerException npe = assertThrows(NullPointerException.class, () -> spyInstance.postIOFailure(ex));
        // Verify that coordinator was still created before the exception propagated
        assertNotNull(getRecoveryCoordinator(), "Coordinator must be instantiated before NPE");
        // Status handling must have been called once (the call occurs before iteration)
        verify(spyInstance, times(1)).addStatusIfCountNotOverLimit(any());
        // The original exception should be preserved as the cause of the status
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance).addStatusIfCountNotOverLimit(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof ErrorStatus);
        assertSame(ex, captured.getThrowable());
    }

//     @Override
//     public void write(int b) throws IOException {
//         // No‑op – concrete subclasses override the write methods they need.
//     }

//     @Override
//     public void write(byte[] b) throws IOException {
//         // No‑op – concrete subclasses override the write methods they need.
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         // No‑op – concrete subclasses override the write methods they need.
//     }
}