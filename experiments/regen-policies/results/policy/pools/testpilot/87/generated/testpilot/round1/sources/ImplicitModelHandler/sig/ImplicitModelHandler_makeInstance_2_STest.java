package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create a real Context and a mock ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = org.mockito.Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(context, mic);

        // Assert: the handler must be non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(ImplicitModelHandler.class));

        // The handler implements ContextAware – its context should be the one we supplied
        assertTrue("handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("handler's context must be the same as the one passed in", context, ca.getContext());

        // The handler should also be a LifeCycle (most Logback components are)
        assertTrue("handler should implement LifeCycle", handler instanceof ch.qos.logback.core.spi.LifeCycle);
    }
}
