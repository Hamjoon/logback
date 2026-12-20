package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.stream.Stream;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getMaxComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // trivial component
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // never stale for the test
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        tracker = null;
    }

    /**
     * Parameter source for extreme integer values.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> extremeValuesProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), org.junit.jupiter.params.provider.Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void defaultMaxComponents_isReturned() {
        // The default is whatever the abstract class initialises it to.
        // We simply verify that the getter returns the same value as the field
        // after construction (no mutation performed).
        // protected field accessible in subclass
        int expected = tracker.maxComponents;
        assertEquals(expected, tracker.getMaxComponents(), "getMaxComponents should return the default maxComponents value");
    }

    @Test
    void setMaxComponents_changesReturnedValue() {
        int newMax = 7;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents(), "After calling setMaxComponents, getMaxComponents should reflect the new value");
    }

    @Test
    void setMaxComponents_zeroIsAllowed() {
        tracker.setMaxComponents(0);
        assertEquals(0, tracker.getMaxComponents(), "Setting maxComponents to zero should be reflected by the getter");
    }

    @Test
    void setMaxComponents_negativeIsReflected() {
        int negative = -3;
        tracker.setMaxComponents(negative);
        assertEquals(negative, tracker.getMaxComponents(), "Negative values are accepted by the setter and returned by the getter");
    }

    @Test
    void multipleSetMaxComponents_callsLastValueWins() {
        tracker.setMaxComponents(3);
        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents(), "The last call to setMaxComponents should determine the returned value");
    }

    @ParameterizedTest(name = "setMaxComponents({0}) should be reflected as {1}")
    @MethodSource("extremeValuesProvider")
    void extremeIntegerValues_areReflected(int input, int expected) {
        tracker.setMaxComponents(input);
        assertEquals(expected, tracker.getMaxComponents(), "Extreme integer values must be stored and returned unchanged");
    }

    @Test
    void maxComponents_unchanged_by_componentLifecycleOperations() {
        // Set an initial value
        int initial = 4;
        tracker.setMaxComponents(initial);
        // Invoke a few lifecycle methods that *should not* touch maxComponents
        // should return null (no component yet)
        tracker.find("key1");
        // creates a component
        tracker.getOrCreate("key2", System.currentTimeMillis());
        // no stale components
        tracker.removeStaleComponents(System.currentTimeMillis());
        // Verify the getter still returns the original value
        assertEquals(initial, tracker.getMaxComponents(), "Component lifecycle methods must not modify maxComponents");
    }

    @Test
    void concurrentModification_doesNotAffect_getMaxComponents_visibility() throws Exception {
        final int targetValue = 10;
        final int iterations = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        // Thread A: repeatedly sets the value
        Runnable setter = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    tracker.setMaxComponents(targetValue);
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        // Thread B: repeatedly reads the value
        Callable<Boolean> getter = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < iterations; i++) {
                    if (tracker.getMaxComponents() != targetValue) {
                        // visibility problem detected
                        return false;
                    }
                }
                return true;
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(setter);
        Future<Boolean> getterResult = executor.submit(getter);
        // Release both threads
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();
        executor.shutdownNow();
        assertTrue(getterResult.get(), "All reads of getMaxComponents should see the value set by the other thread");
    }

    @Test
    void defaultMaxComponents_afterFreshSubclassInstantiation() throws Exception {
        // Create a fresh instance without calling setMaxComponents
        TestComponentTracker freshTracker = new TestComponentTracker();
        // Obtain the constant DEFAULT_MAX_COMPONENTS via reflection
        Field defaultField = AbstractComponentTracker.class.getDeclaredField("DEFAULT_MAX_COMPONENTS");
        defaultField.setAccessible(true);
        int expectedDefault = (int) defaultField.get(null);
        assertEquals(expectedDefault, freshTracker.getMaxComponents(), "A new tracker instance must return the class constant DEFAULT_MAX_COMPONENTS");
    }
}
