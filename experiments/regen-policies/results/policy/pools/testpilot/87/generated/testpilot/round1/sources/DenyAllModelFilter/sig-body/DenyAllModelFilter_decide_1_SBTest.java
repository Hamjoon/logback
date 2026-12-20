package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DenyAllModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        FilterReply result = filter.decide(mockModel);

        // Assert: the filter must always return FilterReply.DENY
        assertEquals(FilterReply.DENY, result);
        // Additionally, demonstrate Hamcrest usage (optional)
        assertThat(result, Matchers.is(FilterReply.DENY));
    }
}
