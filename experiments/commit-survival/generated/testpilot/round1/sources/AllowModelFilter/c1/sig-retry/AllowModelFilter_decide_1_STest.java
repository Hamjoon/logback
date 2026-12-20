package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link AllowModelFilter#decide(Model)}.
 * The filter is expected to unconditionally allow any model, i.e. it should
 * return {@link FilterReply#NEUTRAL} for every input (including {@code null}).
 */
public class AllowModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter with the required Model class argument
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);
        // Act: invoke decide with a null model (if the implementation tolerates it)
        FilterReply replyWithNull = filter.decide(null);

        // Assert: both calls should return NEUTRAL, meaning the model is allowed to proceed
        assertThat(replyWithModel, Matchers.is(FilterReply.NEUTRAL));
        assertThat(replyWithNull, Matchers.is(FilterReply.NEUTRAL));
    }
}
