package ch.qos.logback.core;

import ch.qos.logback.core.spi.FilterReply;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.Future;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.stream.IntStream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
// class AppenderBase_clearAllFilters_Test extends UnsynchronizedAppenderBase<String> implements FilterAttachable<String> {

    private TestAppender appender;

    /**
     * Helper that holds the attached filters.
     */
//     protected final FilterAttachableImpl<E> fai = new FilterAttachableImpl<>();

    /**
     * Concrete implementation of the abstract AppenderBase used for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in filter handling.
        }
    }

    /**
     * Base class for appenders that does not perform any synchronization.
     */
    abstract static class UnsynchronizedAppenderBase<E> {

        private volatile boolean started = false;

        private String name;

        public void start() {
            started = true;
        }

        public void stop() {
            started = false;
        }

        public boolean isStarted() {
            return started;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Minimal {@code Filter} interface used by the tests.
     */
    interface Filter<E> {

        FilterReply decide(E event);

        default void stop() {
            // no‑op
        }
    }

    /**
     * Interface exposing filter‑attachment operations.
     */
    interface FilterAttachable<E> {

        void addFilter(Filter<E> newFilter);

        List<Filter<E>> getCopyOfAttachedFiltersList();

        void clearAllFilters();
    }

    /**
     * Concrete implementation that stores filters in a mutable list.
     */
    class FilterAttachableImpl<E> implements FilterAttachable<E> {

        private final List<Filter<E>> filterList = new ArrayList<>();

        @Override
        public void addFilter(Filter<E> newFilter) {
            filterList.add(newFilter);
        }

        @Override
        public List<Filter<E>> getCopyOfAttachedFiltersList() {
            return new ArrayList<>(filterList);
        }

        @Override
        public void clearAllFilters() {
            filterList.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        appender.stop();
        appender = null;
    }

    /**
     * Walks through the attached filter chain and returns the first non‑neutral
     * decision. If all filters return {@code NEUTRAL} (or there are no filters)
     * the method returns {@code NEUTRAL}.
     *
     * @param event the logging event
     * @return the resulting {@link FilterReply}
     */
//     public FilterReply getFilterChainDecision(E event) {
//         for (Filter<String> filter : getCopyOfAttachedFiltersList()) {
//             FilterReply reply = filter.decide(event);
//             if (reply != FilterReply.NEUTRAL) {
//                 return reply;
//             }
//         }
//         return FilterReply.NEUTRAL;
//     }

//     @Test
//     void clearAllFilters_removesAllAttachedFilters() {
//         Filter<String> mockFilter = mock(Filter.class);
//         appender.addFilter(mockFilter);
//         assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Precondition – filter should be attached");
//         appender.clearAllFilters();
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should have been cleared");
//     }

//     @Test
//     void clearAllFilters_onEmptyAppender_leavesListEmpty() {
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: filter list must be empty");
//         assertDoesNotThrow(appender::clearAllFilters);
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "After clearAllFilters the filter list should remain empty");
//     }

//     @Test
//     void clearAllFilters_removesSingleFilter_andDecisionBecomesNeutral() {
//         Filter<String> mockFilter = mock(Filter.class);
//         when(mockFilter.decide(anyString())).thenReturn(FilterReply.DENY);
//         appender.addFilter(mockFilter);
//         assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – one filter should be attached");
//         assertEquals(FilterReply.DENY, appender.getFilterChainDecision("event"), "Filter chain should return DENY before clearing");
//         appender.clearAllFilters();
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters should have been cleared");
//         assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
//     }

//     @Test
//     void clearAllFilters_removesMultipleFilters() {
//         IntStream.range(0, 3).forEach(i -> appender.addFilter(mock(Filter.class)));
//         assertEquals(3, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – three filters should be attached");
//         appender.clearAllFilters();
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "All filters must be removed after clearAllFilters");
//     }

//     @Test
//     void clearAllFilters_isIdempotent_whenCalledTwice() {
//         appender.clearAllFilters();
//         assertDoesNotThrow(appender::clearAllFilters);
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Filter list must remain empty after a second clearAllFilters");
//     }

//     @Test
//     void clearAllFilters_allowsSubsequentAddFilter() {
//         appender.addFilter(mock(Filter.class));
//         appender.addFilter(mock(Filter.class));
//         assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – two filters attached");
//         appender.clearAllFilters();
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "List must be empty after clearAllFilters");
//         Filter<String> newFilter = mock(Filter.class);
//         appender.addFilter(newFilter);
//         assertEquals(1, appender.getCopyOfAttachedFiltersList().size(), "After adding a new filter the list size should be 1");
//     }

//     @Test
//     void clearAllFilters_doesNotChangeStartedState_whenStarted() {
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender must be started before test");
//         appender.addFilter(mock(Filter.class));
//         appender.clearAllFilters();
//         assertTrue(appender.isStarted(), "clearAllFilters must not affect the started state");
//     }

//     @Test
//     void clearAllFilters_doesNotChangeStartedState_whenStopped() {
//         appender.stop();
//         assertFalse(appender.isStarted(), "Appender must be stopped before test");
//         appender.addFilter(mock(Filter.class));
//         appender.clearAllFilters();
//         assertFalse(appender.isStarted(), "clearAllFilters must not start a stopped appender");
//     }

//     @Test
//     void clearAllFilters_preservesAppenderName() {
//         String originalName = "originalName";
//         appender.setName(originalName);
//         appender.addFilter(mock(Filter.class));
//         appender.clearAllFilters();
//         assertEquals(originalName, appender.getName(), "Appender name must remain unchanged after clearAllFilters");
//     }

