package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class Filter_start_Test {

    private TestFilter filter;

    /**
     * Concrete subclass used only for testing the {@code start()} behaviour.
     */
    private static class TestFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public String getName() {
            return "test-filter";
        }

        @Override
        public void setName(String name) {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the filter is stopped after each test to avoid side effects.
        filter.stop();
    }

    /**
     * Verifies that {@code start()} sets the internal {@code start} flag to {@code true}
     * and that {@code isStarted()} reports the same state.
     */
    @Test
    void start_setsStartedFlag() throws Exception {
        // pre‑condition: filter has not been started yet
        assertFalse(filter.isStarted(), "Filter should not be started before calling start()");
        // invoke the method under test
        filter.start();
        // post‑condition: the internal flag must be true
        assertTrue(filter.isStarted(), "Filter should report started after start()");
        // additionally, verify the actual field value via reflection (defensive check)
        Field startField = Filter.class.getDeclaredField("start");
        startField.setAccessible(true);
        boolean fieldValue = (boolean) startField.get(filter);
        assertTrue(fieldValue, "Internal 'start' field must be true after start()");
    }

    /**
     * Calling {@code start()} repeatedly must leave the filter in a started state.
     */
    @Test
    void start_idempotent() {
        // first call
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started after the first start()");
        // second call – should remain started
        filter.start();
        assertTrue(filter.isStarted(), "Filter should stay started after subsequent start() calls");
    }

    /**
     * Confirm that {@code start()} works correctly on an anonymous concrete
     * subclass that implements {@code decide(E)}. The test also ensures that
     * the subclass's own logic does not interfere with the start flag.
     */
    @Test
    void start_onAnonymousSubclass() throws Exception {
        // Create an anonymous subclass of Filter<String>
        Filter<String> anonymousFilter = new Filter<String>() {

            @Override
            public FilterReply decide(String event) {
                // simple logic for the purpose of the test
                return event != null ? FilterReply.ACCEPT : FilterReply.DENY;
            }

            @Override
            public String getName() {
                return "anonymous-filter";
            }

            @Override
            public void setName(String name) {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        };
        // pre‑condition: not started
        assertFalse(anonymousFilter.isStarted(), "Anonymous filter should not be started initially");
        // act
        anonymousFilter.start();
        // post‑condition: started
        assertTrue(anonymousFilter.isStarted(), "Anonymous filter should be started after start()");
        // verify the private field via reflection (same as in the first test)
        Field startField = Filter.class.getDeclaredField("start");
        startField.setAccessible(true);
        boolean fieldValue = (boolean) startField.get(anonymousFilter);
        assertTrue(fieldValue, "Internal 'start' field of anonymous filter must be true after start()");
    }
}