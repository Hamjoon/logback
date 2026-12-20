package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AllowAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a dummy model (mocked, content irrelevant)
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(dummyModel);
        // Act: invoke decide with a null model (the filter should treat it the same way)
        FilterReply replyWithNull = filter.decide(null);

        // Assert: AllowAllModelFilter must allow everything, i.e. return NEUTRAL
        assertThat(replyWithModel, Matchers.is(FilterReply.NEUTRAL));
        assertThat(replyWithNull, Matchers.is(FilterReply.NEUTRAL));
    }
}
