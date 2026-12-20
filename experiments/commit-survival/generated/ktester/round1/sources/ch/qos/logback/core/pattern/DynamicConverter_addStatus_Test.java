package ch.qos.logback.core.pattern;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.StatusListener;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashSet;
import org.junit.jupiter.api.*;
import java.util.concurrent.ExecutorService;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;
// static imports for Mockito and JUnit assertions
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class DynamicConverter_addStatus_Test implements ContextAware {

    private TestDynamicConverter converter;

    // the spied internal ContextAwareBase
    private ContextAwareBase spyCab;

    /**
     * Holds all {@link Status} objects that have been added to this instance.
     * The list is synchronized to allow safe concurrent modifications.
     */
    protected List<Status> statusList = Collections.synchronizedList(new ArrayList<>());

    /**
     * Concrete implementation of the abstract DynamicConverter for testing purposes.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // Minimal implementation – the conversion logic is irrelevant for this test.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Instantiate the concrete converter.
        converter = new TestDynamicConverter();
        // Replace the internal ContextAwareBase (field `cab`) with a Mockito spy so that we can verify
        // interactions on it.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        ContextAwareBase originalCab = (ContextAwareBase) cabField.get(converter);
        this.spyCab = spy(originalCab);
        cabField.set(converter, this.spyCab);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; no other cleanup needed.
        converter = null;
        spyCab = null;
    }

    @Test
    void addStatus_delegatesToContextAwareBase(@Mock Status mockStatus) throws Exception {
        // GIVEN: a mocked Status instance (provided by Mockito via @Mock).
        // WHEN: the method under test is invoked.
        converter.addStatus(mockStatus);
        // THEN: the internal ContextAwareBase should receive the same Status.
        // Retrieve the spied ContextAwareBase to verify the interaction.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        ContextAwareBase spyCab = (ContextAwareBase) cabField.get(converter);
        verify(spyCab, times(1)).addStatus(mockStatus);
    }

    /**
     * Helper to retrieve the private {@code statusList} from {@link ContextAwareBase}.
     */
    @SuppressWarnings("unchecked")
    private List<Status> getCabStatusList() throws Exception {
        Field statusListField = ContextAwareBase.class.getDeclaredField("statusList");
        statusListField.setAccessible(true);
        return (List<Status>) statusListField.get(spyCab);
    }

    @Test
    void addStatus_nullStatus_recordsError() throws Exception {
        // Capture the size before the call.
        List<Status> before = new ArrayList<>(getCabStatusList());
        // WHEN: pass a null status.
        converter.addStatus(null);
        // THEN: an error status should have been added.
        List<Status> after = getCabStatusList();
        assertEquals(before.size() + 1, after.size(), "Status list size should increase by one after adding null");
        Status added = after.get(after.size() - 1);
        assertNotNull(added, "Added status must not be null");
        assertTrue(added.getMessage().toLowerCase().contains("null status"), "Error message should mention 'null status'");
    }

    @Test
    void addStatus_multipleCalls_accumulatesInOrder(@Mock Status s1, @Mock Status s2, @Mock Status s3) throws Exception {
        // GIVEN distinct mock statuses.
        when(s1.getMessage()).thenReturn("first");
        when(s2.getMessage()).thenReturn("second");
        when(s3.getMessage()).thenReturn("third");
        // WHEN: add them sequentially.
        converter.addStatus(s1);
        converter.addStatus(s2);
        converter.addStatus(s3);
        // THEN: verify order and identity.
        List<Status> list = getCabStatusList();
        assertEquals(3, list.size(), "Exactly three statuses should be stored");
        assertSame(s1, list.get(0), "First status should be the first added object");
        assertSame(s2, list.get(1), "Second status should be the second added object");
        assertSame(s3, list.get(2), "Third status should be the third added object");
    }

    @Test
    void addStatus_duplicateStatus_allowsDuplicates(@Mock Status dup) throws Exception {
        // WHEN: add the same mock twice.
        converter.addStatus(dup);
        converter.addStatus(dup);
        // THEN: both entries exist and are the same reference.
        List<Status> list = getCabStatusList();
        assertEquals(2, list.size(), "Two statuses should be present");
        assertSame(dup, list.get(0), "First entry must be the duplicate instance");
        assertSame(dup, list.get(1), "Second entry must be the same duplicate instance");
    }

    @Test
    void addStatus_withThrowable_preservesThrowable() throws Exception {
        // Create a real Status implementation that holds a throwable.
        RuntimeException cause = new RuntimeException("boom");
        Status statusWithThrowable = new ch.qos.logback.core.status.ErrorStatus("error", null, cause);
        // WHEN
        converter.addStatus(statusWithThrowable);
        // THEN
        List<Status> list = getCabStatusList();
        assertEquals(1, list.size(), "One status should be stored");
        Status stored = list.get(0);
        assertSame(statusWithThrowable, stored, "Stored status must be the same instance");
        assertEquals(cause, stored.getThrowable(), "Throwable attached to the status must be preserved");
        assertEquals("error", stored.getMessage(), "Message must be preserved");
    }

    @Test
    void addStatus_afterStop_isStillForwarded() throws Exception {
        // GIVEN: stop the converter.
        converter.stop();
        // WHEN: add a status.
        Status status = new ch.qos.logback.core.status.InfoStatus("after stop", null);
        converter.addStatus(status);
        // THEN: status is still recorded.
        List<Status> list = getCabStatusList();
        assertEquals(1, list.size(), "Status should be recorded even after stop");
        assertSame(status, list.get(0), "Recorded status must be the one added after stop");
    }

    @Test
    void addStatus_concurrentCalls_threadSafety() throws Exception {
        final int COUNT = 100;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(COUNT);
        // Prepare distinct mock statuses.
        List<Status> mockStatuses = new ArrayList<>(COUNT);
        for (int i = 0; i < COUNT; i++) {
            Status mock = mock(Status.class);
            when(mock.getMessage()).thenReturn("c" + i);
            mockStatuses.add(mock);
        }
        // Submit tasks that wait on the start latch then invoke addStatus.
        for (int i = 0; i < COUNT; i++) {
            final Status s = mockStatuses.get(i);
            executor.submit(() -> {
                try {
                    startLatch.await();
                    converter.addStatus(s);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all tasks to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish in time");
        executor.shutdownNow();
        // Verify that all 100 statuses are present and each is the exact instance added.
        List<Status> stored = getCabStatusList();
        assertEquals(COUNT, stored.size(), "Exactly 100 statuses should have been recorded");
        // Use a set to ensure each mock appears exactly once.
        Set<Status> storedSet = new HashSet<>(stored);
        assertEquals(COUNT, storedSet.size(), "All stored statuses must be distinct instances");
        assertTrue(storedSet.containsAll(mockStatuses), "Stored statuses must match the ones supplied concurrently");
    }

    /**
     * Adds a {@link Status} to this {@code ContextAwareBase}.  If the supplied
     * status is {@code null} an error status is recorded instead (mirroring the
     * behaviour of the real Logback implementation).
     *
     * @param status the status to add; may be {@code null}
     */
    @Override
    public void addStatus(Status status) {
        if (status == null) {
            // Record an error indicating that a null status was supplied.
            addError("null status");
        } else {
            statusList.add(status);
        }
    }

    /**
     * Records an error message.  In the real Logback library this would also
     * forward the message to the attached {@link StatusManager}.  For the test
     * suite it is sufficient to create an {@link ErrorStatus} and store it in
     * {@link #statusList}.
     *
     * @param msg the error message
     */
//     @Override
//     public void addError(String msg) {
//         // Record the error together with its throwable.
//         Status errorStatus = new ch.qos.logback.core.status.ErrorStatus(msg, this, ex);
//         statusList.add(errorStatus);
//     }

    @Override
    public void addInfo(String msg) {
        // No‑op for the purposes of the tests.
    }

    @Override
    public void addWarn(String msg) {
        // No‑op for the purposes of the tests.
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // Record the error together with its throwable.
        Status errorStatus = new ch.qos.logback.core.status.ErrorStatus(msg, this, ex);
        statusList.add(errorStatus);
    }

    @Override
    public void setContext(Context context) {
        // No‑op – context handling is not needed for the tests.
    }

    @Override
    public Context getContext() {
        // Not required for the tests.
        return null;
    }

//     @Override
//     public void addStatusListener(StatusListener listener) {
//         // No‑op – listeners are not used in the tests.
//     }

//     @Override
//     public void removeStatusListener(StatusListener listener) {
//         // No‑op – listeners are not used in the tests.
//     }

//     @Override
//     public List<Status> getCopyOfStatusList() {
//         // Return a snapshot to avoid concurrent‑modification issues.
//         synchronized (statusList) {
//             return new ArrayList<>(statusList);
//         }
//     }

//     @Override
//     public boolean isStarted() {
//         // The converter's lifecycle is managed elsewhere; returning true is safe.
//         return true;
//     }

//     @Override
//     public void start() {
//         // No‑op.
//     }

//     @Override
//     public void stop() {
//         // No‑op.
//     }
}