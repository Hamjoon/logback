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
     * Simple concrete subclass used only for testing the base class behaviour.
     * The {@code decide} method is implemented trivially because the tests
     * focus solely on the {@code onMatch} property.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // For the purpose of these tests the decision can simply return the
            // current onMatch value. The actual filtering logic is irrelevant.
            return getOnMatch();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        filter = null;
    }

    private static Stream<Arguments> provideSetOnMatchCases() {
        return Stream.of(Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL), Arguments.of(FilterReply.ACCEPT, FilterReply.ACCEPT), Arguments.of(FilterReply.DENY, FilterReply.DENY), // null is permitted by the implementation
        Arguments.of(null, null));
    }

    private static Stream<Arguments> provideMultipleAssignments() {
        return Stream.of(Arguments.of(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.DENY), Arguments.of(FilterReply.DENY, FilterReply.DENY, FilterReply.DENY));
    }

    @Test
    void setOnMatch_ShouldUpdateOnMatchField() {
        // given
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Default onMatch should be NEUTRAL");
        // when
        filter.setOnMatch(FilterReply.ACCEPT);
        // then
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "onMatch should be updated to ACCEPT");
    }

    @Test
    void setOnMatch_WithDifferentValues_ShouldReflectEachChange() {
        // when & then
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "onMatch should be set to DENY");
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "onMatch should be set back to NEUTRAL");
    }

    @Test
    void setOnMatch_NullArgument_ShouldAllowNull() {
        // The API does not explicitly forbid null; this test ensures the
        // implementation stores the value as‑is.
        filter.setOnMatch(null);
        assertNull(filter.getOnMatch(), "onMatch should be null after setting null");
    }

    /**
     * Verifies that {@link AbstractMatcherFilter#setOnMatch(FilterReply)} stores the
     * supplied value and that {@link AbstractMatcherFilter#getOnMatch()} returns it.
     *
     * The test is parameterised to cover all values described in the JSON:
     * <ul>
     *   <li>NEUTRAL</li>
     *   <li>ACCEPT</li>
     *   <li>DENY</li>
     *   <li>null (allowed by the current implementation)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: setOnMatch({0}) → expected {1}")
    @MethodSource("provideSetOnMatchCases")
    void setOnMatch_VariousInputs(FilterReply reply, FilterReply expected) {
        // given – default state is NEUTRAL (asserted for clarity)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Pre‑condition: default onMatch should be NEUTRAL");
        // when
        filter.setOnMatch(reply);
        // then
        assertEquals(expected, filter.getOnMatch(), () -> "After setOnMatch(" + reply + "), getOnMatch() should return " + expected);
    }

    /**
     * Ensures that successive calls to {@code setOnMatch} overwrite the previous
     * value, i.e. the last assignment wins.
     *
     * Two scenarios are covered (derived from the JSON):
     * <ol>
     *   <li>First ACCEPT then DENY → final value DENY</li>
     *   <li>First DENY then DENY → final value remains DENY</li>
     * </ol>
     */
    @ParameterizedTest(name = "{index}: setOnMatch({0}) then {1} → final {2}")
    @MethodSource("provideMultipleAssignments")
    void setOnMatchMultipleAssignments(FilterReply first, FilterReply second, FilterReply expected) {
        // when – first assignment
        filter.setOnMatch(first);
        // when – second assignment
        filter.setOnMatch(second);
        // then – verify the last assignment is the observable state
        assertEquals(expected, filter.getOnMatch(), () -> "After setting " + first + " then " + second + ", getOnMatch() should be " + expected);
    }
}
