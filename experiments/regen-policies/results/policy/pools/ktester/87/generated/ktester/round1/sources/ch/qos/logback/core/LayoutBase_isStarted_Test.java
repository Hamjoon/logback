package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LayoutBase_isStarted_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public void start() {
            // The real implementation would perform initialisation.
            // For the purpose of this test we simply set the flag.
            this.started = true;
        }

        @Override
        public void stop() {
            // The real implementation would perform cleanup.
            // For the purpose of this test we simply clear the flag.
            this.started = false;
        }

        // The remaining Layout<E> methods are not needed for the
        // isStarted() tests, but we provide trivial implementations
        // to satisfy the compiler.
        @Override
        public String doLayout(String event) {
            return null;
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void setFileHeader(String header) {
            // no‑op
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public void setFileFooter(String footer) {
            // no‑op
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public void setPresentationHeader(String header) {
            // no‑op
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public void setPresentationFooter(String footer) {
            // no‑op
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the layout is stopped after each test to avoid side effects.
        layout.stop();
        layout = null;
    }

    /**
     * Supplies the sequences described in the JSON test group.
     */
//     private static Stream<Arguments> multipleTransitionsProvider() {
//         return Stream.of(// Sequence: start(), stop(), start() – final state true
//         Arguments.of("Sequence: start(), stop(), start()", new Runnable[] { () -> layout.start(), () -> layout.stop(), () -> layout.start() }, true), // Sequence: start(), stop(), start(), stop() – final state false
//         Arguments.of("Sequence: start(), stop(), start(), stop()", new Runnable[] { () -> layout.start(), () -> layout.stop(), () -> layout.start(), () -> layout.stop() }, false));
//     }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN a freshly constructed layout (started flag defaults to false)
        // WHEN checking the started state
        boolean result = layout.isStarted();
        // THEN it should be false
        assertFalse(result, "Layout should not be started immediately after construction");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN a layout that has not been started yet
        // WHEN start() is invoked
        layout.start();
        // THEN isStarted() should report true
        assertTrue(layout.isStarted(), "Layout should report started after start() call");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN a layout that has been started
        layout.start();
        assertTrue(layout.isStarted(), "Precondition failed: layout should be started");
        // WHEN stop() is invoked
        layout.stop();
        // THEN isStarted() should report false
        assertFalse(layout.isStarted(), "Layout should report not started after stop() call");
    }

    // -----------------------------------------------------------------
    @Test
    void testIsStartedDefault() {
        // GIVEN a freshly constructed layout (started flag defaults to false)
        // WHEN checking the started state
        boolean result = layout.isStarted();
        // THEN it should be false
        assertFalse(result, "A newly instantiated LayoutBase should report not started before any lifecycle method is invoked.");
    }

    // -----------------------------------------------------------------
    @Test
    void testIsStartedAfterStart() {
        // GIVEN a layout that has not been started yet
        // WHEN start() is invoked
        layout.start();
        // THEN isStarted() should report true
        assertTrue(layout.isStarted(), "After invoking start(), LayoutBase should report started.");
    }

    // -----------------------------------------------------------------
    @Test
    void testIsStartedAfterStop() {
        // GIVEN a layout that has been started
        layout.start();
        assertTrue(layout.isStarted(), "Precondition failed: layout should be started");
        // WHEN stop() is invoked
        layout.stop();
        // THEN isStarted() should report false
        assertFalse(layout.isStarted(), "After invoking stop(), LayoutBase should report not started.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleTransitionsProvider")
    void testIsStartedMultipleTransitions(String description, Runnable[] actions, boolean expected) {
        // GIVEN a fresh layout (created by @BeforeEach)
        // WHEN executing the sequence of lifecycle actions
        for (Runnable action : actions) {
            action.run();
        }
        // THEN the final state must match the expected value
        assertEquals(expected, layout.isStarted(), "Final started state does not match expectation for sequence: " + description);
    }

    // -----------------------------------------------------------------
    @Test
    void testIsStartedIdempotentStart() {
        // GIVEN a layout that has not been started yet
        // WHEN start() is called multiple times without an intervening stop()
        layout.start();
        // second call should be idempotent
        layout.start();
        // third call as well
        layout.start();
        // THEN isStarted() must still be true
        assertTrue(layout.isStarted(), "Calling start() repeatedly without stop() must leave the layout in a started state.");
    }

    // -----------------------------------------------------------------
    @Test
    void testIsStartedIdempotentStop() {
        // GIVEN a layout that has been started
        layout.start();
        assertTrue(layout.isStarted(), "Precondition failed: layout should be started");
        // WHEN stop() is called multiple times
        layout.stop();
        // second call should be idempotent
        layout.stop();
        // third call as well
        layout.stop();
        // THEN isStarted() must be false
        assertFalse(layout.isStarted(), "Calling stop() repeatedly after a start() must keep the layout in a not‑started state.");
    }
}