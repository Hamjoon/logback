package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyLong;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SimpleInvocationGate_isTooSoon_Test {

    /**
     * The gate instance under test.
     */
    private SimpleInvocationGate gate;

    /**
     * Increment duration used for the gate (1 second = 1000 ms).
     */
    private static final Duration ONE_SECOND = new Duration(1_000L);

    /**
     * Helper data holder for the parameterised tests.
     */
    private static class TestSpec {

        final String description;

        // increment used to construct the gate
        final Duration increment;

        // argument passed to isTooSoon
        final long currentTime;

        // expected boolean return value
        final boolean expectedResult;

        // true ⇒ spy atomicNext and force failure
        final boolean mockCompareAndSetFail;

        TestSpec(String description, Duration increment, long currentTime, boolean expectedResult, boolean mockCompareAndSetFail) {
            this.description = description;
            this.increment = increment;
            this.currentTime = currentTime;
            this.expectedResult = expectedResult;
            this.mockCompareAndSetFail = mockCompareAndSetFail;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh gate for each test to avoid state leakage.
        gate = new SimpleInvocationGate(ONE_SECOND);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern symmetric.
        gate = null;
    }

    /**
     * Provides the test specifications extracted from the JSON document.
     */
    private static Stream<Arguments> isTooSoonProvider() {
        return Stream.of(// 1. currentTime == -1  → false (gate should ignore everything)
        Arguments.of(new TestSpec("When currentTime is -1 the method should bypass all gating logic and return false", SimpleInvocationGate.DEFAULT_INCREMENT, -1L, false, false)), // 2. First call after construction with default increment (60 s) → false
        Arguments.of(new TestSpec("First call after construction (atomicNext == 0) with currentTime == 0 and default increment", SimpleInvocationGate.DEFAULT_INCREMENT, 0L, false, false)), // 3. Call before the next allowed moment (30 ms < atomicNext) → true
        Arguments.of(new TestSpec("After the previous call atomicNext was set to 60 000 ms; calling with 30 ms should be too soon", SimpleInvocationGate.DEFAULT_INCREMENT, 30L, true, false)), // 4. Simulated race where compareAndSet fails → true
        Arguments.of(new TestSpec("Simulate a race: compareAndSet fails, method must return true", SimpleInvocationGate.DEFAULT_INCREMENT, // equal to the default increment (60 s)
        60_000L, true, true)), // 5. Boundary test near Long.MAX_VALUE with a small increment (20 ms) → false
        Arguments.of(new TestSpec("Current time close to Long.MAX_VALUE, increment causes overflow – should still return false", new Duration(20L), // Long.MAX_VALUE - 7
        9_223_372_036_854_775_800L, false, false)), // 6. Zero‑increment scenario – every call should return false
        Arguments.of(new TestSpec("Zero‑increment gate: every call returns false (never too soon)", new Duration(0L), 1_000L, false, false)));
    }

    @Test
    @DisplayName("isTooSoon returns false when currentTime is -1")
    void returnsFalseWhenCurrentTimeIsMinusOne() {
        // given
        long currentTime = -1L;
        // when
        boolean result = gate.isTooSoon(currentTime);
        // then
        assertFalse(result, "Method should return false for currentTime == -1");
        // atomicNext must stay at its initial value (0)
        assertEquals(0L, gate.atomicNext.get(), "atomicNext should remain unchanged");
    }

    @Test
    @DisplayName("First call with time >= atomicNext returns false and updates atomicNext")
    void firstCallAdvancesAtomicNext() {
        // given
        // atomicNext starts at 0, so condition is true
        long currentTime = 0L;
        // when
        boolean result = gate.isTooSoon(currentTime);
        // then
        assertFalse(result, "First successful call should not be considered 'too soon'");
        long expectedNext = currentTime + ONE_SECOND.getMilliseconds();
        assertEquals(expectedNext, gate.atomicNext.get(), "atomicNext should be advanced by the increment");
    }

    @Test
    @DisplayName("Subsequent call before the next allowed time returns true")
    void subsequentCallBeforeNextReturnsTrue() {
        // given
        long firstCallTime = 0L;
        // advances atomicNext to 1000
        gate.isTooSoon(firstCallTime);
        // when
        // still 0, which is < atomicNext (1000)
        boolean secondResult = gate.isTooSoon(firstCallTime);
        // then
        assertTrue(secondResult, "Call occurring before the next allowed time must be 'too soon'");
        // atomicNext must stay unchanged
        long expectedNext = firstCallTime + ONE_SECOND.getMilliseconds();
        assertEquals(expectedNext, gate.atomicNext.get(), "atomicNext should not change on a 'too soon' call");
    }

    @Test
    @DisplayName("Call with time exactly at the next allowed moment returns false")
    void callExactlyAtNextAllowedTimeReturnsFalse() {
        // given
        long firstCallTime = 0L;
        // sets atomicNext to 1000
        gate.isTooSoon(firstCallTime);
        // 1000 ms
        long exactNextTime = gate.atomicNext.get();
        // when
        boolean result = gate.isTooSoon(exactNextTime);
        // then
        assertFalse(result, "Call exactly at the next allowed time should not be 'too soon'");
        long expectedNext = exactNextTime + ONE_SECOND.getMilliseconds();
        assertEquals(expectedNext, gate.atomicNext.get(), "atomicNext should be advanced again after a successful call");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isTooSoonProvider")
    void testIsTooSoon(TestSpec spec) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the gate with the required increment
        // -----------------------------------------------------------------
        SimpleInvocationGate gate = new SimpleInvocationGate(spec.increment);
        // For the race‑condition case we replace the atomicNext with a Mockito spy
        // that forces compareAndSet to return false.
        if (spec.mockCompareAndSetFail) {
            AtomicLong realAtomic = new AtomicLong(0L);
            AtomicLong spyAtomic = Mockito.spy(realAtomic);
            // Force compareAndSet to always return false regardless of arguments.
            Mockito.doReturn(false).when(spyAtomic).compareAndSet(anyLong(), anyLong());
            // Inject the spy into the gate via reflection (field is package‑private).
            Field f = SimpleInvocationGate.class.getDeclaredField("atomicNext");
            f.setAccessible(true);
            f.set(gate, spyAtomic);
        }
        // If the test case expects a “successful first call” we need to prime the
        // gate so that atomicNext is already set (e.g. for case 3 we first call
        // with time 0 to advance atomicNext).  The JSON cases are sequential, but
        // each test must be independent, therefore we mimic the required state
        // manually.
        if (spec.description.contains("30 ms")) {
            // Simulate the previous successful call that set atomicNext to 60 000 ms.
            gate.isTooSoon(0L);
        }
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        boolean result = gate.isTooSoon(spec.currentTime);
        // -----------------------------------------------------------------
        // Assert – verify the return value and the internal atomicNext when
        // appropriate.
        // -----------------------------------------------------------------
        assertEquals(spec.expectedResult, result, "Unexpected result for case: " + spec.description);
        // When the method returns false it means the compareAndSet succeeded
        // (or currentTime == -1).  In those situations atomicNext must be updated
        // to currentTime + increment (wrapping is allowed).
        if (!spec.expectedResult && spec.currentTime != -1L) {
            long expectedNext = spec.currentTime + spec.increment.getMilliseconds();
            assertEquals(expectedNext, gate.atomicNext.get(), "atomicNext should be advanced after a successful call");
        }
        // When the method returns true the internal value must stay unchanged.
        if (spec.expectedResult) {
            // For the race‑condition case we already forced compareAndSet to fail,
            // therefore atomicNext must remain whatever it was before the call.
            // For the “too soon” case (30 ms) we know it should be 60 000 ms.
            long expectedNext;
            if (spec.description.contains("30 ms")) {
                // 60 000 ms
                expectedNext = spec.increment.getMilliseconds();
            } else if (spec.mockCompareAndSetFail) {
                // we never updated it
                expectedNext = 0L;
            } else {
                // generic fallback – the value should be unchanged from its initial state
                expectedNext = gate.atomicNext.get();
            }
            assertEquals(expectedNext, gate.atomicNext.get(), "atomicNext must stay unchanged when method reports 'too soon'");
        }
    }
}