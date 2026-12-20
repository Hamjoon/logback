package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

/**
 * Unit test for {@link StatusListenerModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class StatusListenerModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock Context and ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null
        assertNotNull("makeInstance should not return null", handler);

        // Assert: the returned object is of the expected concrete type
        assertTrue("Returned handler should be an instance of StatusListenerModelHandler",
                handler instanceof StatusListenerModelHandler);

        // Assert: the handler's context is the same as the one supplied
        // ModelHandlerBase implements ContextAware, which provides getContext()
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Handler's context should be the mock context supplied",
                mockContext, ca.getContext());
    }
}
