package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code deny(Class<? extends Model>)} method of {@link ChainedModelFilter}.
 * The method should add a {@code DenyModelFilter} that returns {@link FilterReply#DENY}
 * for instances of the supplied type and {@link FilterReply#NEUTRAL} for all other
 * model types.
 */
public class ChainedModelFilter_deny_3_SBTest {

    /** Simple {@link Model} implementation used for testing. */
    public static class ModelA implements Model { }

    /** Another {@link Model} implementation used for testing. */
    public static class ModelB implements Model { }

    @Test
    public void testDeny() {
        // Arrange: create a filter and deny ModelA
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.deny(ModelA.class);

        // Act: decide for instances of ModelA and ModelB
        FilterReply replyForA = filter.decide(new ModelA());
        FilterReply replyForB = filter.decide(new ModelB());

        // Assert: ModelA should be denied, ModelB should be neutral (i.e. not denied)
        assertThat(replyForA, is(FilterReply.DENY));
        assertThat(replyForB, is(FilterReply.NEUTRAL));
    }
}
