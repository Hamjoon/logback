package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_stop_Test {

    private TestLayout layout;

    @Mock
    private Context // Mockito mock for Context
    mockContext;

    /**
     * A minimal concrete subclass of {@link LayoutBase} used for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public void start() {
            // The real implementation would contain more logic; for this test we
            // only need to set the started flag to true.
            this.started = true;
        }

        // The remaining abstract methods from Layout<E> are not needed for this
        // test, so they can be left with default (no‑op) implementations.
        @Override
        public String doLayout(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; not strictly necessary but keeps the
        // pattern consistent with the template.
        layout = null;
    }

    @Test
    @DisplayName("stop() should set started flag to false after start()")
    void stopResetsStartedFlag() {
        // given: the layout has been started
        layout.start();
        assertTrue(layout.isStarted(), "Layout should be started after start()");
        // when: stop() is invoked
        layout.stop();
        // then: the started flag must be false
        assertFalse(layout.isStarted(), "Layout should not be started after stop()");
    }

    @Test
    @DisplayName("stop() on an already stopped layout leaves started flag false")
    void stopWhenAlreadyStopped() {
        // given: the layout has never been started (started defaults to false)
        assertFalse(layout.isStarted(), "Layout should initially be not started");
        // when: stop() is invoked
        layout.stop();
        // then: the flag remains false
        assertFalse(layout.isStarted(), "Layout should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() does not modify string fields (fileHeader, fileFooter, presentationHeader, presentationFooter)")
    void stopPreservesStringFields() {
        // given: all string fields are set to distinct non‑null values
        layout.fileHeader = "header";
        layout.fileFooter = "footer";
        layout.presentationHeader = "presHeader";
        layout.presentationFooter = "presFooter";
        // when: stop() is called (started flag may be false or true – irrelevant)
        layout.stop();
        // then: the string fields retain their original values
        assertEquals("header", layout.fileHeader);
        assertEquals("footer", layout.fileFooter);
        assertEquals("presHeader", layout.presentationHeader);
        assertEquals("presFooter", layout.presentationFooter);
    }

    @Test
    @DisplayName("stop() is idempotent when called repeatedly")
    void stopRepeatedCallsAreIdempotent() {
        // given: layout is in its default (not started) state
        assertFalse(layout.isStarted());
        // when/then: invoke stop() multiple times and ensure no exception and flag stays false
        assertDoesNotThrow(() -> {
            layout.stop();
            layout.stop();
            layout.stop();
        });
        assertFalse(layout.isStarted(), "Started flag should remain false after repeated stop() calls");
    }

    @Test
    @DisplayName("start() after stop() sets started flag to true again")
    void startAfterStopRestoresStartedFlag() {
        // given: layout is started then stopped
        layout.start();
        assertTrue(layout.isStarted(), "Precondition: layout must be started");
        layout.stop();
        assertFalse(layout.isStarted(), "Precondition: layout must be stopped");
        // when: start() is invoked again
        layout.start();
        // then: started flag becomes true
        assertTrue(layout.isStarted(), "Layout should be started after start() following a stop()");
    }

    @Test
    @DisplayName("stop() leaves string fields null when they were never set")
    void stopLeavesNullStringFieldsUntouched() {
        // given: all string fields are at their default null value
        assertNull(layout.fileHeader);
        assertNull(layout.fileFooter);
        assertNull(layout.presentationHeader);
        assertNull(layout.presentationFooter);
        // when: stop() is called
        layout.stop();
        // then: they remain null
        assertNull(layout.fileHeader);
        assertNull(layout.fileFooter);
        assertNull(layout.presentationHeader);
        assertNull(layout.presentationFooter);
    }

    @Test
    @DisplayName("stop() does not alter the Context reference")
    void stopPreservesContextReference() {
        // given: a mock Context is set on the layout
        layout.setContext(mockContext);
        assertSame(mockContext, layout.getContext(), "Precondition: context must be set correctly");
        // when: stop() is invoked
        layout.stop();
        // then: the same Context instance is still returned
        assertSame(mockContext, layout.getContext(), "Context reference should be unchanged after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent across start/stop cycles")
    void startStopCyclesIdempotence() {
        // Sequence: start, stop, stop, start, stop, stop
        layout.start();
        assertTrue(layout.isStarted(), "After first start, layout must be started");
        // first stop
        layout.stop();
        assertFalse(layout.isStarted(), "After first stop, layout must be stopped");
        // second stop (idempotent)
        assertDoesNotThrow(layout::stop);
        assertFalse(layout.isStarted(), "After second stop, layout must remain stopped");
        // start again
        layout.start();
        assertTrue(layout.isStarted(), "After second start, layout must be started");
        // third stop
        layout.stop();
        assertFalse(layout.isStarted(), "After third stop, layout must be stopped");
        // fourth stop (idempotent)
        assertDoesNotThrow(layout::stop);
        assertFalse(layout.isStarted(), "After fourth stop, layout must remain stopped");
    }
}
