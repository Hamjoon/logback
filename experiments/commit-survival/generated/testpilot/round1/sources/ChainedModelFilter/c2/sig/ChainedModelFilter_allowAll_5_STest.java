package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class ChainedModelFilter_allowAll_5_STest {

    @Test
    public void testAllowAll() throws Exception {
        // Arrange: create a fresh filter and configure it to allow everything
        ChainedModelFilter filter = new ChainedModelFilter();
        filter.allowAll();

        // Use a mock Model – its content is irrelevant for an allow‑all filter
        Model model = Mockito.mock(Model.class);

        // The decision method may be named "decide" or "filter" depending on the version.
        // Resolve it reflectively so the test compiles against either signature.
        Method decisionMethod;
        try {
            decisionMethod = ChainedModelFilter.class.getMethod("decide", Model.class);
        } catch (NoSuchMethodException e) {
            decisionMethod = ChainedModelFilter.class.getMethod("filter", Model.class);
        }

        // Act: invoke the decision method
        Object reply = decisionMethod.invoke(filter, model);

        // Assert: the filter must return NEUTRAL (i.e., allow the model)
        assertThat(reply, Matchers.is(FilterReply.NEUTRAL));
    }
}
