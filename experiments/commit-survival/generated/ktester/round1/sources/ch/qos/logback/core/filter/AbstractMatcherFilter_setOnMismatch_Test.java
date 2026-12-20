package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AbstractMatcherFilter_setOnMismatch_Test {

    private TestMatcherFilter filter;

    /**
     * Simple concrete subclass used only for testing the abstract base class.
     * The {@code decide} method is required by {@link AbstractMatcherFilter} but is not
     * exercised by these tests, so we provide a trivial implementation that always
     * returns {@link FilterReply#NEUTRAL}.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // A harmless default implementation – the tests never invoke this method.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        filter = null;
    }

    /**
     * Helper that converts a string representation (used in the JSON) to the corresponding
     * {@link FilterReply} enum value or {@code null}.
     */
    private static FilterReply toFilterReply(String s) {
        return switch(s) {
            case "FilterReply.NEUTRAL" ->
                FilterReply.NEUTRAL;
            case "FilterReply.ACCEPT" ->
                FilterReply.ACCEPT;
            case "FilterReply.DENY" ->
                FilterReply.DENY;
            case "null" ->
                null;
            default ->
                throw new IllegalArgumentException("Unsupported value: " + s);
        };
    }

    private static Stream<Arguments> provideSetOnMismatchBehavior() {
        return Stream.of(// placeholder – will be filtered out below
        Arguments.of(null, null), // The JSON cases:
        Arguments.of(toFilterReply("FilterReply.ACCEPT"), FilterReply.ACCEPT), Arguments.of(toFilterReply("FilterReply.DENY"), FilterReply.DENY), Arguments.of(toFilterReply("FilterReply.NEUTRAL"), FilterReply.NEUTRAL), Arguments.of(toFilterReply("null"), null)).filter(args -> args.get()[0] != null);
    }

    private static Stream<Arguments> provideMultipleUpdates() {
        return Stream.of(Arguments.of(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.DENY), Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL));
    }

    @Test
    @DisplayName("Default onMismatch should be NEUTRAL")
    void defaultOnMismatchIsNeutral() {
        // given – a freshly created filter (handled in @BeforeEach)
        // when
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.NEUTRAL, actual, "The default onMismatch value should be NEUTRAL");
    }

    @Test
    @DisplayName("setOnMismatch should update the onMismatch field")
    void setOnMismatchUpdatesField() {
        // given
        FilterReply expected = FilterReply.ACCEPT;
        // when
        filter.setOnMismatch(expected);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(expected, actual, "setOnMismatch should store the supplied FilterReply");
    }

    @Test
    @DisplayName("setOnMismatch can be called multiple times with different values")
    void setOnMismatchMultipleCalls() {
        // first assignment
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "First assignment should be reflected");
        // second assignment
        filter.setOnMismatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Second assignment should overwrite the previous value");
    }

    @ParameterizedTest(name = "[{index}] setOnMismatch({0}) → getOnMismatch() = {1}")
    @MethodSource("provideSetOnMismatchBehavior")
    @DisplayName("setOnMismatch behavior – various inputs")
    void setOnMismatchBehavior(FilterReply input, FilterReply expected) {
        // when
        filter.setOnMismatch(input);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(expected, actual, "After setOnMismatch(" + input + ") getOnMismatch() should return " + expected);
    }

    @Test
    @DisplayName("setOnMismatch does not affect default onMatch")
    void setOnMismatchDoesNotAffectOnMatch() {
        // given
        filter.setOnMismatch(FilterReply.DENY);
        // when
        FilterReply mismatch = filter.getOnMismatch();
        // default should stay NEUTRAL
        FilterReply match = filter.getOnMatch();
        // then
        assertEquals(FilterReply.DENY, mismatch, "onMismatch should reflect the value set");
        assertEquals(FilterReply.NEUTRAL, match, "onMatch should remain at its default (NEUTRAL)");
    }

    @Test
    @DisplayName("onMatch and onMismatch can be set independently")
    void onMatchAndOnMismatchIndependent() {
        // given
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        // when
        FilterReply match = filter.getOnMatch();
        FilterReply mismatch = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.ACCEPT, match, "onMatch should reflect the value set via setOnMatch");
        assertEquals(FilterReply.DENY, mismatch, "onMismatch should reflect the value set via setOnMismatch");
    }

    @ParameterizedTest(name = "[{index}] setOnMismatch({0}) then setOnMismatch({1}) → final = {2}")
    @MethodSource("provideMultipleUpdates")
    @DisplayName("Multiple successive setOnMismatch calls")
    void multipleSetOnMismatchCalls(FilterReply first, FilterReply second, FilterReply expected) {
        // when
        filter.setOnMismatch(first);
        filter.setOnMismatch(second);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(expected, actual, "After two assignments the final onMismatch should be " + expected);
    }

    @Test
    @DisplayName("Assign null to onMismatch – getter returns null without exception")
    void assignNullToOnMismatch() {
        // when
        filter.setOnMismatch(null);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertNull(actual, "getOnMismatch should return null after setting null");
    }

    @Test
    @DisplayName("Null followed by non‑null assignment overwrites previous null")
    void nullThenNonNullAssignment() {
        // given
        filter.setOnMismatch(null);
        assertNull(filter.getOnMismatch(), "Initial null assignment should be observable");
        // when
        filter.setOnMismatch(FilterReply.ACCEPT);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.ACCEPT, actual, "Subsequent non‑null assignment should overwrite the previous null");
    }

    @Test
    @DisplayName("Calling setOnMismatch with the same value repeatedly is idempotent")
    void idempotentSetOnMismatchCall() {
        // first call
        filter.setOnMismatch(FilterReply.DENY);
        FilterReply first = filter.getOnMismatch();
        // second (idempotent) call
        filter.setOnMismatch(FilterReply.DENY);
        FilterReply second = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.DENY, first, "First call should set the value to DENY");
        assertEquals(FilterReply.DENY, second, "Second call with the same value should leave the state unchanged");
    }
}
