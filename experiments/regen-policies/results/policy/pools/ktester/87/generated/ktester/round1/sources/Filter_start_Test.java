package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.FilterReply;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Filter_start_Test {

    private TestFilter filter;

    /**
     * Simple concrete filter used for the basic start/stop tests.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // not relevant for these tests
            return null;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public boolean isStarted() {
            // expose the package‑private flag defined in the superclass
            return this.start;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public void stop() {
            this.start = false;
        }

        // Helper field to store the name – the original class does not expose it.
        private String name;
    }

    /**
     * Subclass that overrides {@code start()} **and** calls {@code super.start()}.
     */
    private static class OverridingStartFilterCallsSuper extends TestFilter {

        @Override
        public void start() {
            // custom logic could be placed here
            // important: delegate to the base implementation
            super.start();
        }
    }

    /**
     * Subclass that overrides {@code start()} **without** delegating to {@code super.start()}.
     */
    private static class OverridingStartFilterNoSuper extends TestFilter {

        @Override
        public void start() {
            // intentionally does NOT call super.start()
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestFilter();
        // Ensure a clean state before each test
        assertFalse(filter.isStarted(), "Filter should be stopped before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the filter to avoid side‑effects if future tests are added.
        if (filter != null && filter.isStarted()) {
            filter.stop();
        }
        filter = null;
    }

    @Test
    @DisplayName("start() should set the internal start flag to true")
    void testStartSetsFlag() {
        // Given: a freshly created filter (already verified in @BeforeEach)
        // When
        filter.start();
        // Then
        assertTrue(filter.isStarted(), "Filter should report started after start() is invoked");
    }

    @Test
    @DisplayName("Calling start() multiple times keeps the filter started")
    void testStartIdempotent() {
        // Given
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter must be started");
        // When
        // second call
        filter.start();
        // Then
        assertTrue(filter.isStarted(), "Filter should remain started after subsequent start() calls");
    }

    @Test
    @DisplayName("Initial state: newly created filter is not started")
    void testInitialStateNotStarted() {
        assertFalse(filter.isStarted(), "A freshly instantiated filter must report not started");
    }

    @Test
    @DisplayName("getName() is unaffected by start()")
    void testNameUnchangedByStart() {
        // No name set – should stay null
        filter.start();
        assertNull(filter.getName(), "Name should remain null when never set");
        // Set a name, then start
        // fresh instance
        filter = new TestFilter();
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName(), "Precondition: name must be set");
        filter.start();
        assertEquals("myFilter", filter.getName(), "Name must stay unchanged after calling start()");
    }

    @Test
    @DisplayName("stop() resets flag; start() after stop() sets it again")
    void testStartAfterStop() {
        filter.start();
        assertTrue(filter.isStarted(), "Precondition: filter started");
        filter.stop();
        assertFalse(filter.isStarted(), "Filter must be stopped after stop()");
        filter.start();
        assertTrue(filter.isStarted(), "Filter should be started again after start()");
    }

    @Test
    @DisplayName("stop() without prior start does not error; start() works afterwards")
    void testStopBeforeStart() {
        // stop() on a never‑started filter
        filter.stop();
        assertFalse(filter.isStarted(), "Filter should still be not started");
        // now start
        filter.start();
        assertTrue(filter.isStarted(), "Filter must start correctly after prior stop()");
    }

    @Test
    @DisplayName("start() after setting name keeps the name unchanged")
    void testStartWithPreSetName() {
        filter.setName("preSetName");
        filter.start();
        assertTrue(filter.isStarted(), "Filter must be started");
        assertEquals("preSetName", filter.getName(), "Name set before start() must remain unchanged");
    }

    @Test
    @DisplayName("start() without a name leaves name as null")
    void testStartWithoutName() {
        filter.start();
        assertTrue(filter.isStarted(), "Filter must be started");
        assertNull(filter.getName(), "Name should stay null when it was never set before start()");
    }

    @Test
    @DisplayName("Full lifecycle: start‑start‑stop‑start")
    void testLifecycleInterleaved() {
        filter.start();
        assertTrue(filter.isStarted(), "After first start()");
        // idempotent second start
        filter.start();
        assertTrue(filter.isStarted(), "After second start()");
        filter.stop();
        assertFalse(filter.isStarted(), "After stop()");
        filter.start();
        assertTrue(filter.isStarted(), "After third start()");
    }

    @Test
    @DisplayName("Repeated stop‑start cycles do not throw exceptions")
    void testRepeatedStopStartNoException() {
        Assertions.assertAll(() -> {
            // first stop (no start yet)
            filter.stop();
            filter.start();
            filter.stop();
            filter.start();
            filter.stop();
            filter.start();
        });
        assertTrue(filter.isStarted(), "Filter should be started after the last start() in the cycle");
    }

    @Test
    @DisplayName("Subclass overriding start() and calling super.start() works")
    void testSubclassOverrideCallingSuper() {
        OverridingStartFilterCallsSuper subFilter = new OverridingStartFilterCallsSuper();
        assertFalse(subFilter.isStarted(), "Precondition: subclass not started");
        // should delegate to super.start()
        subFilter.start();
        assertTrue(subFilter.isStarted(), "Subclass that calls super.start() must be reported as started");
    }

    @Test
    @DisplayName("Subclass overriding start() without calling super.start() leaves flag false")
    void testSubclassOverrideWithoutSuper() {
        OverridingStartFilterNoSuper subFilter = new OverridingStartFilterNoSuper();
        assertFalse(subFilter.isStarted(), "Precondition: subclass not started");
        // does NOT set the flag
        subFilter.start();
        assertFalse(subFilter.isStarted(), "If subclass does not call super.start(), the filter remains not started");
    }
}