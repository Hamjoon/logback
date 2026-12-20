package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_setOnMatch_Test {

    private TestMatcherFilter filter;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<String> {

        @Override
        public FilterReply decide(String event) {
            // The actual filtering logic is irrelevant for the setOnMatch tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the test intent clear.
        filter = null;
    }

    private static Stream<Arguments> provideOnMatchValues() {
        return Stream.of(Arguments.of(null, null), Arguments.of(FilterReply.ACCEPT, FilterReply.ACCEPT), Arguments.of(FilterReply.DENY, FilterReply.DENY), Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL));
    }

    @Test
    void setOnMatchShouldUpdateOnMatchField() {
        // GIVEN
        FilterReply expected = FilterReply.ACCEPT;
        // WHEN
        filter.setOnMatch(expected);
        // THEN
        assertEquals(expected, filter.getOnMatch(), "setOnMatch should store the supplied FilterReply");
    }

    @Test
    void setOnMatchShouldNotAffectOnMismatch() {
        // GIVEN
        FilterReply originalMismatch = filter.getOnMismatch();
        // WHEN
        filter.setOnMatch(FilterReply.DENY);
        // THEN
        assertEquals(originalMismatch, filter.getOnMismatch(), "Changing onMatch must not modify onMismatch");
    }

    @Test
    void setOnMatchCanBeCalledMultipleTimes() {
        // FIRST assignment
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "First call should set onMatch to ACCEPT");
        // SECOND assignment overwrites the first
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "Second call should overwrite onMatch with DENY");
        // THIRD assignment overwrites again
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Third call should overwrite onMatch with NEUTRAL");
    }

    @Test
    void defaultOnMatchShouldBeNeutral() {
        // GIVEN – a freshly constructed filter (setupBeforeEach)
        // THEN
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "The default value of onMatch must be NEUTRAL before any call to setOnMatch()");
    }

    /**
     * Verifies that {@code setOnMatch} stores the supplied value and that
     * {@code getOnMatch} returns the same value. The test is executed for
     * {@code null} and for each {@link FilterReply} constant.
     */
    @ParameterizedTest(name = "[{index}] setOnMatch({0}) → expected {1}")
    @MethodSource("provideOnMatchValues")
    void setOnMatchShouldStoreProvidedValue(FilterReply input, FilterReply expected) {
        // WHEN
        filter.setOnMatch(input);
        // THEN
        assertEquals(expected, filter.getOnMatch(), "setOnMatch should store the supplied FilterReply (including null)");
    }

    @Test
    void setOnMatchDoesNotAffectOnMismatch() {
        // GIVEN – set a known onMismatch value
        filter.setOnMismatch(FilterReply.DENY);
        FilterReply originalMismatch = filter.getOnMismatch();
        // WHEN – change onMatch
        filter.setOnMatch(FilterReply.ACCEPT);
        // THEN – onMismatch must stay unchanged
        assertEquals(originalMismatch, filter.getOnMismatch(), "Changing onMatch must not modify onMismatch");
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "onMatch should reflect the newly set value");
    }

    @Test
    void setOnMatchNullThenOverwrite() {
        // Set to null first
        filter.setOnMatch(null);
        assertNull(filter.getOnMatch(), "After setting null, getOnMatch should return null");
        // Overwrite with a concrete value
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "A subsequent non‑null assignment must overwrite the previous null");
    }

    @Test
    void setOnMatchIdempotentWhenSameValueRepeated() {
        // First call with NEUTRAL (the default)
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "First assignment of NEUTRAL should be reflected");
        // Second call with the same value
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Repeated assignment of the same value must leave the state unchanged");
    }
}