//     @Test
//     void clearAllFilters_resetsDecision_whenPreviousFilterReturnedDeny() {
//         Filter<String> denyFilter = mock(Filter.class);
//         when(denyFilter.decide(anyString())).thenReturn(FilterReply.DENY);
//         appender.addFilter(denyFilter);
//         assertEquals(FilterReply.DENY, appender.getFilterChainDecision("event"), "Decision should be DENY before clearing");
//         appender.clearAllFilters();
//         assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
//     }

//     @Test
//     void clearAllFilters_resetsDecision_whenPreviousFilterReturnedAccept() {
//         Filter<String> acceptFilter = mock(Filter.class);
//         when(acceptFilter.decide(anyString())).thenReturn(FilterReply.ACCEPT);
//         appender.addFilter(acceptFilter);
//         assertEquals(FilterReply.ACCEPT, appender.getFilterChainDecision("event"), "Decision should be ACCEPT before clearing");
//         appender.clearAllFilters();
//         assertEquals(FilterReply.NEUTRAL, appender.getFilterChainDecision("event"), "After clearing filters the decision must be NEUTRAL");
//     }

//     @Test
//     void clearAllFilters_returnsEmptyCopyAndIsDefensive() {
//         appender.addFilter(mock(Filter.class));
//         appender.addFilter(mock(Filter.class));
//         assertEquals(2, appender.getCopyOfAttachedFiltersList().size(), "Pre‑condition – two filters attached");
//         appender.clearAllFilters();
//         List<Filter<String>> copy = appender.getCopyOfAttachedFiltersList();
//         assertTrue(copy.isEmpty(), "Copy after clearAllFilters must be empty");
//         // Mutate the copy – internal list must stay empty.
//         copy.add(mock(Filter.class));
//         assertTrue(appender.getCopyOfAttachedFiltersList().isEmpty(), "Internal filter list must stay empty after external modification of the copy");
//     }

//     @Test
//     void clearAllFilters_concurrentAddAndClear_noConcurrentModificationException() throws Exception {
//         final int threadCount = 10;
//         final int addsPerThread = 100;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount + 1);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount + 1);
//         List<Future<?>> futures = new ArrayList<>();
//         Runnable addWorker = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < addsPerThread; i++) {
//                     appender.addFilter(mock(Filter.class));
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Runnable clearWorker = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < addsPerThread; i++) {
//                     appender.clearAllFilters();
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(executor.submit(addWorker));
//         }
//         futures.add(executor.submit(clearWorker));
//         startLatch.countDown();
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish in time");
//         for (Future<?> f : futures) {
//             assertDoesNotThrow(f::get, "No exception should be propagated from worker threads");
//         }
//         int finalSize = appender.getCopyOfAttachedFiltersList().size();
//         assertTrue(finalSize >= 0, "Final filter list size must be non‑negative");
//         executor.shutdownNow();
//     }

//     @Test
//     void clearAllFilters_propagatesRuntimeExceptionFromFilterStop() {
//         Filter<String> badFilter = mock(Filter.class);
//         doThrow(new RuntimeException("stop failure")).when(badFilter).stop();
//         appender.addFilter(badFilter);
//         RuntimeException ex = assertThrows(RuntimeException.class, appender::clearAllFilters, "RuntimeException from filter.stop() must propagate");
//         assertEquals("stop failure", ex.getMessage());
//     }

//     @Test
//     void clearAllFilters_propagatesIllegalStateExceptionFromFilterStop() {
//         Filter<String> badFilter = mock(Filter.class);
//         doThrow(new IllegalStateException("illegal state")).when(badFilter).stop();
//         appender.addFilter(badFilter);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, appender::clearAllFilters, "IllegalStateException from filter.stop() must propagate");
//         assertEquals("illegal state", ex.getMessage());
//     }

//     @Test
//     void clearAllFilters_throwsNullPointerExceptionWhenInternalListContainsNull() throws Exception {
//         // Use reflection to inject a null entry into the internal list.
//         Field faiField = AppenderBase_clearAllFilters_Test.class.getDeclaredField("fai");
//         faiField.setAccessible(true);
//         Object faiInstance = faiField.get(this);
//         Field[] faiFields = faiInstance.getClass().getDeclaredFields();
//         Field listField = null;
//         for (Field f : faiFields) {
//             if (List.class.isAssignableFrom(f.getType())) {
//                 listField = f;
//                 break;
//             }
//         }
//         assertNotNull(listField, "Unable to locate internal filter list via reflection");
//         listField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<Filter<String>> internalList = (List<Filter<String>>) listField.get(faiInstance);
//         // Ensure we have a mutable list.
//         if (Collections.unmodifiableList(internalList) == internalList) {
//             internalList = new ArrayList<>(internalList);
//             listField.set(faiInstance, internalList);
//         }
//         internalList.add(null);
//         assertTrue(internalList.contains(null), "Pre‑condition – internal list must contain null");
//         assertThrows(NullPointerException.class, appender::clearAllFilters, "NullPointerException expected when internal filter list contains null");
//     }

//     @Override
//     public void addFilter(Filter<E> newFilter) {
//         fai.addFilter(newFilter);
//     }

//     @Override
//     public List<Filter<E>> getCopyOfAttachedFiltersList() {
//         return fai.getCopyOfAttachedFiltersList();
//     }

    /**
     * Clears all attached filters.
     *
     * <p>Each filter is stopped before removal. Any exception thrown by a
     * filter's {@code stop()} method (including {@code NullPointerException} if
     * a {@code null} filter is present) is allowed to propagate to the caller.
     */
    @Override
    public void clearAllFilters() {
        // Snapshot the current filters.
        List<Filter<String>> copy = getCopyOfAttachedFiltersList();
        for (Filter<String> filter : copy) {
            // This will naturally throw NPE if filter is null.
            filter.stop();
        }
        fai.clearAllFilters();
    }
}