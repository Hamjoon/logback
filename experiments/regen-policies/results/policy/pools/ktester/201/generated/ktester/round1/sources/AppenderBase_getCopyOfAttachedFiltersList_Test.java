package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getCopyOfAttachedFiltersList_Test {

    private TestAppender appender;

    @Mock
    private Filter<String> mockFilter;

    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    @Mock
    private Filter<String> mockFilter3;

    /**
     * Simple concrete implementation of the abstract AppenderBase for testing purposes.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the filter handling behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void returnsEmptyListWhenNoFiltersAdded() {
        // GIVEN – a newly created appender with no filters attached
        // (setup performed in @BeforeEach)
        // WHEN
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertNotNull(filters, "The returned list should never be null");
        assertTrue(filters.isEmpty(), "Expected an empty filter list when none have been added");
    }

    @Test
    void returnsListContainingAddedFilter() {
        // GIVEN
        appender.addFilter(mockFilter);
        // WHEN
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertNotNull(filters, "The returned list should never be null");
        assertEquals(1, filters.size(), "Exactly one filter should be present");
        assertSame(mockFilter, filters.get(0), "The filter in the list should be the one that was added");
    }

    @Test
    void returnsACopyNotTheInternalList() {
        // GIVEN
        appender.addFilter(mockFilter);
        List<Filter<String>> firstCopy = appender.getCopyOfAttachedFiltersList();
        // WHEN – mutate the first copy
        firstCopy.clear();
        // THEN – a new call should still reflect the internally stored filter
        List<Filter<String>> secondCopy = appender.getCopyOfAttachedFiltersList();
        assertEquals(1, secondCopy.size(), "Modifying the previously returned list must not affect the internal filter collection");
        assertSame(mockFilter, secondCopy.get(0), "The internal filter should still be present after external list mutation");
    }

    @Test
    @DisplayName("Returns list containing all added filters in insertion order")
    void returnsListWithMultipleFiltersInOrder() {
        // GIVEN
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        appender.addFilter(mockFilter3);
        // WHEN
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertEquals(3, filters.size(), "Three filters should be present");
        assertEquals(Arrays.asList(mockFilter1, mockFilter2, mockFilter3), filters, "Filters must be returned in the order they were added");
    }

    @Test
    @DisplayName("Snapshot taken before clearAllFilters() remains unchanged after clear")
    void snapshotRemainsAfterClearAllFilters() {
        // GIVEN
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        List<Filter<String>> snapshotBeforeClear = appender.getCopyOfAttachedFiltersList();
        // WHEN
        appender.clearAllFilters();
        List<Filter<String>> snapshotAfterClear = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertEquals(2, snapshotBeforeClear.size(), "Snapshot taken before clear should still contain the two filters");
        assertTrue(snapshotAfterClear.isEmpty(), "After clearAllFilters() the current snapshot must be empty");
    }

    @Test
    @DisplayName("clearAllFilters() results in an empty list regardless of prior filters")
    void clearAllFiltersEmptiesList() {
        // GIVEN
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        appender.addFilter(mockFilter3);
        assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached");
        // WHEN
        appender.clearAllFilters();
        // THEN
        List<Filter<String>> filters = appender.getCopyOfAttachedFiltersList();
        assertNotNull(filters);
        assertTrue(filters.isEmpty(), "Expected empty list after clearAllFilters()");
    }

    @Test
    @DisplayName("Two successive snapshots are distinct objects")
    void snapshotIdentityDiffersAcrossCalls() {
        // GIVEN
        appender.addFilter(mockFilter1);
        // WHEN
        List<Filter<String>> first = appender.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertNotSame(first, second, "Each call must return a new List instance");
        assertEquals(first, second, "Contents should be equal");
    }

    @Test
    @DisplayName("Modifying first snapshot does not affect second snapshot")
    void modifyingFirstSnapshotDoesNotAffectSecond() {
        // GIVEN
        appender.addFilter(mockFilter1);
        List<Filter<String>> snapshotA = appender.getCopyOfAttachedFiltersList();
        // WHEN
        // external mutation
        snapshotA.remove(0);
        List<Filter<String>> snapshotB = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertTrue(snapshotA.isEmpty(), "First snapshot was mutated and should now be empty");
        assertEquals(1, snapshotB.size(), "Second snapshot must still contain the filter");
        assertSame(mockFilter1, snapshotB.get(0));
    }

    @Test
    @DisplayName("addFilter(null) throws NullPointerException and does not modify internal list")
    void nullFilterAdditionThrowsException() {
        // GIVEN – a fresh appender (setup in @BeforeEach)
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.addFilter(null), "addFilter(null) should throw NullPointerException");
        // Verify that the internal list is still empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Internal filter list must remain empty after attempting to add null");
    }

    @Test
    @DisplayName("Snapshot reflects current filters irrespective of started/stopped state")
    void snapshotAfterLifecycleChanges() {
        // GIVEN
        appender.addFilter(mockFilter1);
        appender.addFilter(mockFilter2);
        // start the appender
        appender.start();
        // WHEN
        List<Filter<String>> whileStarted = appender.getCopyOfAttachedFiltersList();
        // stop the appender
        appender.stop();
        List<Filter<String>> whileStopped = appender.getCopyOfAttachedFiltersList();
        // add while stopped
        appender.addFilter(mockFilter3);
        List<Filter<String>> afterAddingWhileStopped = appender.getCopyOfAttachedFiltersList();
        // THEN
        assertEquals(2, whileStarted.size(), "Snapshot while started should contain two filters");
        assertEquals(2, whileStopped.size(), "Snapshot while stopped should still contain two filters");
        assertEquals(3, afterAddingWhileStopped.size(), "Snapshot after adding while stopped should contain three filters");
    }

    @Test
    @DisplayName("Concurrent adds result in a consistent snapshot containing all filters")
    void concurrentAddsYieldConsistentSnapshot() throws InterruptedException {
        // GIVEN
        final int threadCount = 10;
        final int filtersPerThread = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger filterId = new AtomicInteger();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    for (int j = 0; j < filtersPerThread; j++) {
                        // Create a distinct mock for each filter to be able to count them later
                        Filter<String> f = mock(Filter.class);
                        when(f.toString()).thenReturn("filter-" + filterId.incrementAndGet());
                        appender.addFilter(f);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // WHEN
        // let all threads proceed
        startLatch.countDown();
        // wait for all adds to finish
        doneLatch.await();
        executor.shutdownNow();
        List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();
        // THEN
        int expectedTotal = threadCount * filtersPerThread;
        assertEquals(expectedTotal, snapshot.size(), "Snapshot must contain all filters added concurrently");
        // Ensure there are no duplicate references (each mock is unique)
        Set<Filter<String>> distinct = new HashSet<>(snapshot);
        assertEquals(expectedTotal, distinct.size(), "All filters in the snapshot should be distinct");
    }

    @Test
    @DisplayName("Concurrent reads while writes produce consistent snapshots without CME")
    void concurrentReadWhileWrite() throws InterruptedException {
        // GIVEN
        final int writerThreads = 5;
        final int filtersPerWriter = 30;
        ExecutorService writerPool = Executors.newFixedThreadPool(writerThreads);
        CountDownLatch writersReady = new CountDownLatch(writerThreads);
        CountDownLatch startWriting = new CountDownLatch(1);
        CountDownLatch writersDone = new CountDownLatch(writerThreads);
        AtomicInteger filterId = new AtomicInteger();
        for (int i = 0; i < writerThreads; i++) {
            writerPool.submit(() -> {
                writersReady.countDown();
                try {
                    startWriting.await();
                    for (int j = 0; j < filtersPerWriter; j++) {
                        Filter<String> f = mock(Filter.class);
                        when(f.toString()).thenReturn("filter-" + filterId.incrementAndGet());
                        appender.addFilter(f);
                        // Small pause to increase interleaving with the reader
                        Thread.sleep(2);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    writersDone.countDown();
                }
            });
        }
        // Ensure all writer threads are ready before we start the reader loop
        writersReady.await();
        // Reader thread (runs in the test thread)
        List<Integer> observedSizes = new ArrayList<>();
        Thread reader = new Thread(() -> {
            // Continuously read snapshots until writers finish
            while (writersDone.getCount() > 0) {
                List<Filter<String>> snapshot = appender.getCopyOfAttachedFiltersList();
                observedSizes.add(snapshot.size());
                // Very short pause to avoid tight loop
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {
                }
            }
        });
        // WHEN
        reader.start();
        // let writers start adding
        startWriting.countDown();
        // wait for all writers to finish
        writersDone.await();
        // wait for reader to finish
        reader.join();
        writerPool.shutdownNow();
        // THEN
        int expectedFinalSize = writerThreads * filtersPerWriter;
        List<Filter<String>> finalSnapshot = appender.getCopyOfAttachedFiltersList();
        assertEquals(expectedFinalSize, finalSnapshot.size(), "Final snapshot must contain all filters added by writers");
        // Verify that every intermediate size observed is within the legal range
        for (int size : observedSizes) {
            assertTrue(size >= 0 && size <= expectedFinalSize, "Observed snapshot size should be between 0 and the final expected size");
        }
    }
}
