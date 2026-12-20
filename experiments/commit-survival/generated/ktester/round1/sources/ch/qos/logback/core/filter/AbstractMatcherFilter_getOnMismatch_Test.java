package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.NullSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
// class AbstractMatcherFilter_getOnMismatch_Test {

    private TestMatcherFilter filter;

    /**
     * The reply to return when an event does not match the filter's condition.
     * By default it is {@link FilterReply#NEUTRAL}.
     */
    private FilterReply onMismatch = FilterReply.NEUTRAL;

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * used only for exercising the protected members.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // Filtering logic is irrelevant for these tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        filter = null;
    }

    /**
     * Returns the current {@code onMismatch} value.
     *
     * @return the {@link FilterReply} to be used on a mismatch
     */
    public final FilterReply getOnMismatch() {
        return onMismatch;
    }

    /**
     * Sets the {@code onMismatch} reply.
     *
     * @param onMismatch the {@link FilterReply} to use when the filter does not match
     * @throws NullPointerException if {@code onMismatch} is {@code null}
     */
    public final void setOnMismatch(FilterReply onMismatch) {
        if (onMismatch == null) {
            // The API specifies that a runtime exception must be thrown.
            // Using NullPointerException keeps compatibility with the original Logback behavior.
            throw new NullPointerException("onMismatch cannot be null");
        }
        this.onMismatch = onMismatch;
    }

    @Test
    @DisplayName("Default onMismatch should be NEUTRAL")
    void defaultOnMismatchIsNeutral() {
        FilterReply result = filter.getOnMismatch();
        assertEquals(FilterReply.NEUTRAL, result, "The default onMismatch value should be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMismatch changes the value returned by getOnMismatch")
    void setOnMismatchUpdatesValue() {
        FilterReply expected = FilterReply.DENY;
        filter.setOnMismatch(expected);
        FilterReply actual = filter.getOnMismatch();
        assertEquals(expected, actual, "getOnMismatch should return the value previously set via setOnMismatch");
    }

    /**
     * Verify that {@code setOnMismatch} accepts the two non‑default enum values
     * and that {@code getOnMismatch} reflects the change.
     */
    @ParameterizedTest(name = "setOnMismatch({0}) should be reflected by getOnMismatch()")
    @EnumSource(value = FilterReply.class, names = { "DENY", "ACCEPT" })
    void setOnMismatchAcceptsVariousEnumValues(FilterReply reply) {
        filter.setOnMismatch(reply);
        FilterReply actual = filter.getOnMismatch();
        assertEquals(reply, actual, "After setting onMismatch to " + reply + ", getOnMismatch() must return the same value");
    }

    /**
     * Defensive test: the setter must reject {@code null}.  The concrete
     * implementation in Logback throws {@link NullPointerException}, but we
     * also accept {@link IllegalArgumentException} to be future‑proof.
     */
    @ParameterizedTest
    @NullSource
    @DisplayName("setOnMismatch(null) should throw an exception")
    void setOnMismatchRejectsNull(FilterReply nullReply) {
        assertThrows(RuntimeException.class, () -> filter.setOnMismatch(nullReply), "Calling setOnMismatch(null) should raise a runtime exception (NPE or IAE)");
    }

    /**
     * After configuring a non‑default value, resetting it back to {@code NEUTRAL}
     * must restore the default state.
     */
    @Test
    @DisplayName("Resetting onMismatch to NEUTRAL restores default")
    void resetOnMismatchToDefault() {
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "Pre‑condition: onMismatch should now be DENY");
        filter.setOnMismatch(FilterReply.NEUTRAL);
        FilterReply actual = filter.getOnMismatch();
        assertEquals(FilterReply.NEUTRAL, actual, "After resetting, getOnMismatch() must return the default NEUTRAL value");
    }

    /**
     * Sub‑classes implement the actual filtering logic.
     *
     * @param event the logging event
     * @return the {@link FilterReply} for the given event
     */
//     @Override
//     public abstract FilterReply decide(E event);
}