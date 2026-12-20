package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FixedDelay_nextDelay_Test {

    // Instance created with the two‑argument constructor
    private FixedDelay fixedDelayTwoArgs;

    // Instance created with the one‑argument constructor
    private FixedDelay fixedDelayOneArg;

    @BeforeEach
    void setupBeforeEach() {
        // initialDelay = 100, subsequentDelay = 200
        fixedDelayTwoArgs = new FixedDelay(100L, 200L);
        // delay = 150 for both initial and subsequent
        // The one‑argument constructor expects an int, so we pass an int literal.
        fixedDelayOneArg = new FixedDelay(150);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        fixedDelayTwoArgs = null;
        fixedDelayOneArg = null;
    }

    /**
     * Helper that creates a {@link FixedDelay} instance using the two‑argument
     * constructor.
     */
    private FixedDelay createFixedDelay(long initialDelay, long subsequentDelay) {
        return new FixedDelay(initialDelay, subsequentDelay);
    }

    /**
     * Executes a series of {@code nextDelay()} calls and asserts that the
     * returned values match the expected sequence.
     */
    private void assertDelaySequence(FixedDelay fd, long[] expected, String group) {
        for (int i = 0; i < expected.length; i++) {
            long actual = fd.nextDelay();
            assertEquals(expected[i], actual, String.format("[%s] Call %d returned %d but expected %d", group, i + 1, actual, expected[i]));
        }
    }

    static Stream<Arguments> initialDelayBehaviorProvider() {
        return Stream.of(// first case – three calls to verify stabilization
        Arguments.of("first call 0L, second & later calls 100L", 0L, 100L, new long[] { 0L, 100L, 100L }), // second case – only the third call is asserted (the first two are covered above)
        Arguments.of("third call continues to return 100L", 0L, 100L, new long[] { 0L, 100L, 100L }));
    }

    static Stream<Arguments> subsequentDelayZeroProvider() {
        return Stream.of(Arguments.of("first call 50L, then always 0L", 50L, 0L, new long[] { 50L, 0L, 0L }));
    }

    static Stream<Arguments> negativeDelayProvider() {
        return Stream.of(Arguments.of("first call 10L, then -5L thereafter", 10L, -5L, new long[] { 10L, -5L, -5L }));
    }

    static Stream<Arguments> largeDelayValuesProvider() {
        return Stream.of(Arguments.of("first call 9223372036854775806L, then 9223372036854775807L thereafter", 9223372036854775806L, 9223372036854775807L, new long[] { 9223372036854775806L, 9223372036854775807L, 9223372036854775807L }));
    }

    static Stream<Arguments> mixedSignDelaysProvider() {
        return Stream.of(Arguments.of("initial -50L, subsequent 100L", -50L, 100L, new long[] { -50L, 100L, 100L }), Arguments.of("initial 25L, subsequent -75L", 25L, -75L, new long[] { 25L, -75L, -75L }));
    }

    @Test
    @DisplayName("nextDelay() returns the initial delay first and then the subsequent delay on subsequent calls")
    void testNextDelay_TwoArgumentConstructor() {
        // given – already set up in @BeforeEach
        // when
        long firstCall = fixedDelayTwoArgs.nextDelay();
        long secondCall = fixedDelayTwoArgs.nextDelay();
        long thirdCall = fixedDelayTwoArgs.nextDelay();
        // then
        assertEquals(100L, firstCall, "First call should return the initial delay");
        assertEquals(200L, secondCall, "Second call should return the subsequent delay");
        assertEquals(200L, thirdCall, "Further calls should keep returning the subsequent delay");
    }

    @Test
    @DisplayName("nextDelay() returns the same value for both initial and subsequent delays when using the single‑argument constructor")
    void testNextDelay_OneArgumentConstructor() {
        // given – already set up in @BeforeEach
        // when
        long firstCall = fixedDelayOneArg.nextDelay();
        long secondCall = fixedDelayOneArg.nextDelay();
        // then
        assertEquals(150L, firstCall, "First call should return the delay supplied to the one‑arg constructor");
        assertEquals(150L, secondCall, "Subsequent calls should return the same delay");
    }

    @Test
    @DisplayName("nextDelay() works correctly with zero delay")
    void testNextDelay_ZeroDelay() {
        FixedDelay zeroDelay = new FixedDelay(0L, 0L);
        long first = zeroDelay.nextDelay();
        long second = zeroDelay.nextDelay();
        assertEquals(0L, first, "Zero initial delay should be returned on first call");
        assertEquals(0L, second, "Zero subsequent delay should be returned on later calls");
    }

    @Test
    @DisplayName("nextDelay() works correctly with negative delays")
    void testNextDelay_NegativeDelay() {
        FixedDelay negativeDelay = new FixedDelay(-10L, -20L);
        long first = negativeDelay.nextDelay();
        long second = negativeDelay.nextDelay();
        assertEquals(-10L, first, "First call should return the negative initial delay");
        assertEquals(-20L, second, "Second call should return the negative subsequent delay");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("initialDelayBehaviorProvider")
    @DisplayName("InitialDelayBehavior – first call returns initialDelay then subsequentDelay")
    void testInitialDelayBehavior(String description, long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fd = createFixedDelay(initialDelay, subsequentDelay);
        assertDelaySequence(fd, expected, "InitialDelayBehavior");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("subsequentDelayZeroProvider")
    @DisplayName("SubsequentDelayZero – subsequent delay is zero")
    void testSubsequentDelayZero(String description, long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fd = createFixedDelay(initialDelay, subsequentDelay);
        assertDelaySequence(fd, expected, "SubsequentDelayZero");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeDelayProvider")
    @DisplayName("NegativeDelay – handling of negative subsequent delay")
    void testNegativeDelay(String description, long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fd = createFixedDelay(initialDelay, subsequentDelay);
        assertDelaySequence(fd, expected, "NegativeDelay");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeDelayValuesProvider")
    @DisplayName("LargeDelayValues – edge of long range")
    void testLargeDelayValues(String description, long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fd = createFixedDelay(initialDelay, subsequentDelay);
        assertDelaySequence(fd, expected, "LargeDelayValues");
    }

    @Test
    @DisplayName("NoInputScenario – default constructor yields always 0")
    void testNoInputScenario() {
        // The class does not expose a no‑arg constructor, but the description
        // refers to a scenario where both fields are 0. We can simulate it
        // with the two‑arg constructor.
        FixedDelay fd = new FixedDelay(0L, 0L);
        assertDelaySequence(fd, new long[] { 0L, 0L, 0L }, "NoInputScenario");
    }

    @Test
    @DisplayName("SameInitialAndSubsequentDelay – both delays equal")
    void testSameInitialAndSubsequentDelay() {
        FixedDelay fd = new FixedDelay(200L, 200L);
        assertDelaySequence(fd, new long[] { 200L, 200L, 200L, 200L }, "SameInitialAndSubsequentDelay");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mixedSignDelaysProvider")
    @DisplayName("MixedSignDelays – sign changes between initial and subsequent")
    void testMixedSignDelays(String description, long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fd = createFixedDelay(initialDelay, subsequentDelay);
        assertDelaySequence(fd, expected, "MixedSignDelays");
    }

    @Test
    @DisplayName("ExtremeNegativeDelay – Long.MIN_VALUE as subsequent delay")
    void testExtremeNegativeDelay() {
        FixedDelay fd = new FixedDelay(0L, Long.MIN_VALUE);
        assertDelaySequence(fd, new long[] { 0L, Long.MIN_VALUE, Long.MIN_VALUE }, "ExtremeNegativeDelay");
    }

    @Test
    @DisplayName("ZeroBothDelaysExplicit – both delays explicitly set to zero")
    void testZeroBothDelaysExplicit() {
        FixedDelay fd = new FixedDelay(0L, 0L);
        assertDelaySequence(fd, new long[] { 0L, 0L, 0L, 0L }, "ZeroBothDelaysExplicit");
    }

    @Test
    @DisplayName("MultipleCallsStability – five consecutive calls stabilize after first")
    void testMultipleCallsStability() {
        FixedDelay fd = new FixedDelay(5L, 15L);
        assertDelaySequence(fd, new long[] { 5L, 15L, 15L, 15L, 15L }, "MultipleCallsStability");
    }
}
