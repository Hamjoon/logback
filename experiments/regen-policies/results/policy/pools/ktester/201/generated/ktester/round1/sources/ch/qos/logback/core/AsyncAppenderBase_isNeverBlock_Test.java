package ch.qos.logback.core;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

class AsyncAppenderBase_isNeverBlock_Test {

    /**
     * Minimal Logback context used by the appender.
     */
    private Context context;

    /**
     * The appender instance under test.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A status listener to capture any errors that might be emitted during the test.
     */
    private OnConsoleStatusListener statusListener;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context and attach a console status listener so that
        // any internal errors become visible during test failures.
        context = new ContextBase();
        statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
        // Create the appender under test and bind it to the context.
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid stray worker threads.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // Clean up the status listener.
        statusListener.stop();
    }

    /**
     * By default an {@link AsyncAppenderBase} should not be in "never‑block" mode.
     */
    @Test
    void defaultNeverBlockIsFalse() {
        // GIVEN – a freshly created appender (already set up in @BeforeEach)
        // WHEN – we query the flag without having called {@code setNeverBlock}
        boolean result = asyncAppender.isNeverBlock();
        // THEN – the default must be {@code false}
        assertFalse(result, "AsyncAppenderBase should default to neverBlock == false");
    }

    /**
     * After invoking {@link AsyncAppenderBase#setNeverBlock(boolean)} the
     * {@link AsyncAppenderBase#isNeverBlock()} accessor must reflect the new value.
     */
    @Test
    void setNeverBlockTrueIsReflected() {
        // GIVEN – an appender where we explicitly enable never‑block mode
        asyncAppender.setNeverBlock(true);
        // WHEN – we read the flag back
        boolean result = asyncAppender.isNeverBlock();
        // THEN – it must be {@code true}
        assertTrue(result, "AsyncAppenderBase should report neverBlock == true after setting it");
    }

    /**
     * The {@code neverBlock} flag should retain its value after the appender
     * has been started and subsequently stopped.
     */
    @Test
    void neverBlockFlagSurvivesLifecycle() {
        // GIVEN – enable never‑block and start the appender
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should be started");
        // WHEN – we stop the appender
        asyncAppender.stop();
        // THEN – the flag must still be {@code true}
        assertTrue(asyncAppender.isNeverBlock(), "AsyncAppenderBase should retain neverBlock == true after stop/start cycle");
    }

    /**
     * Verify that setting the flag to {@code false} after it has been set to
     * {@code true} works correctly.
     */
    @Test
    void toggleNeverBlockFlag() {
        // GIVEN – enable then disable never‑block
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Flag should be true after first set");
        asyncAppender.setNeverBlock(false);
        // WHEN – we query the flag again
        boolean result = asyncAppender.isNeverBlock();
        // THEN – it must be {@code false}
        assertFalse(result, "AsyncAppenderBase should report neverBlock == false after resetting it");
    }

    /**
     * Setting the flag to the same value it already holds (false) must stay false.
     */
    @Test
    void setNeverBlockFalseWhenAlreadyFalse() {
        // explicit, but default is false as well
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock(), "Calling setNeverBlock(false) when already false should keep the flag false");
    }

    /**
     * Setting the flag to the same value it already holds (true) must stay true.
     */
    @Test
    void setNeverBlockTrueWhenAlreadyTrue() {
        asyncAppender.setNeverBlock(true);
        // second call with same value
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Calling setNeverBlock(true) when already true should keep the flag true");
    }

    /**
     * Toggle the flag multiple times and verify the final state.
     */
    @Test
    void multipleToggleEndsWithTrue() {
        asyncAppender.setNeverBlock(true);
        asyncAppender.setNeverBlock(false);
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "After true → false → true toggling, final flag must be true");
    }

    /**
     * Setting never‑block after the appender has been started must be reflected.
     */
    @Test
    void setNeverBlockAfterStart() {
        asyncAppender.start();
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Flag must be true after calling setNeverBlock(true) on a started appender");
    }

    /**
     * Setting never‑block after the appender has been stopped must still be reflected.
     */
    @Test
    void setNeverBlockAfterStop() {
        asyncAppender.start();
        asyncAppender.stop();
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Flag must be true after calling setNeverBlock(true) on a stopped appender");
    }

    /**
     * Changing an unrelated configuration (queue size) must not affect never‑block.
     */
    @Test
    void unrelatedQueueSizeDoesNotAffectNeverBlock() {
        // unrelated setter
        asyncAppender.setQueueSize(512);
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Never‑block flag must be true regardless of prior queue size changes");
    }

    /**
     * Changing discarding threshold must not affect never‑block.
     */
    @Test
    void discardingThresholdDoesNotAffectNeverBlock() {
        asyncAppender.setDiscardingThreshold(100);
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Never‑block flag must be true regardless of discarding threshold changes");
    }

    /**
     * Changing max flush time must not affect never‑block.
     */
    @Test
    void maxFlushTimeDoesNotAffectNeverBlock() {
        asyncAppender.setMaxFlushTime(2000);
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Never‑block flag must be true regardless of max flush time changes");
    }

    /**
     * After setting true then false, the flag must be false.
     */
    @Test
    void trueThenFalseResultsInFalse() {
        asyncAppender.setNeverBlock(true);
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock(), "Flag must be false after setting true then false");
    }

    /**
     * Adding an appender without touching never‑block must leave the flag at its default false.
     */
    @Test
    void addAppenderDoesNotChangeNeverBlock() {
        // Create a simple mock Appender<Integer>
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = Mockito.mock(Appender.class);
        asyncAppender.addAppender(mockAppender);
        assertFalse(asyncAppender.isNeverBlock(), "Adding an appender should not modify the neverBlock flag (default false)");
    }

    @ParameterizedTest(name = "[{index}] setNeverBlock({0}) when already {0} → expect {0}")
    @CsvSource({ "true, true", "false, false" })
    void setNeverBlockWithSameValueKeepsState(boolean initialValue, boolean expected) {
        // Set the initial value
        asyncAppender.setNeverBlock(initialValue);
        // Call the setter again with the same value
        asyncAppender.setNeverBlock(initialValue);
        // Verify the flag stayed as expected
        assertEquals(expected, asyncAppender.isNeverBlock(), "Calling setNeverBlock with the same value should not change the flag");
    }
}
