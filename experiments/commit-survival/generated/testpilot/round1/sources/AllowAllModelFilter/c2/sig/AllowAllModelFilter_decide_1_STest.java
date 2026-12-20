package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AllowAllModelFilter#decide(Model)}.
 */
public class AllowAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);

        // Assert: the filter should allow the model (i.e., return NEUTRAL)
        assertThat(replyWithModel, Matchers.is(FilterReply.NEUTRAL));

        // Act: invoke decide with a null model (should behave the same and not throw)
        FilterReply replyWithNull = filter.decide(null);

        // Assert: still returns NEUTRAL
        assertThat(replyWithNull, Matchers.is(FilterReply.NEUTRAL));
    }
}
