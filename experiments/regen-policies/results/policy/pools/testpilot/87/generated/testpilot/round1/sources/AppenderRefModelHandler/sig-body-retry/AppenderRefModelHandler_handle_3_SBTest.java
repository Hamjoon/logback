package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // the correct type used by the handler
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AppenderRefModelHandler#handle(InterpretationContext, AppenderRefModel)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>the {@code ModelInterpretationContext} class could not be found (the handler actually uses {@code InterpretationContext});</li>
 *   <li>{@code AppenderRefModelHandler} requires a {@code Context} argument in its constructor.</li>
 * </ul>
 * This version supplies a mocked {@code Context}, uses the correct {@code InterpretationContext}
 * type, and keeps the verification of the protected {@code attachRefencedAppenders} method.
 */
public class AppenderRefModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);
        // Spy on a real handler instance so we can verify the protected call
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler(mockContext));

        // Mock the interpretation context that the handler receives
        InterpretationContext interpContext = Mockito.mock(InterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> appenderAttachable =
                (AppenderAttachable<Object>) Mockito.mock(AppenderAttachable.class);
        // The handler expects the top‑most object on the stack to be an AppenderAttachable
        Mockito.when(interpContext.peekObject()).thenReturn(appenderAttachable);

        // Mock the model element that represents an <appender-ref/> element
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);

        // ----- Act -----------------------------------------------------------
        handler.handle(interpContext, appenderRefModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the protected method was invoked with the exact arguments
        Mockito.verify(handler).attachRefencedAppenders(interpContext, appenderRefModel, appenderAttachable);
    }
}
