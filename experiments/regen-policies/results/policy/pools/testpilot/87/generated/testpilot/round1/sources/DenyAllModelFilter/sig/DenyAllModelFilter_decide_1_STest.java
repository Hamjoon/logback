package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link DenyAllModelFilter#decide(Model)}.
 */
public class DenyAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a dummy model (mocked, content irrelevant)
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        FilterReply result = filter.decide(dummyModel);

        // Assert: the filter must always deny the model
        assertEquals("DenyAllModelFilter should always return DENY", FilterReply.DENY, result);
        // Also verify using Hamcrest for completeness
        assertThat("Hamcrest check for DENY reply", result, Matchers.is(FilterReply.DENY));
    }
}
