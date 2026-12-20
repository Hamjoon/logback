package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;

class FixedWindowRollingPolicy_getMaxWindowSize_Test {

    private TestableFixedWindowRollingPolicy policy;

    /**
     * Subclass that exposes the protected {@code getMaxWindowSize()} as a public method.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {

        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    /**
     * Very small {@link FileAppender} stub used only to satisfy the parent check
     * performed by {@link RollingPolicyBase#start()}.
     *
     * <p>The real {@link FixedWindowRollingPolicy} expects its parent appender to
     * have a non‑null {@code file} property.  The stub therefore sets a dummy
     * file name in its constructor.</p>
     */
    private static class DummyFileAppender extends FileAppender<Object> {

        DummyFileAppender() {
            // The policy checks that the parent appender's "File" option is set.
            // A simple placeholder file name is sufficient for the tests.
            setFile("dummy.log");
        }

        @Override
        public boolean isPrudent() {
            // For the purpose of these tests we do not need prudent mode.
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new TestableFixedWindowRollingPolicy();
        // FixedWindowRollingPolicy requires a context and a file name pattern before start().
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("test-%i.log");
        // Attach a dummy parent to avoid NPE in start().
        DummyFileAppender dummyAppender = new DummyFileAppender();
        dummyAppender.setContext(new ContextBase());
        policy.setParent(dummyAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly required but keeps the pattern consistent.
        policy = null;
    }

    @Test
    void getMaxWindowSize_returnsConstantValue() {
        // GIVEN a freshly created policy (already created in @BeforeEach)
        // WHEN
        int maxWindowSize = policy.exposeGetMaxWindowSize();
        // THEN
        assertEquals(20, maxWindowSize, "FixedWindowRollingPolicy.getMaxWindowSize() should return the constant MAX_WINDOW_SIZE (20)");
    }

    @ParameterizedTest(name = "[{index}] invoke getMaxWindowSize {0} times")
    @ValueSource(ints = { 1, 5, 10 })
    void getMaxWindowSize_multipleInvocations_stable(int repetitions) {
        // GIVEN a fresh instance
        // WHEN we call the method repeatedly
        for (int i = 0; i < repetitions; i++) {
            assertEquals(20, policy.exposeGetMaxWindowSize(), "Value must stay constant across repeated invocations");
        }
    }

    @Test
    void getMaxWindowSize_twoSeparateInstances_sameValue() {
        // GIVEN two independent instances
        TestableFixedWindowRollingPolicy policyA = new TestableFixedWindowRollingPolicy();
        policyA.setContext(new ContextBase());
        policyA.setFileNamePattern("test-%i.log");
        policyA.setParent(new DummyFileAppender());
        TestableFixedWindowRollingPolicy policyB = new TestableFixedWindowRollingPolicy();
        policyB.setContext(new ContextBase());
        policyB.setFileNamePattern("test-%i.log");
        policyB.setParent(new DummyFileAppender());
        // WHEN we query each instance
        int sizeA = policyA.exposeGetMaxWindowSize();
        int sizeB = policyB.exposeGetMaxWindowSize();
        // THEN both must report the same constant
        assertAll(() -> assertEquals(20, sizeA, "First instance should return 20"), () -> assertEquals(20, sizeB, "Second instance should return 20"));
    }

    @Test
    void getMaxWindowSize_afterSettingIndices_unchanged() {
        // GIVEN a policy with altered mutable index fields
        policy.setMaxIndex(100);
        policy.setMinIndex(0);
        // WHEN we query the max window size
        int maxWindowSize = policy.exposeGetMaxWindowSize();
        // THEN it must still be the constant 20
        assertEquals(20, maxWindowSize, "Changing max/min index must not affect getMaxWindowSize()");
    }

    @Test
    void getMaxWindowSize_afterStart_unchanged() throws Exception {
        // GIVEN a policy that has been started (may initialise internal state)
        policy.start();
        // WHEN we query the max window size
        int maxWindowSize = policy.exposeGetMaxWindowSize();
        // THEN it must still be the constant 20
        assertEquals(20, maxWindowSize, "Calling start() must not affect getMaxWindowSize()");
    }

    @Test
    void getMaxWindowSize_reflectionModifiesStaticField() throws Exception {
        // Store original value so we can restore it after the test
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int originalValue = (int) maxWindowSizeField.get(null);
        try {
            // Change the private static field to 30
            maxWindowSizeField.setInt(null, 30);
            // The method should now reflect the new value
            int newValue = policy.exposeGetMaxWindowSize();
            assertEquals(30, newValue, "After reflection change, getMaxWindowSize() should return the updated value (30)");
        } finally {
            // Restore original constant to avoid side‑effects on other tests
            maxWindowSizeField.setInt(null, originalValue);
        }
    }

    @Test
    void getMaxWindowSize_concurrentAccess_consistentResult() throws Exception {
        // GIVEN a thread pool and a latch to start all threads simultaneously
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        // WHEN each thread invokes exposeGetMaxWindowSize()
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // signal readiness
                ready.countDown();
                // wait for the go‑signal
                start.await();
                return policy.exposeGetMaxWindowSize();
            }));
        }
        // Wait until all threads are ready, then release them together
        ready.await();
        start.countDown();
        // Collect results
        List<Integer> results = new ArrayList<>();
        for (Future<Integer> f : futures) {
            results.add(f.get(2, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // THEN every thread must have received the constant 20
        assertEquals(threadCount, results.size(), "All threads should have produced a result");
        results.forEach(value -> assertEquals(20, value, "Concurrent call to getMaxWindowSize() must return 20"));
    }
}
