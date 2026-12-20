package ch.qos.logback.core.model.processor;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import for Mockito.mock
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_newInstance_Test {

    @Test
    void shouldCreateNewInstance() {
        // given – nothing to prepare
        // when
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // then
        assertNotNull(filter, "newInstance() should not return null");
        assertTrue(filter instanceof ChainedModelFilter, "newInstance() should return an instance of ChainedModelFilter");
    }

    @Test
    @DisplayName("newly created instance has an empty modelFilters list")
    void newInstanceShouldHaveEmptyModelFilters() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertNotNull(filter.modelFilters, "modelFilters list must be instantiated");
        assertTrue(filter.modelFilters.isEmpty(), "modelFilters list should be empty for a fresh instance");
    }

    @Test
    @DisplayName("two successive calls produce distinct objects")
    void newInstanceProducesDistinctObjects() {
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        assertNotSame(first, second, "Each call to newInstance() must return a new object");
    }

    @Test
    @DisplayName("each instance owns its own modelFilters list")
    void newInstanceOwnsIndependentModelFilters() {
        ChainedModelFilter first = ChainedModelFilter.newInstance();
        ChainedModelFilter second = ChainedModelFilter.newInstance();
        // modify the first instance
        first.modelFilters.add(mock(ModelFilter.class));
        // verify isolation
        assertEquals(1, first.modelFilters.size(), "First instance should contain the added filter");
        assertEquals(0, second.modelFilters.size(), "Second instance must remain unaffected");
    }

    @Test
    @DisplayName("returned object is exactly ChainedModelFilter (no subclass/proxy)")
    void newInstanceExactClassCheck() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertEquals(ChainedModelFilter.class, filter.getClass(), "The class of the returned instance must be ChainedModelFilter");
    }

    @Test
    @DisplayName("concurrent invocations create independent non‑null instances")
    void newInstanceConcurrency() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<ChainedModelFilter>> tasks = Collections.nCopies(THREAD_COUNT, () -> ChainedModelFilter.newInstance());
        // invoke all tasks
        List<Future<ChainedModelFilter>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // collect results
        Set<ChainedModelFilter> instanceSet = new HashSet<>();
        for (Future<ChainedModelFilter> f : futures) {
            // will rethrow any exception
            ChainedModelFilter instance = f.get();
            assertNotNull(instance, "Instance created in a thread must not be null");
            instanceSet.add(instance);
        }
        // each thread must have produced a unique reference
        assertEquals(THREAD_COUNT, instanceSet.size(), "All concurrently created instances must be distinct");
    }

    @Test
    @DisplayName("internal modelFilters collection is an ArrayList")
    void newInstanceListImplementation() {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        assertTrue(filter.modelFilters instanceof ArrayList, "modelFilters should be instantiated as an ArrayList");
    }

    @Test
    @DisplayName("modelFilters list is mutable – adding a filter succeeds")
    void newInstanceMutability(@Mock ModelFilter mockFilter) {
        ChainedModelFilter filter = ChainedModelFilter.newInstance();
        // act & assert – adding must not throw and size must become 1
        assertDoesNotThrow(() -> filter.modelFilters.add(mockFilter), "Adding a filter to modelFilters should not throw");
        assertEquals(1, filter.modelFilters.size(), "modelFilters size should be 1 after adding a filter");
    }
}
