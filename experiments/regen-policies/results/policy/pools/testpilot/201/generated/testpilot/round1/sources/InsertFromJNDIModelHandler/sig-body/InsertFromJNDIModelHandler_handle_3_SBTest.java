package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

public class InsertFromJNDIModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        InsertFromJNDIModel model = Mockito.mock(InsertFromJNDIModel.class);

        // Create a spy so we can verify the protected detachedHandle call
        InsertFromJNDIModelHandler handler = Mockito.spy(new InsertFromJNDIModelHandler());

        // Stub out the detachedHandle method – we are only interested in the fact that it is invoked
        Mockito.doNothing()
               .when(handler)
               .detachedHandle(Mockito.eq(mic), Mockito.eq(model));

        // Act
        handler.handle(mic, model);

        // Assert – verify that detachedHandle was called exactly once with the same arguments
        Mockito.verify(handler, Mockito.times(1))
               .detachedHandle(Mockito.eq(mic), Mockito.eq(model));
    }
}
