package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class LayoutBase_isStarted_Test {

    /**
     * Simple concrete implementation of {@code LayoutBase} used only for testing.
     */
    private static class TestLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String doLayout(String event) {
            // Minimal implementation – just return the event unchanged.
            return event;
        }
    }

    /**
     * Subclass that overrides {@code start()} but deliberately does NOT call {@code super.start()}.
     */
    private static class NoSuperStartLayout extends LayoutBase<String> {

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String doLayout(String event) {
            return event;
        }

        /**
         * Overridden start that skips the super call – the internal {@code started} flag stays false.
         */
        @Override
        public void start() {
            // Intentionally empty: do not delegate to LayoutBase.start()
        }
    }

    @Test
    void isStarted_ShouldBeFalse_ByDefault() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // then
        assertFalse(layout.isStarted(), "A newly created LayoutBase instance should not be started.");
    }

    @Test
    void isStarted_ShouldBeTrue_AfterStart() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // when
        layout.start();
        // then
        assertTrue(layout.isStarted(), "LayoutBase should report started after invoking start().");
    }

    @Test
    void isStarted_ShouldBeFalse_AfterStop() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // ensure it is started first
        layout.start();
        // when
        layout.stop();
        // then
        assertFalse(layout.isStarted(), "LayoutBase should report not started after invoking stop().");
    }

    @Test
    void isStarted_ShouldRemainFalse_WhenStopWithoutStart() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // when
        // stop without a prior start
        layout.stop();
        // then
        assertFalse(layout.isStarted(), "Calling stop() without a preceding start() must leave the started flag false.");
    }

    @Test
    void isStarted_ShouldRemainTrue_WhenStartCalledMultipleTimes() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // when
        layout.start();
        // second invocation
        layout.start();
        // then
        assertTrue(layout.isStarted(), "Multiple invocations of start() must keep the started flag true.");
    }

    @Test
    void isStarted_ShouldRemainFalse_WhenStopCalledMultipleTimes() {
        // given
        LayoutBase<String> layout = new TestLayout();
        // when
        // first stop (no start before)
        layout.stop();
        // second stop
        layout.stop();
        // then
        assertFalse(layout.isStarted(), "Multiple invocations of stop() must keep the started flag false.");
    }

    @Test
    void isStarted_ShouldBeFalse_WhenSubclassOverridesStartWithoutSuper() {
        // given
        LayoutBase<String> layout = new NoSuperStartLayout();
        // when
        // overridden start does not delegate to super.start()
        layout.start();
        // then
        assertFalse(layout.isStarted(), "A subclass that overrides start() but does NOT call super.start() must leave the internal started flag unchanged.");
    }
}
