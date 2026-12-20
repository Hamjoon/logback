package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code allow(Class<? extends Model>)} method of {@link ChainedModelFilter}.
 * The test verifies that after invoking {@code allow} the filter chain accepts
 * instances of the allowed type and does not accept instances of other types.
 */
public class ChainedModelFilter_allow_2_SBTest {

    /** Simple {@link Model} implementation used for the positive test case. */
    public static class AllowedModel implements Model {
        // no behaviour needed
    }

    /** Simple {@link Model} implementation used for the negative test case. */
    public static class DisallowedModel implements Model {
        // no behaviour needed
    }

    @Test
    public void testAllow() {
        // Arrange: create a fresh filter chain and configure it to allow AllowedModel
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.allow(AllowedModel.class);

        // Act: evaluate the filter against an instance of the allowed type
        FilterReply replyForAllowed = filter.decide(new AllowedModel());

        // Assert: the allowed type must be accepted
        assertThat("AllowedModel should be accepted", replyForAllowed, Matchers.is(FilterReply.ACCEPT));

        // Act: evaluate the filter against an instance of a different type
        FilterReply replyForDisallowed = filter.decide(new DisallowedModel());

        // Assert: a type that was not added via allow() must not be accepted.
        // The exact non‑accept reply depends on the implementation (NEUTRAL or DENY);
        // we only assert that it is *not* ACCEPT.
        assertThat("DisallowedModel should not be accepted", replyForDisallowed,
                Matchers.not(Matchers.is(FilterReply.ACCEPT)));
    }
}
