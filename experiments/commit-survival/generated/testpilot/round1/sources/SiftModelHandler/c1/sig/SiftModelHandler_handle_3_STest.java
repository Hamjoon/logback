package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests {@link SiftModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the interpretation context and its underlying
        // Context, then build a minimal SiftModel containing a child
        // AppenderModel (the concrete content of the child is irrelevant
        // for the behaviour we verify).
        // ------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        SiftModel siftModel = new SiftModel();
        siftModel.setName("TEST_SIFT");

        AppenderModel childAppender = new AppenderModel();
        // The class name is optional for this test; we set a plausible value
        // to avoid any internal validation that might reject a completely empty model.
        childAppender.setClassName("ch.qos.logback.core.ConsoleAppender");
        siftModel.addChild(childAppender);

        // ------------------------------------------------------------
        // Act – invoke the handler.
        // ------------------------------------------------------------
        SiftModelHandler handler = new SiftModelHandler();
        handler.handle(mic, siftModel);

        // ------------------------------------------------------------
        // Assert – the handler must push a SiftingAppender onto the MIC.
        // We verify that pushObject was called exactly once with an
        // instance of ch.qos.logback.core.sift.SiftingAppender (any generic type).
        // ------------------------------------------------------------
        Mockito.verify(mic, Mockito.times(1)).pushObject(Mockito.argThat(
                new ArgumentMatcher<Object>() {
                    @Override
                    public boolean matches(Object argument) {
                        return argument != null &&
                               argument.getClass().getName()
                                       .equals("ch.qos.logback.core.sift.SiftingAppender");
                    }

                    @Override
                    public String toString() {
                        return "instance of SiftingAppender";
                    }
                }
        ));
    }
}
