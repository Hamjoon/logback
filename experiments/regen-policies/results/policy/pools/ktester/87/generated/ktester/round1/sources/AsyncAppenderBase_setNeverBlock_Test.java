package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setNeverBlock_Test {

    private Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and appender for each test to avoid cross‑test interference.
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up its worker thread.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    private static Stream<Arguments> provideNeverBlockBehaviorCases() {
        return Stream.of(// default without any call – expect false
        Arguments.of("Default state without invoking setNeverBlock", Collections.emptyList(), false, false), // explicit false – should stay false
        Arguments.of("Explicitly set false once", List.of(false), false, false), // true once – should become true
        Arguments.of("Set true once", List.of(true), true, false), // true twice – idempotent, still true
        Arguments.of("Set true twice (idempotent)", List.of(true, true), true, false), // true → false → true – last call wins
        Arguments.of("Alternating true/false, last call true", List.of(true, false, true), true, false), // false → false – idempotent, still false
        Arguments.of("Set false twice (idempotent)", List.of(false, false), false, false), // ensure no exception is thrown for a valid boolean
        Arguments.of("Valid boolean does not throw", List.of(true), true, false));
    }

    private static Stream<Arguments> provideSideEffectCases() {
        return Stream.of(// neverBlock true + queueSize 512, no start required for getters
        Arguments.of("Set neverBlock true then queueSize 512", // neverBlock calls
        List.of(true), // queueSize to set
        512, // start before calls
        false, // expected neverBlock
        true, // expected queueSize
        512, // no capacity check
        null), // neverBlock false + queueSize 128
        Arguments.of("Set neverBlock false then queueSize 128", List.of(false), 128, false, false, 128, null), // set neverBlock true after start
        Arguments.of("Start appender then set neverBlock true", List.of(true), null, // start before calling setNeverBlock
        true, true, null, null), // set neverBlock false after start
        Arguments.of("Start appender then set neverBlock false", List.of(false), null, true, false, null, null), // three alternating calls, last true wins
        Arguments.of("Three alternating calls, last true wins", List.of(true, false, true), null, false, true, null, null), // two consecutive false calls – idempotent
        Arguments.of("Two consecutive false calls", List.of(false, false), null, false, false, null, null), // verify remaining capacity equals queue size when neverBlock true
        Arguments.of("neverBlock true, verify empty queue capacity", List.of(true), // keep default queue size (256)
        null, // start before checking capacity
        true, true, null, // expect remaining capacity equals queue size
        true));
    }

    @Test
    void defaultNeverBlockIsFalse() {
        // GIVEN – a newly constructed AsyncAppenderBase (setup in @BeforeEach)
        // WHEN – we query the flag without having set it
        boolean result = asyncAppenderBase.isNeverBlock();
        // THEN – the default value must be false
        assertFalse(result, "neverBlock should be false by default");
    }

    @Test
    void setNeverBlockTrueIsReflected() {
        // GIVEN
        asyncAppenderBase.setNeverBlock(true);
        // WHEN
        boolean result = asyncAppenderBase.isNeverBlock();
        // THEN
        assertTrue(result, "neverBlock should be true after setNeverBlock(true)");
    }

    @Test
    void setNeverBlockFalseIsReflected() {
        // GIVEN – first set it to true to ensure a state change
        asyncAppenderBase.setNeverBlock(true);
        assertTrue(asyncAppenderBase.isNeverBlock(), "pre‑condition failed");
        // WHEN – set it back to false
        asyncAppenderBase.setNeverBlock(false);
        // THEN
        assertFalse(asyncAppenderBase.isNeverBlock(), "neverBlock should be false after setNeverBlock(false)");
    }

    @Test
    void neverBlockFlagPersistsAfterStart() {
        // GIVEN – set the flag before starting the appender
        asyncAppenderBase.setNeverBlock(true);
        asyncAppenderBase.start();
        // WHEN – query the flag after the appender has been started
        boolean result = asyncAppenderBase.isNeverBlock();
        // THEN
        assertTrue(result, "neverBlock flag should retain its value after start()");
    }

    @Test
    void neverBlockFlagCanBeChangedAfterStart() {
        // GIVEN – start the appender with the default flag (false)
        asyncAppenderBase.start();
        assertFalse(asyncAppenderBase.isNeverBlock(), "pre‑condition failed");
        // WHEN – change the flag while the appender is running
        asyncAppenderBase.setNeverBlock(true);
        // THEN – the new value should be observable immediately
        assertTrue(asyncAppenderBase.isNeverBlock(), "neverBlock flag should be changeable after start()");
    }

    /**
     * Test group: “setNeverBlock behavior”.
     *
     * Each argument encodes a sequence of calls to {@code setNeverBlock}
     * (including possible repetitions) and the expected final state.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNeverBlockBehaviorCases")
    void setNeverBlockBehavior(String description, List<Boolean> calls, boolean expectedNeverBlock, boolean expectException) {
        // Apply the sequence of setNeverBlock calls.
        for (Boolean value : calls) {
            if (expectException) {
                // The current implementation never throws, but we keep the guard
                // for future‑proofing.
                assertDoesNotThrow(() -> asyncAppenderBase.setNeverBlock(value));
            } else {
                asyncAppenderBase.setNeverBlock(value);
            }
        }
        // Verify the final observable state.
        assertEquals(expectedNeverBlock, asyncAppenderBase.isNeverBlock(), "Final neverBlock state does not match expectation");
    }

    /**
     * Test group: “setNeverBlock side‑effects and interaction with other setters”.
     *
     * Scenarios involve mixing {@code setNeverBlock} with {@code setQueueSize},
     * starting the appender, and checking queue‑related metrics.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSideEffectCases")
    void setNeverBlockSideEffects(String description, List<Boolean> neverBlockCalls, Integer queueSizeToSet, boolean startBeforeCalls, Boolean expectedNeverBlock, Integer expectedQueueSize, Boolean expectRemainingCapacityEqualsQueueSize) {
        // -----------------------------------------------------------------
        // 1. Configure queue size BEFORE start if requested.
        // -----------------------------------------------------------------
        if (queueSizeToSet != null) {
            asyncAppenderBase.setQueueSize(queueSizeToSet);
        }
        // -----------------------------------------------------------------
        // 2. Optionally start the appender (creates the internal queue).
        // -----------------------------------------------------------------
        if (startBeforeCalls) {
            asyncAppenderBase.start();
        }
        // -----------------------------------------------------------------
        // 3. Apply the sequence of setNeverBlock calls.
        // -----------------------------------------------------------------
        for (Boolean nb : neverBlockCalls) {
            asyncAppenderBase.setNeverBlock(nb);
        }
        // -----------------------------------------------------------------
        // 4. If we have not started yet, start now to be able to query
        //    queue‑related methods (they depend on a non‑null BlockingQueue).
        // -----------------------------------------------------------------
        if (!asyncAppenderBase.isStarted()) {
            asyncAppenderBase.start();
        }
        // -----------------------------------------------------------------
        // 5. Assertions
        // -----------------------------------------------------------------
        if (expectedNeverBlock != null) {
            assertEquals(expectedNeverBlock, asyncAppenderBase.isNeverBlock(), "neverBlock flag mismatch");
        }
        if (expectedQueueSize != null) {
            assertEquals(expectedQueueSize.intValue(), asyncAppenderBase.getQueueSize(), "queueSize mismatch");
        }
        if (Boolean.TRUE.equals(expectRemainingCapacityEqualsQueueSize)) {
            assertEquals(asyncAppenderBase.getQueueSize(), asyncAppenderBase.getRemainingCapacity(), "Remaining capacity should equal queue size when queue is empty");
        }
    }
}