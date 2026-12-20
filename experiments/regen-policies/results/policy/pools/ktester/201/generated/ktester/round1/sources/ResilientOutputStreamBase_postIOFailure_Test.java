package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_postIOFailure_Test {

    private TestResilientOutputStreamBase resilient;

    @Mock
    private RecoveryListener mockListener;

    /**
     * Concrete test implementation that records added {@link Status} objects.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /**
         * List that stores statuses added via {@code addStatusIfCountNotOverLimit}.
         */
        final List<Status> capturedStatuses = new ArrayList<>();

        @Override
        String getDescription() {
            return "TestStream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Not required for the current tests – return a dummy stream.
            return new OutputStream() {

                @Override
                public void write(int b) {
                    /* no‑op */
                }
            };
        }

        /**
         * Instead of delegating to a real {@code StatusManager},
         * we simply keep the status for later assertions.
         */
        @Override
        void addStatusIfCountNotOverLimit(Status s) {
            capturedStatuses.add(s);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resilient = new TestResilientOutputStreamBase();
        // By default we do not add a listener; individual tests add it when needed.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions for the next test.
        Mockito.reset(mockListener);
    }

    /**
     * Verify that the first invocation of {@code postIOFailure} creates a
     * {@link RecoveryCoordinator}, marks the stream as not clean, adds an
     * {@link ErrorStatus}, and notifies registered listeners.
     */
    @Test
    void postIOFailure_createsCoordinatorAndNotifiesListener() throws Exception {
        // pre‑condition: no coordinator yet
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        assertNull(rcField.get(resilient));
        IOException ioException = new IOException("simulated failure");
        // invoke the method under test
        resilient.postIOFailure(ioException);
        // 1️⃣ presumedClean must become false
        assertFalse(resilient.presumedClean, "presumedClean should be false after failure");
        // 2️⃣ a coordinator must have been created
        Object coordinator = rcField.get(resilient);
        assertNotNull(coordinator, "RecoveryCoordinator should be instantiated");
        // 3️⃣ a single ErrorStatus must have been captured with the correct message
        assertEquals(1, resilient.capturedStatuses.size(), "Exactly one status should be recorded");
        Status recorded = resilient.capturedStatuses.get(0);
        assertTrue(recorded instanceof ErrorStatus, "Recorded status must be an ErrorStatus");
        assertTrue(recorded.getMessage().contains("IO failure while writing to TestStream"), "Status message should contain the stream description");
        // 4️⃣ the listener must have been notified exactly once
        verify(mockListener, times(1)).newFailure(ioException);
    }

    /**
     * Verify that subsequent invocations do **not** create a new coordinator
     * nor re‑notify listeners, while still adding a new status and keeping
     * {@code presumedClean} false.
     */
    @Test
    void postIOFailure_whenCoordinatorAlreadyExists_doesNotRecreateOrNotifyAgain() throws Exception {
        // First call – establishes the coordinator and notifies the listener
        IOException firstEx = new IOException("first failure");
        resilient.postIOFailure(firstEx);
        verify(mockListener, times(1)).newFailure(firstEx);
        // isolate the second call's effects
        resilient.capturedStatuses.clear();
        // Reset mock to capture only the second interaction
        Mockito.reset(mockListener);
        // Second call – coordinator already present
        IOException secondEx = new IOException("second failure");
        resilient.postIOFailure(secondEx);
        // Coordinator must still exist (no new instance created)
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        assertNotNull(rcField.get(resilient), "RecoveryCoordinator should still be present");
        // No additional listener notification
        verifyNoInteractions(mockListener);
        // Status list should contain exactly one entry for the second call
        assertEquals(1, resilient.capturedStatuses.size(), "A new status should be recorded for the second failure");
        Status recorded = resilient.capturedStatuses.get(0);
        assertTrue(recorded instanceof ErrorStatus, "Recorded status must be an ErrorStatus");
        assertTrue(recorded.getMessage().contains("IO failure while writing to TestStream"));
        assertFalse(resilient.presumedClean, "presumedClean remains false after subsequent failures");
    }

    @Test
    @DisplayName("First failure creates RecoveryCoordinator, marks not clean and adds an ErrorStatus")
    void postIOFailure_createsCoordinatorAndAddsStatus() throws Exception {
        // pre‑condition: no coordinator yet
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        assertNull(rcField.get(resilient));
        IOException ioException = new IOException("simulated failure");
        resilient.postIOFailure(ioException);
        // 1️⃣ presumedClean must become false
        assertFalse(resilient.presumedClean, "presumedClean should be false after failure");
        // 2️⃣ a coordinator must have been created
        Object coordinator = rcField.get(resilient);
        assertNotNull(coordinator, "RecoveryCoordinator should be instantiated");
        // 3️⃣ exactly one ErrorStatus with correct message
        assertEquals(1, resilient.capturedStatuses.size(), "Exactly one status should be recorded");
        Status recorded = resilient.capturedStatuses.get(0);
        assertTrue(recorded instanceof ErrorStatus, "Recorded status must be an ErrorStatus");
        assertTrue(recorded.getMessage().contains("IO failure while writing to TestStream"), "Status message should contain the stream description");
    }

    @Test
    @DisplayName("Listener registered before first failure is notified exactly once")
    void postIOFailure_listenerNotifiedOnlyOnFirstFailure() throws Exception {
        // register listener before any failure
        resilient.addRecoveryListener(mockListener);
        // first failure – listener should be notified
        IOException first = new IOException("first");
        resilient.postIOFailure(first);
        verify(mockListener, times(1)).newFailure(first);
        // reset mock to capture only the second call
        reset(mockListener);
        resilient.capturedStatuses.clear();
        // second failure – listener must NOT be notified again
        IOException second = new IOException("second");
        resilient.postIOFailure(second);
        verifyNoInteractions(mockListener);
        // still one status per call
        assertEquals(1, resilient.capturedStatuses.size(), "A status should be recorded for the second failure");
    }

    @Test
    @DisplayName("Listener added after coordinator creation is not notified on later failures")
    void postIOFailure_listenerAddedAfterCoordinatorIsNotNotified() throws Exception {
        // 1️⃣ trigger first failure – no listeners yet
        IOException first = new IOException("initial failure");
        resilient.postIOFailure(first);
        assertFalse(resilient.presumedClean);
        // ensure no listener interaction (none added)
        // 2️⃣ add a listener **after** the coordinator exists
        resilient.addRecoveryListener(mockListener);
        // 3️⃣ subsequent failure – listener must NOT be called
        reset(mockListener);
        resilient.capturedStatuses.clear();
        IOException second = new IOException("subsequent failure");
        resilient.postIOFailure(second);
        verifyNoInteractions(mockListener);
        // status should still be added (limit not reached)
        assertEquals(1, resilient.capturedStatuses.size(), "A status should be recorded for the subsequent failure");
    }

    @Test
    @DisplayName("Status count limit (8) prevents further ErrorStatus creation")
    void postIOFailure_respectsStatusCountLimit() throws Exception {
        // invoke postIOFailure 9 times – the 9th call should not add a status
        for (int i = 1; i <= 9; i++) {
            IOException ex = new IOException("failure #" + i);
            resilient.postIOFailure(ex);
        }
        // The base class limits to STATUS_COUNT_LIMIT = 8
        assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT, resilient.capturedStatuses.size(), "Number of recorded statuses must not exceed STATUS_COUNT_LIMIT (8)");
        // Verify that all recorded statuses are ErrorStatus instances
        resilient.capturedStatuses.forEach(s -> assertTrue(s instanceof ErrorStatus, "All recorded statuses should be ErrorStatus"));
    }

    @Test
    @DisplayName("Calling postIOFailure with null throws NullPointerException")
    void postIOFailure_nullIOExceptionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> resilient.postIOFailure(null), "Passing null to postIOFailure must throw NullPointerException");
    }

    @ParameterizedTest(name = "Failure #{index} adds an ErrorStatus when limit not reached")
    @ValueSource(ints = { 1, 2 })
    @DisplayName("First two failures add statuses (limit not yet reached)")
    void postIOFailure_firstTwoCallsAddStatus(int callNumber) throws Exception {
        // Ensure a fresh instance for each parameter execution
        TestResilientOutputStreamBase fresh = new TestResilientOutputStreamBase();
        // invoke postIOFailure 'callNumber' times
        for (int i = 1; i <= callNumber; i++) {
            fresh.postIOFailure(new IOException("failure " + i));
        }
        assertEquals(callNumber, fresh.capturedStatuses.size(), "Captured statuses should equal the number of invocations before reaching the limit");
    }
}
