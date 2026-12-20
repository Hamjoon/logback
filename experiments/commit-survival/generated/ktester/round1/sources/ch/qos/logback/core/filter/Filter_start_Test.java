package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.FilterReply;

@ExtendWith(MockitoExtension.class)
class Filter_start_Test {

    private TestFilter filter;

    /**
     * Concrete implementation of the abstract {@link Filter} for testing purposes.
     */
    private static class TestFilter extends Filter<Object> {

        /**
         * Simple storage for the name – needed for the “name immutability” tests.
         */
        private String name;

        @Override
        public FilterReply decide(Object event) {
            // Not relevant for the start() tests.
            return FilterReply.NEUTRAL;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public boolean isStarted() {
            // Delegate to the implementation provided by ContextAwareBase.
            return super.isStarted();
        }

        @Override
        public void stop() {
            // Delegate to the implementation provided by ContextAwareBase.
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        filter = null;
    }

    @Test
    void start_shouldMarkFilterAsStarted() {
        // Given: a newly created filter that has not been started.
        assertFalse(filter.isStarted(), "Filter should not be started before calling start()");
        // When: start() is invoked.
        filter.start();
        // Then: the filter reports it is started.
        assertTrue(filter.isStarted(), "Filter should be started after calling start()");
    }

    /**
     * A newly created filter must report not started.
     */
    @Test
    void start_shouldReportNotStartedInitially() {
        // Given: a fresh filter instance.
        assertFalse(filter.isStarted(), "Filter should not be started before calling start()");
    }

    /**
     * start() must be idempotent – calling it repeatedly leaves the flag true and throws nothing.
     */
    @Test
    void start_isIdempotent_andDoesNotThrow() {
        // First call – should start the filter.
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started after first start()");
        // Second call – must not change the state and must not throw.
        assertDoesNotThrow(() -> filter.start(), "Calling start() a second time must not throw an exception");
        assertTrue(filter.isStarted(), "Filter should remain started after a second start()");
    }

    /**
     * Setting a name before start() must not be altered by start().
     */
    @Test
    void start_nameImmutability() {
        // Given: a name is set on the filter.
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals(expectedName, filter.getName(), "Name should be set correctly before start()");
        // When: start() is invoked.
        assertDoesNotThrow(() -> filter.start(), "Calling start() after setting a name must not throw an exception");
        // Then: the name remains unchanged.
        assertEquals(expectedName, filter.getName(), "Filter name must remain unchanged after start()");
    }

    /**
     * start() must never throw, even when the filter is already started.
     */
    @Test
    void start_noExceptionWhenAlreadyStarted() {
        // Arrange: start the filter once.
        filter.start();
        assertTrue(filter.isStarted(), "Pre‑condition: filter must be started");
        // Act & Assert: invoking start() again must not throw.
        assertDoesNotThrow(() -> filter.start(), "Invoking start() on an already started filter must not throw");
    }
}
