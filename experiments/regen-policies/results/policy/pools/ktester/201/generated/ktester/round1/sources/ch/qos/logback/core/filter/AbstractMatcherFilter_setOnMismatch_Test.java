package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_setOnMismatch_Test {

    /**
     * Supplies the different {@link FilterReply} values (including {@code null}) used
     * by {@link #setOnMismatchUpdatesField(FilterReply)}.
     */
    private static Stream<Arguments> provideRepliesForSetOnMismatch() {
        return Stream.of(Arguments.of(FilterReply.NEUTRAL), Arguments.of(FilterReply.DENY), Arguments.of(FilterReply.ACCEPT), // explicit null
        Arguments.of((Object) null));
    }

    /**
     * Verify that the default value of {@code onMismatch} is {@link FilterReply#NEUTRAL}
     * before any call to {@code setOnMismatch}.
     */
    @Test
    void defaultOnMismatchIsNeutral() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                // Minimal implementation – not used in this test
                return FilterReply.NEUTRAL;
            }
        };
        // then
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Default onMismatch should be NEUTRAL");
    }

    /**
     * Verify that {@code setOnMismatch} correctly updates the internal state
     * and that {@code getOnMismatch} returns the value that was set.
     */
    @Test
    void setOnMismatchUpdatesField() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                // Minimal implementation – not used in this test
                return FilterReply.NEUTRAL;
            }
        };
        // when
        filter.setOnMismatch(FilterReply.DENY);
        // then
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "setOnMismatch should update the onMismatch field");
    }

    /**
     * Verify that multiple successive calls to {@code setOnMismatch} overwrite the
     * previous value and that {@code null} can be assigned after non‑null values.
     */
    @Test
    void setOnMismatch_multipleInvocations() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        // first invocation
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "First setOnMismatch should store DENY");
        // second invocation – overwrite with ACCEPT
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch(), "Second setOnMismatch should overwrite with ACCEPT");
        // third invocation – set to null
        filter.setOnMismatch(null);
        assertNull(filter.getOnMismatch(), "Third setOnMismatch should store null");
    }

    /**
     * Ensure that changing {@code onMismatch} never affects {@code onMatch}.
     */
    @Test
    void setOnMismatch_independentFromOnMatch() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        // onMatch stays at its default (NEUTRAL)
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Default onMatch should be NEUTRAL");
        // when we change onMismatch
        filter.setOnMismatch(FilterReply.ACCEPT);
        // then onMatch is unchanged
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Changing onMismatch must not modify onMatch");
        assertEquals(FilterReply.ACCEPT, filter.getOnMismatch(), "onMismatch should reflect the value set");
    }

    /**
     * Verify that after modifying {@code onMatch}, a subsequent call to
     * {@code setOnMismatch} only changes {@code onMismatch}.
     */
    @Test
    void setOnMismatch_afterChangingOnMatch() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        // Change onMatch first
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "onMatch should be set to ACCEPT");
        // when we set onMismatch
        filter.setOnMismatch(FilterReply.DENY);
        // then each field reflects its own setter
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "onMatch must remain ACCEPT after setting onMismatch");
        assertEquals(FilterReply.DENY, filter.getOnMismatch(), "onMismatch must be set to DENY");
    }

    /**
     * Confirm that assigning the default enum value (NEUTRAL) to {@code onMismatch}
     * does not unintentionally modify {@code onMatch} even if {@code onMatch}
     * had been changed beforehand.
     */
    @Test
    void setOnMismatch_noSideEffectsOnOtherState() {
        // given
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        // Change onMatch to a non‑default value
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "Pre‑condition: onMatch should be DENY");
        // when we set onMismatch to its default value
        filter.setOnMismatch(FilterReply.NEUTRAL);
        // then onMatch stays unchanged
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "Setting onMismatch to NEUTRAL must not reset onMatch");
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "onMismatch should be NEUTRAL as set");
    }

    /**
     * Additional sanity check: the getter for {@code onMatch} works as expected.
     * This is not strictly about {@code setOnMismatch} but ensures the test fixture
     * behaves correctly for the independence tests.
     */
    @Test
    void getOnMatchDefaultIsNeutral() {
        AbstractMatcherFilter<Object> filter = new AbstractMatcherFilter<Object>() {

            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Default onMatch should be NEUTRAL");
    }
}