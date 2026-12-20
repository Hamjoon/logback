package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMismatch_Test {

    private TestMatcherFilter filter;

    /**
     * Concrete implementation used only for testing the protected members.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The actual filtering logic is irrelevant for these tests.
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
        // Clear reference – not strictly required but keeps the pattern consistent.
        filter = null;
    }

    @Test
    @DisplayName("Default onMismatch should be NEUTRAL")
    void defaultOnMismatchIsNeutral() {
        // given – filter is freshly created in @BeforeEach
        // when
        FilterReply result = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.NEUTRAL, result, "The default onMismatch value should be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMismatch changes the value returned by getOnMismatch")
    void setOnMismatchUpdatesValue() {
        // given
        FilterReply expected = FilterReply.DENY;
        // when
        filter.setOnMismatch(expected);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(expected, actual, "getOnMismatch should return the value previously set via setOnMismatch");
    }

    /**
     * Verify that {@code setOnMismatch} accepts the two non‑default enum values
     * and that {@code getOnMismatch} reflects the change.
     */
    @ParameterizedTest(name = "setOnMismatch({0}) should be reflected by getOnMismatch()")
    @EnumSource(value = FilterReply.class, names = { "DENY", "ACCEPT" })
    void setOnMismatchAcceptsVariousEnumValues(FilterReply reply) {
        // when
        filter.setOnMismatch(reply);
        FilterReply actual = filter.getOnMismatch();
        // then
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
        // then
        assertThrows(RuntimeException.class, () -> filter.setOnMismatch(nullReply), "Calling setOnMismatch(null) should raise a runtime exception (NPE or IAE)");
    }

    /**
     * After configuring a non‑default value, resetting it back to {@code NEUTRAL}
     * must restore the default state.
     */
    @Test
    @DisplayName("Resetting onMismatch to NEUTRAL restores default")
    void resetOnMismatchToDefault() {
        // given – change to a non‑default value first
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "Pre‑condition: onMismatch should now be DENY");
        // when – reset to the default enum constant
        filter.setOnMismatch(FilterReply.NEUTRAL);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.NEUTRAL, actual, "After resetting, getOnMismatch() must return the default NEUTRAL value");
    }
}
