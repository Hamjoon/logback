package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DenyAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the decide method
        FilterReply result = filter.decide(mockModel);

        // Assert: the filter should always return DENY
        assertEquals("DenyAllModelFilter should always return FilterReply.DENY", 
                     FilterReply.DENY, result);
        // Additionally, using Hamcrest for expressive assertion
        assertThat("Hamcrest check for DENY reply", result, Matchers.is(FilterReply.DENY));
    }
}
