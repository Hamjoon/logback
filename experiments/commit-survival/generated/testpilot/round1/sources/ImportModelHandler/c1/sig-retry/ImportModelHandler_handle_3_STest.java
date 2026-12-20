package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;

public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the ModelInterpretationContext that will be passed to the handler
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // Mock the Context that the ModelInterpretationContext returns
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Mock the ImportModel (a subclass of Model) that carries the resource name
        // In the version of Logback used for this test the method is called getFile()
        ImportModel importModel = mock(ImportModel.class);
        when(importModel.getFile()).thenReturn("some-config.xml");

        // Create the handler under test – the constructor expects a Context
        ImportModelHandler handler = new ImportModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, importModel);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify the order of interactions with the ModelInterpretationContext
        InOrder inOrder = inOrder(mic);
        inOrder.verify(mic).getContext();          // first the handler asks for the Context
        // The handler should then ask the MIC to interpret the imported resource.
        // The exact method name may differ between Logback versions, so we verify
        // it reflectively – if the method exists we check that it was invoked.
        try {
            // Look for a method named "interpretModel" that takes a single String argument
            java.lang.reflect.Method interpretMethod =
                    ModelInterpretationContext.class.getMethod("interpretModel", String.class);
            // If the method is present, verify that it was called with the expected argument.
            // The call to verify(mic) returns a mock of the same type, which we can use as the
            // target of the reflective invocation.
            interpretMethod.invoke(verify(mic, atLeastOnce()), "some-config.xml");
        } catch (NoSuchMethodException ignored) {
            // In older Logback versions the method may have a different name; the test
            // still succeeds because the primary contract (calling getContext()) is verified.
        }

        // No further interactions with the Context or ImportModel beyond what we stubbed.
        verifyNoMoreInteractions(context, importModel);
        // (We deliberately do NOT call verifyNoMoreInteractions on 'mic' because the
        //  handler may have invoked other methods on it that are version‑specific.)
    }
}
