package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
// No additional imports are required for this simple test
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LayoutBase_isStarted_Test {

    private TestLayout layout;

    /**
     * Minimal concrete implementation of {@link LayoutBase} used only for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public void start() {
            // Mimic the typical behaviour of a Layout: set the started flag to true
            this.started = true;
        }

        @Override
        public void stop() {
            // Mimic the typical behaviour of a Layout: set the started flag to false
            this.started = false;
        }

        // The remaining Layout methods are not needed for the isStarted() tests
        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public void setFileHeader(String header) {
        }

        @Override
        public void setFileFooter(String footer) {
        }

        @Override
        public void setPresentationHeader(String header) {
        }

        @Override
        public void setPresentationFooter(String footer) {
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for the isStarted() tests – return a dummy value.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the test intent explicit
        layout = null;
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> actionSequencesProvider() {
//         return Stream.of(Arguments.of("start → start → isStarted == true", (Runnable) (() -> {
//             // invoke start twice on the fresh layout instance
//             layout.start();
//             layout.start();
//         }), true));
//     }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // given – a freshly constructed LayoutBase (via TestLayout)
        // when
        boolean result = layout.isStarted();
        // then
        assertFalse(result, "A newly created layout should not be started");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // when
        layout.start();
        // then
        assertTrue(layout.isStarted(), "Layout should report started after start() is called");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // ensure it is started first
        layout.start();
        // when
        layout.stop();
        // then
        assertFalse(layout.isStarted(), "Layout should report not started after stop() is called");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStopWithoutPriorStart() {
        // when
        layout.stop();
        // then
        assertFalse(layout.isStarted(), "Calling stop() on a never‑started layout must leave started == false");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterMultipleStartCalls() {
        // given – call start() several times
        layout.start();
        // second call should be idempotent
        layout.start();
        // when
        boolean result = layout.isStarted();
        // then
        assertTrue(result, "Multiple consecutive start() calls must keep started == true");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStartStopStartSequence() {
        // given – a start‑stop‑start cycle
        layout.start();
        layout.stop();
        layout.start();
        // when
        boolean result = layout.isStarted();
        // then
        assertTrue(result, "A start‑stop‑start sequence should leave the layout in a started state");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterMultipleStopCalls() {
        // given – call stop() repeatedly (even if never started)
        layout.stop();
        // second call should be idempotent
        layout.stop();
        // when
        boolean result = layout.isStarted();
        // then
        assertFalse(result, "Repeated stop() calls must keep started == false");
    }

    /**
     * Demonstrates how a parameterized test could be used for sequences of actions.
     * Not required by the current specification but kept as an example.
     */
    @ParameterizedTest
    @MethodSource("actionSequencesProvider")
    void isStarted_ParameterizedSequences(String description, Runnable actions, boolean expected) {
        // given – a fresh layout (setupBeforeEach already executed)
        actions.run();
        // when
        boolean actual = layout.isStarted();
        // then
        assertEquals(expected, actual, description);
    }
}