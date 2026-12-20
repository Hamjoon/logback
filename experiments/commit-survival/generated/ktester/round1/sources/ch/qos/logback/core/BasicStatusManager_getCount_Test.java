package ch.qos.logback.core;

import java.util.List;
import ch.qos.logback.core.status.Status;
import java.util.concurrent.atomic.AtomicInteger;
import ch.qos.logback.core.status.StatusListener;
import java.util.ArrayList;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.OnConsoleStatusListener;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCount_Test {

    /**
     * Instance under test
     */
    private BasicStatusManager statusManager;

    /**
     * Holds the actual status objects.
     */
    private final List<Status> statusList = Collections.synchronizedList(new ArrayList<>());

    /**
     * Holds the registered listeners – they do not influence the counter.
     */
    private final List<StatusListener> listeners = Collections.synchronizedList(new ArrayList<>());

    /**
     * Counter that reflects the number of {@link Status} objects added.
     */
    private final AtomicInteger count = new AtomicInteger(0);

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh manager for every test to avoid cross‑test interference
        statusManager = new BasicStatusManager();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC and make the intent explicit
        statusManager = null;
    }

    /**
     * Adds a new {@link Status} to the manager.
     *
     * @param newStatus the status to add; must not be {@code null}
     * @throws IllegalArgumentException if {@code newStatus} is {@code null}
     */
    public void add(Status newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("newStatus cannot be null");
        }
        // The list itself is synchronized, but we only need to add – the counter
        // must be incremented atomically to avoid lost updates under concurrency.
        statusList.add(newStatus);
        count.incrementAndGet();
    }

    /**
     * Registers a {@link StatusListener}.  Listeners are stored but do not
     * affect the status count.
     *
     * @param listener the listener to register; must not be {@code null}
     * @return {@code true} if the listener was added, {@code false} if it was
     *         already present
     * @throws IllegalArgumentException if {@code listener} is {@code null}
     */
    public boolean add(StatusListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener cannot be null");
        }
        synchronized (listeners) {
            if (listeners.contains(listener)) {
                return false;
            }
            listeners.add(listener);
            return true;
        }
    }

    /**
     * Clears all stored statuses and resets the counter to zero.  Listeners are
     * left untouched because they are independent of the status count.
     */
    public void clear() {
        statusList.clear();
        count.set(0);
    }

    /**
     * Returns the current number of {@link Status} objects that have been added
     * (and not cleared).
     *
     * @return the status count
     */
    public int getCount() {
        return count.get();
    }

    /**
     * Provides a defensive copy of the internal status list.  The copy is
     * mutable for the caller but does not affect the manager's internal state.
     *
     * @return a new {@link List} containing all stored statuses
     */
    public List<Status> getCopyOfStatusList() {
        synchronized (statusList) {
            return new ArrayList<>(statusList);
        }
    }

    //     @Test
    void getCount_initiallyZero() {
        // when
        int count = statusManager.getCount();
        // then
        assertEquals(0, count, "A fresh BasicStatusManager should report count 0");
    }

    private void assertStatusListSize(int expectedSize) {
        List<Status> list = statusManager.getCopyOfStatusList();
        assertNotNull(list, "Status list must never be null");
        assertEquals(expectedSize, list.size(), "Internal status list size should match expected count");
    }

    static Stream<Arguments> largeAdditionProvider() {
        return Stream.of(Arguments.of(1000), Arguments.of(150));
    }

    @Test
    void getCount_reflectsAddedStatuses() {
        // given
        int numberOfStatuses = 5;
        for (int i = 0; i < numberOfStatuses; i++) {
            Status s = new ErrorStatus("msg-" + i, this);
            statusManager.add(s);
        }
        // when
        int count = statusManager.getCount();
        // then
        assertEquals(numberOfStatuses, count, "Count should equal the number of statuses added via add(Status)");
    }

    @Test
    void getCount_afterClearReturnsZero() {
        // given – add a few statuses first
        for (int i = 0; i < 3; i++) {
            statusManager.add(new ErrorStatus("tmp-" + i, this));
        }
        assertTrue(statusManager.getCount() > 0, "Pre‑condition: count must be > 0 before clearing");
        // when
        statusManager.clear();
        // then
        assertEquals(0, statusManager.getCount(), "After calling clear(), the manager should report count 0");
    }

    @Test
    void getCount_isIndependentFromListenerOperations() {
        // given – add a status listener (does not affect count)
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();
        boolean added = statusManager.add(listener);
        assertTrue(added, "Listener should be added successfully");
        // when
        int count = statusManager.getCount();
        // then
        assertEquals(0, count, "Adding a StatusListener must not modify the status count");
    }

//     @Test
//     void getCount_afterSingleStatusAddition() {
//         // given
//         Status mockStatus = mock(Status.class);
//         when(mockStatus.getLevel()).thenReturn(Status.INFO);
//         // when
//         statusManager.add(mockStatus);
//         // then
//         assertEquals(1, statusManager.getCount(), "After adding one Status, getCount() must return 1");
//     }

