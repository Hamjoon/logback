package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_setOnMatch_Test {

    private TestMatcherFilter filter;

    /**
     * A minimal concrete implementation of the abstract class so that we can instantiate it.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The behaviour of decide is irrelevant for the setOnMatch test.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        filter = null;
    }

    /**
     * Supplies the different arguments for {@link #setOnMatch_ShouldUpdateOnMatchField}.
     *
     * @return a stream of {@link Arguments} containing the reply to set and the expected getter result
     */
    private static Stream<Arguments> provideSetOnMatchValues() {
        return Stream.of(// explicit NEUTRAL (should be a no‑op but still verified)
        Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL), // DENY
        Arguments.of(FilterReply.DENY, FilterReply.DENY), // ACCEPT
        Arguments.of(FilterReply.ACCEPT, FilterReply.ACCEPT), // null (the method does not guard against null)
        Arguments.of(null, null));
    }

    @Test
    void setOnMatch_ShouldUpdateOnMatchField() {
        // given: the default value is NEUTRAL (as defined in the abstract class)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Default onMatch should be NEUTRAL");
        // when: we set a different reply
        filter.setOnMatch(FilterReply.ACCEPT);
        // then: the getter reflects the new value
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "onMatch should be updated to ACCEPT after setOnMatch");
    }

    @Test
    void setOnMatch_WithDifferentValues_ShouldReflectEachChange() {
        // when: set to DENY
        filter.setOnMatch(FilterReply.DENY);
        // then
        assertEquals(FilterReply.DENY, filter.getOnMatch());
        // when: set to NEUTRAL again
        filter.setOnMatch(FilterReply.NEUTRAL);
        // then
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch());
    }

    @Test
    void setOnMatch_NullValue_ShouldAllowNullAssignment() {
        // when: set to null (the method does not guard against null)
        filter.setOnMatch(null);
        // then: getter returns null
        assertNull(filter.getOnMatch(), "onMatch should be null after setting a null value");
    }

    /**
     * Verifies that a newly instantiated filter has {@code onMatch} initialised to
     * {@link FilterReply#NEUTRAL}.
     */
    @Test
    void defaultOnMatch_ShouldBeNeutral() {
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Default onMatch should be NEUTRAL");
    }

    /**
     * After changing {@code onMatch}, the {@code onMismatch} field must stay at its default
     * value {@link FilterReply#NEUTRAL}. This ensures the two fields are independent.
     */
    @Test
    void setOnMatch_ShouldNotAffectOnMismatch() {
        // pre‑condition: default onMismatch is NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Default onMismatch should be NEUTRAL");
        // when: change onMatch to a different value
        filter.setOnMatch(FilterReply.DENY);
        // then: onMatch reflects the new value
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "onMatch should be updated to DENY");
        // and: onMismatch remains unchanged
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "onMismatch must remain NEUTRAL after setOnMatch");
    }
}