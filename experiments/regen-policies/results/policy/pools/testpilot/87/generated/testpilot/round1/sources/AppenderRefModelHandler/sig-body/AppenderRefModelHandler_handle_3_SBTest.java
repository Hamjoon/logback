package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        // Create a real handler and spy on it so we can verify the protected method call
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler());

        // Mock the interpretation context to return an AppenderAttachable at the top of the stack
        ModelInterpretationContext interpContext = Mockito.mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> appenderAttachable = (AppenderAttachable<Object>) Mockito.mock(AppenderAttachable.class);
        Mockito.when(interpContext.peekObject()).thenReturn(appenderAttachable);

        // Mock the model – it must be an AppenderRefModel
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);

        // Act
        handler.handle(interpContext, appenderRefModel);

        // Assert
        // Verify that the protected method attachRefencedAppenders was invoked with the expected arguments
        Mockito.verify(handler).attachRefencedAppenders(interpContext, appenderRefModel, appenderAttachable);
    }
}
