package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link AppenderRefModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}
 * method. The test verifies that when the object on top of the {@code ModelInterpretationContext}
 * stack implements {@link AppenderAttachable}, the handler delegates to
 * {@code attachRefencedAppenders(...)} with the correct arguments.
 */
public class AppenderRefModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interpretation context to return an AppenderAttachable on peekObject()
        ModelInterpretationContext interpContext = mock(ModelInterpretationContext.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);
        when(interpContext.peekObject()).thenReturn(attachable);

        // Mock the model – it must be an AppenderRefModel (a subclass of Model)
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);

        // Spy the handler so we can verify the protected helper method is invoked
        AppenderRefModelHandler handler = Mockito.spy(new AppenderRefModelHandler());

        // Stub out the private/protected method to avoid side‑effects
        // (the method is package‑private in the real source, so Mockito can intercept it)
        doNothing().when(handler).attachRefencedAppenders(
                any(ModelInterpretationContext.class),
                any(AppenderRefModel.class),
                any(AppenderAttachable.class));

        // ----- Act -----------------------------------------------------------
        handler.handle(interpContext, appenderRefModel);

        // ----- Assert --------------------------------------------------------
        // Verify that attachRefencedAppenders was called exactly once with the same
        // arguments we supplied to handle()
        verify(handler, times(1)).attachRefencedAppenders(
                eq(interpContext),
                eq(appenderRefModel),
                eq(attachable));
    }
}
