package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.FilterReply;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_clearAllFilters_Test {

    private TestAppender appender;

    /**
     * Concrete implementation of the abstract AppenderBase used for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in filter handling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestAppender();
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        // in case a test started the appender
        appender.stop();
        appender = null;
    }

    @Test
    void clearAllFilters_removesAllAttachedFilters() {
        // given: an appender with a single attached filter
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        appender.addFilter(mockFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Precondition – filter should be attached");
        // when: clearAllFilters is invoked
        appender.clearAllFilters();
        // then: the internal filter list must be empty
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should have been cleared");
    }

    @Test
    void clearAllFilters_onEmptyAppender_leavesListEmpty() {
        // No filters have been added.
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: filter list must be empty");
        // clearAllFilters should be a no‑op and must not throw.
        assertDoesNotThrow(appender::clearAllFilters);
        // Verify the list is still empty.
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "After clearAllFilters the filter list should remain empty");
    }

    @Test
    void clearAllFilters_removesSingleFilter_andDecisionBecomesNeutral() {
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        when(mockFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(mockFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – one filter should be attached");
        // Decision before clear is DENY.
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("event"), "Filter chain should return DENY before clearing");
        // When
        appender.clearAllFilters();
        // Then
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should have been cleared");
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
    }

    @Test
    void clearAllFilters_removesMultipleFilters() {
        // Attach three distinct mock filters.
        IntStream.range(0, 3).forEach(i -> appender.addFilter(mock(Filter.class)));
        assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – three filters should be attached");
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed after clearAllFilters");
    }

    @Test
    void clearAllFilters_isIdempotent_whenCalledTwice() {
        // First clear on an empty appender – should be safe.
        appender.clearAllFilters();
        // Second clear – still safe and list size stays 0.
        assertDoesNotThrow(appender::clearAllFilters);
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must remain empty after a second clearAllFilters");
    }

    @Test
    void clearAllFilters_allowsSubsequentAddFilter() {
        // Add two filters, clear them, then add a new one.
        appender.addFilter(mock(Filter.class));
        appender.addFilter(mock(Filter.class));
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – two filters attached");
        appender.clearAllFilters();
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "List must be empty after clearAllFilters");
        // Add a new filter after clearing.
        Filter<String> newFilter = mock(Filter.class);
        appender.addFilter(newFilter);
        assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "After adding a new filter the list size should be 1");
    }

    @Test
    void clearAllFilters_doesNotChangeStartedState_whenStarted() {
        appender.start();
        assertTrue(appender.isStarted(), "Appender must be started before test");
        appender.addFilter(mock(Filter.class));
        appender.clearAllFilters();
        assertTrue(appender.isStarted(), "clearAllFilters must not affect the started state");
    }

    @Test
    void clearAllFilters_doesNotChangeStartedState_whenStopped() {
        // Ensure the appender is stopped (default) or explicitly stop it.
        appender.stop();
        assertFalse(appender.isStarted(), "Appender must be stopped before test");
        appender.addFilter(mock(Filter.class));
        appender.clearAllFilters();
        assertFalse(appender.isStarted(), "clearAllFilters must not start a stopped appender");
    }

    @Test
    void clearAllFilters_preservesAppenderName() {
        String originalName = "originalName";
        appender.setName(originalName);
        appender.addFilter(mock(Filter.class));
        appender.clearAllFilters();
        assertEquals(originalName, appender.getName(), "Appender name must remain unchanged after clearAllFilters");
    }

    @Test
    void clearAllFilters_resetsDecision_whenPreviousFilterReturnedDeny() {
        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = mock(Filter.class);
        when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
        appender.addFilter(denyFilter);
        assertEquals(FilterReply.DENY, appender.getFilterChainDecision("event"), "Decision should be DENY before clearing");
        appender.clearAllFilters();
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
    }

    @Test
    void clearAllFilters_resetsDecision_whenPreviousFilterReturnedAccept() {
        @SuppressWarnings("unchecked")
        Filter<String> acceptFilter = mock(Filter.class);
        when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
        appender.addFilter(acceptFilter);
        assertEquals(FilterReply.ACCEPT, appender.getFilterChainDecision("event"), "Decision should be ACCEPT before clearing");
        appender.clearAllFilters();
        assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
    }

    @Test
    void clearAllFilters_returnsEmptyCopyAndIsDefensive() {
        // Attach two filters.
        appender.addFilter(mock(Filter.class));
        appender.addFilter(mock(Filter.class));
        assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – two filters attached");
        // Clear filters.
        appender.clearAllFilters();
        // Obtain a copy; it must be empty.
        List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
        assertTrue(copy.isEmpty(), "Copy after clearAllFilters must be empty");
        // Mutate the copy and verify internal state is unaffected.
        copy.add(mock(Filter.class));
        assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Internal filter list must stay empty after external modification of the copy");
    }

    @Test
    void clearAllFilters_concurrentAddAndClear_noConcurrentModificationException() throws Exception {
        final int threadCount = 10;
        final int addsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount + 1);
        List<Future<?>> futures = new ArrayList<>();
        // Worker that repeatedly adds filters.
        Runnable addWorker = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < addsPerThread; i++) {
                    appender.addFilter(mock(Filter.class));
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        // Worker that repeatedly clears filters.
        Runnable clearWorker = () -> {
            try {
                startLatch.await();
                // Clear a few times while adds are happening.
                for (int i = 0; i < addsPerThread; i++) {
                    appender.clearAllFilters();
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        // Submit add workers.
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(addWorker));
        }
        // Submit the clear worker.
        futures.add(executor.submit(clearWorker));
        // Start all threads.
        startLatch.countDown();
        // Wait for completion.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish in time");
        // Ensure no exception was thrown in any future.
        for (Future<?> f : futures) {
            assertDoesNotThrow(() -> {
                f.get();
            }, "No exception should be propagated from worker threads");
        }
        // The final size must be non‑negative (obviously) and the method must not have thrown.
        int finalSize = appender.getCopyOfAttachedFiltersList().size();
        assertTrue(finalSize >= 0, "Final filter list size must be non‑negative");
        executor.shutdownNow();
    }

    @Test
    void clearAllFilters_propagatesRuntimeExceptionFromFilterStop() {
        @SuppressWarnings("unchecked")
        Filter<String> badFilter = mock(Filter.class);
        // Simulate stop() throwing RuntimeException.
        doThrow(new RuntimeException("stop failure")).when(badFilter).stop();
        appender.addFilter(badFilter);
        RuntimeException ex = assertThrows(RuntimeException.class, appender::clearAllFilters, "RuntimeException from filter.stop() must propagate");
        assertEquals("stop failure", ex.getMessage());
    }

    @Test
    void clearAllFilters_propagatesIllegalStateExceptionFromFilterStop() {
        @SuppressWarnings("unchecked")
        Filter<String> badFilter = mock(Filter.class);
        // Simulate stop() throwing IllegalStateException.
        doThrow(new IllegalStateException("illegal state")).when(badFilter).stop();
        appender.addFilter(badFilter);
        IllegalStateException ex = assertThrows(IllegalStateException.class, appender::clearAllFilters, "IllegalStateException from filter.stop() must propagate");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void clearAllFilters_throwsNullPointerExceptionWhenInternalListContainsNull() throws Exception {
        // Use reflection to inject a null entry into the internal FilterAttachableImpl list.
        Field faiField = AppenderBase.class.getDeclaredField("fai");
        faiField.setAccessible(true);
        Object faiInstance = faiField.get(appender);
        // Find the List field inside FilterAttachableImpl (its name is not part of the public API).
        Field[] faiFields = faiInstance.getClass().getDeclaredFields();
        Field listField = null;
        for (Field f : faiFields) {
            if (List.class.isAssignableFrom(f.getType())) {
                listField = f;
                break;
            }
        }
        assertNotNull(listField, "Unable to locate internal filter list via reflection");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Filter<String>> internalList = (List<Filter<String>>) listField.get(faiInstance);
        // Ensure the list is mutable.
        if (Collections.unmodifiableList(internalList) == internalList) {
            // Replace with a mutable copy if needed.
            internalList = new ArrayList<>(internalList);
            listField.set(faiInstance, internalList);
        }
        // Insert a null entry.
        internalList.add(null);
        assertTrue(internalList.contains(null), "Pre‑condition – internal list must contain null");
        // clearAllFilters should now throw NPE when it attempts to stop the null filter.
        assertThrows(NullPointerException.class, appender::clearAllFilters, "NullPointerException expected when internal filter list contains null");
    }
}
