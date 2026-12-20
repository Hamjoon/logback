package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_setOnMismatch_Test {

    private AbstractMatcherFilter<Object> filter;

    /**
     * Concrete implementation used only for exercising the setter/getter logic.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // This method is not relevant for the current tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        filter = null;
    }

    /**
     * Provides the combinations of {@link FilterReply} values (including {@code null})
     * and the expected result after invoking {@code setOnMismatch}.
     *
     * <p>The JSON description contains five cases:
     * <ul>
     *   <li>NEUTRAL → expect NEUTRAL</li>
     *   <li>ACCEPT  → expect ACCEPT</li>
     *   <li>DENY    → expect DENY</li>
     *   <li>null    → expect null (setter does not guard against null)</li>
     *   <li>no call → expect default NEUTRAL (handled by a separate test)</li>
     * </ul>
     */
    private static Stream<Arguments> onMismatchProvider() {
        return Stream.of(Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, "Setting to the default enum value NEUTRAL should be stored correctly."), Arguments.of(FilterReply.ACCEPT, FilterReply.ACCEPT, "Setting to ACCEPT should be reflected by the getter."), Arguments.of(FilterReply.DENY, FilterReply.DENY, "Setting to DENY should be reflected by the getter."), Arguments.of(null, null, "Passing null should result in a null internal state (no guard present)."));
    }

    @Test
    void defaultOnMismatchIsNeutral() {
        // GIVEN a newly created filter (setup in @BeforeEach)
        // THEN the default onMismatch value should be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Default onMismatch should be NEUTRAL");
    }

    @Test
    void setOnMismatchUpdatesField() {
        // GIVEN a filter with the default state
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Pre‑condition: onMismatch should start as NEUTRAL");
        // WHEN we set a new reply
        filter.setOnMismatch(FilterReply.DENY);
        // THEN the getter must reflect the new value
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "setOnMismatch should update the internal field");
    }

    @Test
    void setOnMismatchCanBeCalledMultipleTimes() {
        // GIVEN a filter
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch(), "First assignment should be ACCEPT");
        // WHEN we change it again
        filter.setOnMismatch(FilterReply.DENY);
        // THEN the latest value must be returned
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "Second assignment should overwrite the previous value");
    }

    @ParameterizedTest(name = "[{index}] setOnMismatch({0}) → expected {1}")
    @MethodSource("onMismatchProvider")
    void setOnMismatch_parameterized(FilterReply input, FilterReply expected, String description) {
        // GIVEN a fresh filter (handled by @BeforeEach)
        // WHEN we invoke the setter with the supplied input
        filter.setOnMismatch(input);
        // THEN the getter must return the expected value (including null)
        assertEquals(expected, filter.getOnMismatch(), description);
    }

    /**
     * Verifies the default value when the setter is never called.
     * This corresponds to the last JSON case (empty input array).
     */
    @Test
    void defaultOnMismatchWithoutCallingSetter() {
        // GIVEN a newly created filter (no interaction with setOnMismatch)
        // THEN the default should still be NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "When a new AbstractMatcherFilter instance is created, onMismatch should default to FilterReply.NEUTRAL.");
    }
}