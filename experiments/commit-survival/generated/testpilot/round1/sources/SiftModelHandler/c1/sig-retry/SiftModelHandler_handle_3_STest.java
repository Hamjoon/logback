package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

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

        AppenderModel childAppender = new AppenderModel();
        // The class name is optional for this test; we set a plausible value
        // to avoid any internal validation that might reject a completely empty model.
        childAppender.setClassName("ch.qos.logback.core.ConsoleAppender");
        siftModel.addChild(childAppender);   // add the child model

        // ------------------------------------------------------------
        // Act – invoke the handler.
        // ------------------------------------------------------------
        SiftModelHandler handler = new SiftModelHandler(ctx);
        handler.handle(mic, siftModel);

        // ------------------------------------------------------------
        // Assert – the handler must push a SiftingAppender onto the MIC.
        // We verify that pushObject was called exactly once with an
        // instance of ch.qos.logback.core.sift.SiftingAppender.
        // ------------------------------------------------------------
        Mockito.verify(mic, Mockito.times(1)).pushObject(
                Mockito.argThat(argument ->
                        argument != null &&
                        argument instanceof SiftingAppender));
    }
}
