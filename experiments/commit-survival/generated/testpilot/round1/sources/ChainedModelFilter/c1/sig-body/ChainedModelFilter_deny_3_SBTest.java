package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code deny(Class<? extends Model>)} method of {@link ChainedModelFilter}.
 * The test verifies that a model of the denied type is filtered out (i.e. the
 * {@code decide} method returns {@link FilterReply#DENY}) while a model of a
 * different type is not denied.
 */
public class ChainedModelFilter_deny_3_SBTest {

    // Simple Model implementations used for the test
    private static class MyModel implements Model { }
    private static class OtherModel implements Model { }

    @Test
    public void testDeny() {
        // Arrange: create a filter and configure it to deny MyModel instances
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.deny(MyModel.class);

        Model deniedInstance = new MyModel();
        Model allowedInstance = new OtherModel();

        // Act: invoke the filter's decide method for both instances
        FilterReply replyForDenied = filter.decide(deniedInstance);
        FilterReply replyForAllowed = filter.decide(allowedInstance);

        // Assert: the denied type must yield DENY, the other type must not
        assertEquals("Model of denied type should be filtered out",
                     FilterReply.DENY, replyForDenied);
        assertThat("Model of a different type should not be denied",
                   replyForAllowed, Matchers.not(FilterReply.DENY));
    }
}
