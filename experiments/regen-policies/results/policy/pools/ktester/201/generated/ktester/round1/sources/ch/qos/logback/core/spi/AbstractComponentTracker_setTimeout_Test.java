package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_setTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // just return the key as the component
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // never stale for this test – removal depends only on timeout
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    private static class TimeoutScenario {

        final long timeout;

        final String description;

        TimeoutScenario(long timeout, String description) {
            this.timeout = timeout;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " (" + timeout + " ms)";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        tracker = null;
    }

    /**
     * Provides timeout values together with the expected description.
     */
    private static Stream<TimeoutScenario> timeoutScenarios() {
        return Stream.of(new TimeoutScenario(5_000L, "positive timeout"), new TimeoutScenario(0L, "zero timeout"), new TimeoutScenario(-1_000L, "negative timeout"));
    }

    @Test
    void setTimeout_updatesTimeoutValue() {
        // GIVEN: a fresh tracker with the default timeout
        long defaultTimeout = tracker.getTimeout();
        // WHEN: we set a new timeout value
        // add 5 seconds
        long newTimeout = defaultTimeout + 5_000L;
        tracker.setTimeout(newTimeout);
        // THEN: the tracker reports the new timeout
        assertEquals(newTimeout, tracker.getTimeout(), "Tracker should return the timeout value that was set via setTimeout()");
    }

    @Test
    void setTimeout_allowsZeroAndNegativeValues() {
        // GIVEN: a fresh tracker
        // WHEN: we set zero timeout
        tracker.setTimeout(0L);
        // THEN: getTimeout should reflect zero
        assertEquals(0L, tracker.getTimeout(), "Timeout should be set to zero when zero is supplied");
        // WHEN: we set a negative timeout
        long negativeTimeout = -1L;
        tracker.setTimeout(negativeTimeout);
        // THEN: getTimeout should reflect the negative value (the class does not guard against it)
        assertEquals(negativeTimeout, tracker.getTimeout(), "Timeout should be set to the negative value supplied");
    }

    @ParameterizedTest(name = "setTimeout({0}) → getTimeout() returns {0}")
    @MethodSource("timeoutScenarios")
    void setTimeout_variousValues(TimeoutScenario scenario) {
        // GIVEN: a fresh tracker
        assertEquals(AbstractComponentTracker.DEFAULT_TIMEOUT, tracker.getTimeout(), "Pre‑condition: default timeout should be present");
        // WHEN: we set the supplied timeout
        tracker.setTimeout(scenario.timeout);
        // THEN: getTimeout reflects exactly what we set
        assertEquals(scenario.timeout, tracker.getTimeout(), "Timeout should be stored unchanged for a " + scenario.description);
        // AND: maxComponents stays at its default value (the test does not modify it)
        assertEquals(AbstractComponentTracker.DEFAULT_MAX_COMPONENTS, tracker.getMaxComponents(), "setTimeout must not modify maxComponents");
    }

    @Test
    void setTimeout_affectsStaleRemoval_componentIsRemovedWhenStale() {
        // GIVEN: a tracker with a short timeout (2000 ms)
        long timeout = 2_000L;
        tracker.setTimeout(timeout);
        // AND: a component created at timestamp 1000 ms
        String key = "comp1";
        long creationTimestamp = 1_000L;
        tracker.getOrCreate(key, creationTimestamp);
        assertTrue(tracker.allKeys().contains(key), "Component should be present after creation");
        // WHEN: we invoke stale‑removal at now = 4000 ms (difference = 3000 > timeout)
        long now = 4_000L;
        tracker.removeStaleComponents(now);
        // THEN: the component has been removed
        Set<String> remainingKeys = tracker.allKeys();
        assertFalse(remainingKeys.contains(key), "Component '" + key + "' should be removed as it is stale (now - creation > timeout)");
    }

    @Test
    void setTimeout_affectsStaleRemoval_componentRemainsWhenNotStale() {
        // GIVEN: a tracker with a longer timeout (5000 ms)
        long timeout = 5_000L;
        tracker.setTimeout(timeout);
        // AND: a component created at timestamp 1000 ms
        String key = "comp2";
        long creationTimestamp = 1_000L;
        tracker.getOrCreate(key, creationTimestamp);
        assertTrue(tracker.allKeys().contains(key), "Component should be present after creation");
        // WHEN: we invoke stale‑removal at now = 4000 ms (difference = 3000 <= timeout)
        long now = 4_000L;
        tracker.removeStaleComponents(now);
        // THEN: the component is still present
        Set<String> remainingKeys = tracker.allKeys();
        assertTrue(remainingKeys.contains(key), "Component '" + key + "' should remain because it is not stale (now - creation <= timeout)");
    }

    @Test
    void setTimeout_doesNotChangeMaxComponents() {
        // GIVEN: a tracker with a custom maxComponents value
        int initialMax = 10;
        tracker.setMaxComponents(initialMax);
        assertEquals(initialMax, tracker.getMaxComponents(), "Pre‑condition: maxComponents should be set to the initial value");
        // WHEN: we change the timeout
        long newTimeout = 3_000L;
        tracker.setTimeout(newTimeout);
        // THEN: maxComponents is unchanged
        assertEquals(initialMax, tracker.getMaxComponents(), "setTimeout must not alter the maxComponents field");
    }
}