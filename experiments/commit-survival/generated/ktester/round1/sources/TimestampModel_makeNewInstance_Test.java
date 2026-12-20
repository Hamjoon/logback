package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampModel_makeNewInstance_Test {

    private TestableTimestampModel original;

    /**
     * Simple concrete subclass exposing the protected {@code makeNewInstance} method.
     */
    private static class TestableTimestampModel extends TimestampModel {

        /**
         * Calls the protected {@code makeNewInstance} implementation of {@link TimestampModel}.
         */
        TimestampModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        original = new TestableTimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references.
        original = null;
    }

    /**
     * Helper that asserts all model fields are {@code null}.
     */
    private static void assertAllFieldsNull(TimestampModel model) {
        assertNull(model.getDatePattern(), "datePattern should be null");
        assertNull(model.getTimeReference(), "timeReference should be null");
        assertNull(model.getScopeStr(), "scopeStr should be null");
        assertNull(model.getKey(), "key should be null");
    }

    @Test
    void makeNewInstance_returnsNewTimestampModelInstance() {
        // given
        // (original instance already created in @BeforeEach)
        // when
        TimestampModel newInstance = original.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(TimestampModel.class, newInstance, "Returned object should be an instance of TimestampModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object from the caller");
    }

    @Test
    void makeNewInstance_returnsInstanceWithDefaultState() {
        // when
        TimestampModel newInstance = original.invokeMakeNewInstance();
        // then
        assertAllFieldsNull(newInstance);
    }

    @Test
    void makeNewInstance_doesNotCopyStateFromCaller() {
        // given: populate original with non‑null values
        original.setDatePattern("yyyy-MM-dd");
        original.setTimeReference("epoch");
        original.setScopeStr("global");
        original.setKey("myKey");
        // when
        TimestampModel newInstance = original.invokeMakeNewInstance();
        // then
        assertAllFieldsNull(newInstance);
    }

    @Test
    void makeNewInstance_originalMutationDoesNotAffectReturnedInstance() {
        // when
        TimestampModel newInstance = original.invokeMakeNewInstance();
        // mutate original after creation
        original.setDatePattern("changed");
        original.setKey("changedKey");
        // then
        assertAllFieldsNull(newInstance);
    }

    @RepeatedTest(3)
    void makeNewInstance_multipleCallsYieldDistinctObjects() {
        // when
        TimestampModel first = original.invokeMakeNewInstance();
        TimestampModel second = original.invokeMakeNewInstance();
        // then
        assertNotSame(first, second, "Each call should produce a distinct instance");
        assertAllFieldsNull(first);
        assertAllFieldsNull(second);
    }

    @Test
    void makeNewInstance_instancesAreIndependentAfterMutation() {
        // given
        TimestampModel first = original.invokeMakeNewInstance();
        TimestampModel second = original.invokeMakeNewInstance();
        // when: mutate only the second instance
        second.setDatePattern("onlySecond");
        second.setKey("onlySecondKey");
        // then: first instance must remain untouched (still null)
        assertNull(first.getDatePattern(), "First instance's datePattern must stay null");
        assertNull(first.getKey(), "First instance's key must stay null");
        // second instance reflects the mutation
        assertEquals("onlySecond", second.getDatePattern());
        assertEquals("onlySecondKey", second.getKey());
    }

    @Test
    void makeNewInstance_returnsExactTimestampModelClass() {
        // when
        TimestampModel newInstance = original.invokeMakeNewInstance();
        // then
        assertEquals(TimestampModel.class, newInstance.getClass(), "Returned object's runtime class must be exactly TimestampModel");
    }

    @Test
    void makeNewInstance_concurrentInvocationsProduceUniqueInstances() throws InterruptedException {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        // Thread‑safe collection to gather results
        ConcurrentLinkedQueue<TimestampModel> results = new ConcurrentLinkedQueue<>();
        // Submit tasks
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    TimestampModel instance = original.invokeMakeNewInstance();
                    results.add(instance);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads
        startLatch.countDown();
        // Wait for all to finish
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish in time");
        executor.shutdownNow();
        // Verify we have exactly THREAD_COUNT distinct instances
        assertEquals(THREAD_COUNT, results.size(), "Should have collected one instance per thread");
        Set<TimestampModel> distinct = new HashSet<>(results);
        assertEquals(THREAD_COUNT, distinct.size(), "All instances must be distinct (no reference duplication)");
        // Additionally ensure each instance is of the correct concrete type
        for (TimestampModel tm : distinct) {
            assertInstanceOf(TimestampModel.class, tm);
            assertEquals(TimestampModel.class, tm.getClass(), "Runtime class must be exactly TimestampModel");
        }
    }
}