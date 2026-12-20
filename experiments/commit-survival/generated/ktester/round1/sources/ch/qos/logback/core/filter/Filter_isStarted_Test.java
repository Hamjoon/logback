package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Filter_isStarted_Test {

    /**
     * Instance of a concrete {@code Filter} used in the tests.
     */
    private TestFilter<String> filter;

    /**
     * Simple concrete subclass of {@link Filter} for testing purposes.
     */
    private static class TestFilter<E> extends Filter<E> {

        @Override
        public FilterReply decide(E event) {
            // No filtering logic needed for the isStarted() tests.
            return null;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
            // No‑op – name does not influence lifecycle.
        }

        @Override
        public void start() {
            // Mimic the real start behaviour: mark the filter as started.
            this.start = true;
        }

        @Override
        public void stop() {
            // Mimic the real stop behaviour: mark the filter as not started.
            this.start = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter instance before each test.
        filter = new TestFilter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        filter = null;
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN a newly created filter (setup in @BeforeEach)
        // THEN isStarted() must report false
        assertFalse(filter.isStarted(), "A newly instantiated filter should not be started.");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN a filter that has not been started yet
        assertFalse(filter.isStarted());
        // WHEN start() is invoked
        filter.start();
        // THEN isStarted() must report true
        assertTrue(filter.isStarted(), "After invoking start(), the filter should report started.");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN a filter that has been started
        filter.start();
        assertTrue(filter.isStarted());
        // WHEN stop() is invoked
        filter.stop();
        // THEN isStarted() must report false again
        assertFalse(filter.isStarted(), "After invoking stop(), the filter should no longer be started.");
    }

    @Test
    void start_Twice_ShouldRemainStarted() {
        // GIVEN a filter that is started once
        filter.start();
        assertTrue(filter.isStarted());
        // WHEN start() is called a second time
        filter.start();
        // THEN the filter must still be reported as started
        assertTrue(filter.isStarted(), "Calling start() twice should keep the filter in the started state.");
    }

    @Test
    void stop_WithoutPriorStart_ShouldRemainNotStarted() {
        // GIVEN a freshly created filter (not started)
        assertFalse(filter.isStarted());
        // WHEN stop() is invoked
        filter.stop();
        // THEN the filter must still report not started
        assertFalse(filter.isStarted(), "Calling stop() on a never‑started filter should leave it not started.");
    }

    @Test
    void startStopStart_Sequence_ShouldEndStarted() {
        // GIVEN a filter that is started, then stopped
        filter.start();
        filter.stop();
        assertFalse(filter.isStarted());
        // WHEN it is started again
        filter.start();
        // THEN it must report started
        assertTrue(filter.isStarted(), "Sequence start → stop → start should result in a started filter.");
    }

    @Test
    void stop_Twice_AfterSingleStart_ShouldRemainStopped() {
        // GIVEN a filter that has been started once
        filter.start();
        assertTrue(filter.isStarted());
        // WHEN stop() is called twice
        filter.stop();
        filter.stop();
        // THEN the filter must be reported as not started
        assertFalse(filter.isStarted(), "Calling stop() twice after a single start should keep the filter stopped.");
    }

    @Test
    void setName_ShouldNotAffectLifecycle() {
        // GIVEN a newly created filter
        assertFalse(filter.isStarted());
        // WHEN a name is set
        filter.setName("myFilter");
        // THEN lifecycle state must remain unchanged
        assertFalse(filter.isStarted(), "Setting the filter's name must not affect its started state.");
    }

    @Test
    void anonymousSubclass_InheritsDefaultLifecycle() {
        // GIVEN an anonymous subclass that does NOT override start()/stop()
        Filter<String> anonFilter = new Filter<>() {

            @Override
            public FilterReply decide(String event) {
                return null;
            }

            @Override
            public String getName() {
                return null;
            }

            @Override
            public void setName(String name) {
                // No‑op
            }
        };
        // WHEN start() is invoked on the anonymous instance
        anonFilter.start();
        // THEN isStarted() must report true
        assertTrue(anonFilter.isStarted(), "Anonymous subclass should inherit the default lifecycle; after start() it must be started.");
    }
}