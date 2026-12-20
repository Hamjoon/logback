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
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // Verify that any non‑null model is denied
        Model mockModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(mockModel);
        assertEquals(FilterReply.DENY, reply);

        // Verify that a null model is also denied (consistent with “deny all” semantics)
        FilterReply nullReply = filter.decide(null);
        assertEquals(FilterReply.DENY, nullReply);
    }
}
