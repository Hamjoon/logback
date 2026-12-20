package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.processor.DenyAllModelFilter
// public FilterReply decide(Model model)
public class DenyAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock model
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);
        // Assert: the filter must always deny
        assertEquals(FilterReply.DENY, replyWithModel);

        // Act: invoke decide with a null model (edge case)
        FilterReply replyWithNull = filter.decide(null);
        // Assert: still must deny
        assertEquals(FilterReply.DENY, replyWithNull);
    }
}
