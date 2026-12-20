package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DenyAllModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // Test with a mocked Model instance
        Model mockModel = Mockito.mock(Model.class);
        assertEquals(FilterReply.DENY, filter.decide(mockModel));

        // Test with a null Model (the implementation should still return DENY)
        assertEquals(FilterReply.DENY, filter.decide(null));
    }
}
