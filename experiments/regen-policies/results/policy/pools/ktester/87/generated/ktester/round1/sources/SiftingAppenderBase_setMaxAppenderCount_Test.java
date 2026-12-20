package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setMaxAppenderCount_Test {

    private TestSiftingAppender appender;

    /**
     * Simple concrete implementation used only for testing the setter.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op – not needed for this test
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // deterministic stub
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // deterministic stub
            return System.currentTimeMillis();
        }

        /**
         * Override start so that we do not depend on a real {@link Discriminator}
         * implementation. The test suite injects a stub discriminator via
         * reflection.
         */
        @Override
        public void start() {
            super.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // Provide a minimal discriminator implementation so that start()
        // does not throw NPE. No Mockito stubbing is required.
        Discriminator<String> discriminatorStub = new Discriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                return "stub";
            }

            @Override
            public String getKey() {
                // any constant key is fine for the test
                return "stubKey";
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        };
        setField(appender, "discriminator", discriminatorStub);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger test suites.
        appender = null;
    }

    /* -------------------------------------------------------------
     *  1. Normal positive values (parameterised)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalValuesProvider() {
        return Stream.of(Arguments.of(5, "Typical positive value"), Arguments.of(1, "Minimum positive value"), Arguments.of(1000, "Large positive value"));
    }

    /* -------------------------------------------------------------
     *  2. Edge cases – zero, negative, int bounds
     * ------------------------------------------------------------- */
    private static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(Arguments.of(0, "Zero is allowed"), Arguments.of(-1, "Negative value"), Arguments.of(Integer.MIN_VALUE, "Integer.MIN_VALUE"), Arguments.of(Integer.MAX_VALUE, "Integer.MAX_VALUE"));
    }

    /* -------------------------------------------------------------
     *  7. Sequential updates – series of values
     * ------------------------------------------------------------- */
    private static Stream<Arguments> sequentialUpdatesProvider() {
        return Stream.of(Arguments.of(List.of(5, 10, 5), 5), Arguments.of(List.of(0, -20, 100, 0), 0));
    }

    /* -------------------------------------------------------------
     *  Helper reflection utilities
     * ------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = SiftingAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = SiftingAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void setMaxAppenderCount_updatesInternalField() {
        int newMax = 7;
        appender.setMaxAppenderCount(newMax);
        assertEquals(newMax, appender.getMaxAppenderCount(), "The maxAppenderCount should reflect the value set via setMaxAppenderCount");
    }

    @Test
    void setMaxAppenderCount_allowsZeroAndNegativeValues() {
        int[] testValues = { 0, -1, -42 };
        for (int value : testValues) {
            appender.setMaxAppenderCount(value);
            assertEquals(value, appender.getMaxAppenderCount(), "setMaxAppenderCount should store the exact value provided, even if it is zero or negative");
        }
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("normalValuesProvider")
    void setMaxAppenderCount_normalValues(int value, String description) {
        appender.setMaxAppenderCount(value);
        assertEquals(value, appender.getMaxAppenderCount(), "maxAppenderCount should be set to the provided normal value");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("edgeValuesProvider")
    void setMaxAppenderCount_edgeValues(int value, String description) {
        appender.setMaxAppenderCount(value);
        assertEquals(value, appender.getMaxAppenderCount(), "maxAppenderCount should store edge value unchanged");
    }

    /* -------------------------------------------------------------
     *  3. Idempotence – calling twice with same value
     * ------------------------------------------------------------- */
    @Test
    void setMaxAppenderCount_idempotentSameValue() {
        int value = 10;
        appender.setMaxAppenderCount(value);
        assertEquals(value, appender.getMaxAppenderCount(), "first call should store the value");
        // second call with the same value
        appender.setMaxAppenderCount(value);
        assertEquals(value, appender.getMaxAppenderCount(), "second call with same value should leave field unchanged");
    }

    /* -------------------------------------------------------------
     *  4. Unrelated fields must stay unchanged
     * ------------------------------------------------------------- */
    @Test
    void setMaxAppenderCount_doesNotAffectOtherFields() throws Exception {
        // Prepare mocks for unrelated fields
        AppenderTracker<String> trackerMock = mock(AppenderTracker.class);
        @SuppressWarnings("unchecked")
        AppenderFactory<String> appenderFactoryMock = mock(AppenderFactory.class);
        Duration timeoutMock = new Duration(1234);
        SiftModel siftModelMock = mock(SiftModel.class);
        Discriminator<String> discriminatorMock = mock(Discriminator.class);
        // Inject mocks via reflection
        setField(appender, "appenderTracker", trackerMock);
        setField(appender, "appenderFactory", appenderFactoryMock);
        setField(appender, "timeout", timeoutMock);
        setField(appender, "siftModel", siftModelMock);
        setField(appender, "discriminator", discriminatorMock);
        // Capture references before the setter call
        Object trackerBefore = getField(appender, "appenderTracker");
        Object factoryBefore = getField(appender, "appenderFactory");
        Object timeoutBefore = getField(appender, "timeout");
        Object modelBefore = getField(appender, "siftModel");
        Object discriminatorBefore = getField(appender, "discriminator");
        // Act
        appender.setMaxAppenderCount(20);
        // Verify that unrelated fields are still the same instances
        assertSame(trackerBefore, getField(appender, "appenderTracker"));
        assertSame(factoryBefore, getField(appender, "appenderFactory"));
        assertSame(timeoutBefore, getField(appender, "timeout"));
        assertSame(modelBefore, getField(appender, "siftModel"));
        assertSame(discriminatorBefore, getField(appender, "discriminator"));
    }

    /* -------------------------------------------------------------
     *  5. Default value before any set call
     * ------------------------------------------------------------- */
    @Test
    void getMaxAppenderCount_defaultValue() {
        int expectedDefault = AppenderTracker.DEFAULT_MAX_COMPONENTS;
        assertEquals(expectedDefault, appender.getMaxAppenderCount(), "Before any call, maxAppenderCount should be the default constant");
    }

    /* -------------------------------------------------------------
     *  6. Lifecycle interaction – start / stop before set
     * ------------------------------------------------------------- */
    @Test
    void setMaxAppenderCount_afterStart_noException() {
        // may initialise internal structures
        appender.start();
        assertDoesNotThrow(() -> appender.setMaxAppenderCount(15), "Calling setMaxAppenderCount after start() must not throw");
        assertEquals(15, appender.getMaxAppenderCount());
        appender.stop();
    }

    @Test
    void setMaxAppenderCount_afterStop_noException() {
        appender.start();
        appender.stop();
        assertDoesNotThrow(() -> appender.setMaxAppenderCount(30), "Calling setMaxAppenderCount after stop() must not throw");
        assertEquals(30, appender.getMaxAppenderCount());
    }

    @ParameterizedTest(name = "Sequence {0} -> final {1}")
    @MethodSource("sequentialUpdatesProvider")
    void setMaxAppenderCount_sequentialUpdates(List<Integer> sequence, int expectedFinal) {
        for (int v : sequence) {
            appender.setMaxAppenderCount(v);
        }
        assertEquals(expectedFinal, appender.getMaxAppenderCount(), "After applying the sequence, the final stored value should match the last element");
    }

    /* -------------------------------------------------------------
     *  8. Tracker reference stability
     * ------------------------------------------------------------- */
    @Test
    void setMaxAppenderCount_doesNotReplaceAppenderTracker() throws Exception {
        // Initialise a mock tracker and inject it
        AppenderTracker<String> mockTracker = mock(AppenderTracker.class);
        setField(appender, "appenderTracker", mockTracker);
        // Capture reference before
        Object before = getField(appender, "appenderTracker");
        appender.setMaxAppenderCount(12);
        // Capture after
        Object after = getField(appender, "appenderTracker");
        assertSame(before, after, "AppenderTracker reference must stay identical after setMaxAppenderCount");
    }

    /* -------------------------------------------------------------
     *  9. Concurrent updates – simple thread safety check
     * ------------------------------------------------------------- */
    @Test
    void setMaxAppenderCount_concurrentUpdates() throws InterruptedException {
        int threadCount = 5;
        List<Integer> values = List.of(1, 2, 3, 4, 5);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int val = values.get(i);
            executor.submit(() -> {
                try {
                    startLatch.await();
                    appender.setMaxAppenderCount(val);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All threads should finish within timeout");
        executor.shutdownNow();
        int finalValue = appender.getMaxAppenderCount();
        assertTrue(values.contains(finalValue), "Final value must be one of the values supplied by concurrent threads");
    }
}
