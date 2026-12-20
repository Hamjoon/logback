package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link AppenderRefModelHandler#handle(ModelInterpretationContext, Model)} method.
 * The test verifies that when the object on top of the {@link ModelInterpretationContext}
 * stack implements {@link AppenderAttachable}, the handler delegates to
 * {@code attachRefencedAppenders(...)} with the correct arguments.
 */
public class AppenderRefModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context and make it return an AppenderAttachable
        ModelInterpretationContext interpContext = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> attachable = mock(AppenderAttachable.class);
        when(interpContext.peekObject()).thenReturn(attachable);

        // Create a simple AppenderRefModel instance (no special configuration needed)
        AppenderRefModel model = new AppenderRefModel();

        // Mock a Context required by the handler's constructor
        Context context = mock(Context.class);

        // Spy the handler so we can verify the protected method call
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler(context));

        // ----- Act -----------------------------------------------------------
        handler.handle(interpContext, model);

        // ----- Assert ---------------------------------------------------------
        // Verify that attachRefencedAppenders was invoked exactly once with the
        // expected arguments.
        verify(handler, times(1))
                .attachRefencedAppenders(eq(interpContext), eq(model), eq(attachable));

        // Ensure that no error was added to the context (the happy‑path should not call addError)
        verify(interpContext, never()).addError(anyString());
    }
}