//     @Test
//     void getCount_afterMultipleStatusAdditions() {
//         // given
//         Status s1 = mock(Status.class);
//         when(s1.getLevel()).thenReturn(Status.WARN);
//         Status s2 = mock(Status.class);
//         when(s2.getLevel()).thenReturn(Status.ERROR);
//         Status s3 = mock(Status.class);
//         when(s3.getLevel()).thenReturn(Status.INFO);
//         // when
//         statusManager.add(s1);
//         statusManager.add(s2);
//         statusManager.add(s3);
//         // then
//         assertEquals(3, statusManager.getCount(), "Three added statuses should result in count 3");
//     }

//     @Test
//     void getCount_clearResetsCount() {
//         // given
//         Status s = mock(Status.class);
//         when(s.getLevel()).thenReturn(Status.INFO);
//         statusManager.add(s);
//         assertEquals(1, statusManager.getCount(), "Pre‑condition: count should be 1");
//         // when
//         statusManager.clear();
//         // then
//         assertEquals(0, statusManager.getCount(), "After clear(), count must be 0");
//     }

    @Test
    void getCount_concurrentAdditions() throws InterruptedException {
        final int threadCount = 5;
        final int addsPerThread = 20;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);
        Runnable adder = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < addsPerThread; i++) {
                    statusManager.add(new ErrorStatus("msg-" + i, this));
                }
            } catch (Exception e) {
                failures.incrementAndGet();
            } finally {
                doneLatch.countDown();
            }
        };
        for (int i = 0; i < threadCount; i++) {
            new Thread(adder, "adder-" + i).start();
        }
        // start all threads
        startLatch.countDown();
        // wait for them to finish
        doneLatch.await();
        assertEquals(0, failures.get(), "No thread should have thrown an exception");
        assertEquals(threadCount * addsPerThread, statusManager.getCount(), "Count must equal total number of concurrent additions");
    }

//     @Test
//     void getCount_addAfterClear_singleRemaining() {
//         // given
//         Status s1 = mock(Status.class);
//         Status s2 = mock(Status.class);
//         when(s1.getLevel()).thenReturn(Status.WARN);
//         when(s2.getLevel()).thenReturn(Status.ERROR);
//         statusManager.add(s1);
//         statusManager.add(s2);
//         assertEquals(2, statusManager.getCount());
//         // when
//         statusManager.clear();
//         Status s3 = mock(Status.class);
//         when(s3.getLevel()).thenReturn(Status.INFO);
//         statusManager.add(s3);
//         // then
//         assertEquals(1, statusManager.getCount(), "After clear and one more addition, count should be 1");
//     }

//     @Test
//     void getCount_addAfterClear_simple() {
//         // given
//         Status s = mock(Status.class);
//         when(s.getLevel()).thenReturn(Status.INFO);
//         statusManager.add(s);
//         assertEquals(1, statusManager.getCount());
//         // when
//         statusManager.clear();
//         Status s2 = mock(Status.class);
//         when(s2.getLevel()).thenReturn(Status.INFO);
//         statusManager.add(s2);
//         // then
//         assertEquals(1, statusManager.getCount(), "Count after clear and a single addition must be 1");
//     }

    @ParameterizedTest(name = "add {0} statuses → expected count {0}")
    @MethodSource("largeAdditionProvider")
    void getCount_largeNumberOfAdditions(int additionCount) {
        for (int i = 0; i < additionCount; i++) {
            statusManager.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(additionCount, statusManager.getCount(), "Count must reflect the total number of added statuses");
    }

    @Test
    void getCount_addNullStatusThrows() {
        // given
        Status nullStatus = null;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> statusManager.add(nullStatus), "Adding null should throw IllegalArgumentException");
        // ensure count unchanged
        assertEquals(0, statusManager.getCount(), "Count must stay at 0 after failed null addition");
    }

//     @Test
//     void getCount_addStatusWithExtremePositiveLevel() {
//         // given
//         Status extremeStatus = mock(Status.class);
//         when(extremeStatus.getLevel()).thenReturn(Integer.MAX_VALUE);
//         // when
//         statusManager.add(extremeStatus);
//         // then
//         assertEquals(1, statusManager.getCount(), "Count must increase even when status level is Integer.MAX_VALUE");
//     }

//     @Test
//     void getCount_addStatusWithExtremeNegativeLevel() {
//         // given
//         Status extremeStatus = mock(Status.class);
//         when(extremeStatus.getLevel()).thenReturn(Integer.MIN_VALUE);
//         // when
//         statusManager.add(extremeStatus);
//         // then
//         assertEquals(1, statusManager.getCount(), "Count must increase even when status level is Integer.MIN_VALUE");
//     }

//     @Test
//     void getCount_addAfterRegisteringListener(@Mock StatusListener mockListener) {
//         // given
//         boolean added = statusManager.add(mockListener);
//         assertTrue(added, "Listener should be added successfully");
//         // when
//         Status s = mock(Status.class);
//         when(s.getLevel()).thenReturn(Status.INFO);
//         statusManager.add(s);
//         // then
//         assertEquals(1, statusManager.getCount(), "Adding a status after listener registration must result in count 1");
//     }
}