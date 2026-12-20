package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.OnConsoleStatusListener;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCount_Test {

    /**
     * Instance under test
     */
    private BasicStatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh manager for every test to avoid cross‑test interference
        statusManager = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make the intent explicit
        statusManager = null;
    }

    // (not part of the public API but used only inside this test class)
    private void assertStatusListSize(int expectedSize) {
        List<Status> list = statusManager.getCopyOfStatusList();
        assertNotNull(list, "Status list must never be null");
        assertEquals(expectedSize, list.size(), "Internal status list size should match expected count");
    }

    static Stream<Arguments> largeAdditionProvider() {
        return // equals TAIL_SIZE
        Stream.// equals TAIL_SIZE
        of(// equals TAIL_SIZE
        Arguments.of(1000), Arguments.of(150));
    }

    @Test
    void getCount_initiallyZero() {
        // given – a newly created manager (handled in @BeforeEach)
        // when
        int count = statusManager.getCount();
        // then
        assertEquals(0, count, "A fresh BasicStatusManager should report count 0");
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

    /**
     * Single status addition – the count must become 1.
     */
    @Test
    void getCount_afterSingleStatusAddition() {
        // given
        Status mockStatus = mock(Status.class);
        when(mockStatus.getLevel()).thenReturn(Status.INFO);
        // when
        statusManager.add(mockStatus);
        // then
        assertEquals(1, statusManager.getCount(), "After adding one Status, getCount() must return 1");
    }

    /**
     * Multiple distinct status additions – the count must equal the number added.
     */
    @Test
    void getCount_afterMultipleStatusAdditions() {
        // given
        Status s1 = mock(Status.class);
        when(s1.getLevel()).thenReturn(Status.WARN);
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(Status.ERROR);
        Status s3 = mock(Status.class);
        // DEBUG constant does not exist in Status; use INFO instead
        when(s3.getLevel()).thenReturn(Status.INFO);
        // when
        statusManager.add(s1);
        statusManager.add(s2);
        statusManager.add(s3);
        // then
        assertEquals(3, statusManager.getCount(), "Three added statuses should result in count 3");
    }

    /**
     * Adding a status, clearing, then checking count – must be reset to zero.
     */
    @Test
    void getCount_clearResetsCount() {
        // given
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.INFO);
        statusManager.add(s);
        assertEquals(1, statusManager.getCount(), "Pre‑condition: count should be 1");
        // when
        statusManager.clear();
        // then
        assertEquals(0, statusManager.getCount(), "After clear(), count must be 0");
    }

    /**
     * Concurrent additions from multiple threads – the final count must equal
     * the total number of additions (5 threads × 20 statuses = 100).
     */
    @Test
    void getCount_concurrentAdditions() throws InterruptedException {
        final int threadCount = 5;
        final int addsPerThread = 20;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);
        Runnable adder = () -> {
            try {
                // ensure all threads start together
                startLatch.await();
                for (int i = 0; i < addsPerThread; i++) {
                    // Use a real ErrorStatus – the content does not matter for counting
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
        // wait for completion
        doneLatch.await();
        assertEquals(0, failures.get(), "No thread should have thrown an exception");
        assertEquals(threadCount * addsPerThread, statusManager.getCount(), "Count must equal total number of concurrent additions");
    }

    /**
     * Add two statuses, clear, then add another – final count must be 1.
     */
    @Test
    void getCount_addAfterClear_singleRemaining() {
        // given
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getLevel()).thenReturn(Status.WARN);
        when(s2.getLevel()).thenReturn(Status.ERROR);
        statusManager.add(s1);
        statusManager.add(s2);
        assertEquals(2, statusManager.getCount());
        // when
        statusManager.clear();
        Status s3 = mock(Status.class);
        when(s3.getLevel()).thenReturn(Status.INFO);
        statusManager.add(s3);
        // then
        assertEquals(1, statusManager.getCount(), "After clear and one more addition, count should be 1");
    }

    /**
     * Add a status, clear, then add another – final count must be 1.
     */
    @Test
    void getCount_addAfterClear_simple() {
        // given
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.INFO);
        statusManager.add(s);
        assertEquals(1, statusManager.getCount());
        // when
        statusManager.clear();
        Status s2 = mock(Status.class);
        when(s2.getLevel()).thenReturn(Status.INFO);
        statusManager.add(s2);
        // then
        assertEquals(1, statusManager.getCount(), "Count after clear and a single addition must be 1");
    }

    /**
     * Parameterized test for large numbers of additions (1000 and 150).
     */
    @ParameterizedTest(name = "add {0} statuses → expected count {0}")
    @MethodSource("largeAdditionProvider")
    void getCount_largeNumberOfAdditions(int additionCount) {
        for (int i = 0; i < additionCount; i++) {
            statusManager.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(additionCount, statusManager.getCount(), "Count must reflect the total number of added statuses");
    }

    /**
     * Adding a {@code null} status must throw {@link IllegalArgumentException}
     * and must not modify the internal counter.
     */
    @Test
    void getCount_addNullStatusThrows() {
        // given
        Status nullStatus = null;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> statusManager.add(nullStatus), "Adding null should throw IllegalArgumentException");
        // ensure count unchanged
        assertEquals(0, statusManager.getCount(), "Count must stay at 0 after failed null addition");
    }

    /**
     * Adding a status whose level is {@code Integer.MAX_VALUE} – count should be 1.
     */
    @Test
    void getCount_addStatusWithExtremePositiveLevel() {
        // given
        Status extremeStatus = mock(Status.class);
        when(extremeStatus.getLevel()).thenReturn(Integer.MAX_VALUE);
        // when
        statusManager.add(extremeStatus);
        // then
        assertEquals(1, statusManager.getCount(), "Count must increase even when status level is Integer.MAX_VALUE");
    }

    /**
     * Adding a status whose level is {@code Integer.MIN_VALUE} – count should be 1.
     */
    @Test
    void getCount_addStatusWithExtremeNegativeLevel() {
        // given
        Status extremeStatus = mock(Status.class);
        when(extremeStatus.getLevel()).thenReturn(Integer.MIN_VALUE);
        // when
        statusManager.add(extremeStatus);
        // then
        assertEquals(1, statusManager.getCount(), "Count must increase even when status level is Integer.MIN_VALUE");
    }

    /**
     * Register a listener, then add a status – listener registration must not
     * affect the count.
     */
    @Test
    void getCount_addAfterRegisteringListener(@Mock StatusListener mockListener) {
        // given
        boolean added = statusManager.add(mockListener);
        assertTrue(added, "Listener should be added successfully");
        // when
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(Status.INFO);
        statusManager.add(s);
        // then
        assertEquals(1, statusManager.getCount(), "Adding a status after listener registration must result in count 1");
    }
}
