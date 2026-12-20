package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Tests the {@code handle} method of {@link SerializeModelModelHandler}.
 *
 * This test verifies the early‑exit path when the supplied {@code Model}
 * is *not* an instance of {@link SerializeModelModel}. In that case the
 * handler must log a warning and must *not* attempt to write a model
 * file.
 */
public class SerializeModelModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // 1. Create a spy of the handler so that we can verify protected calls.
        SerializeModelModelHandler handler = Mockito.spy(new SerializeModelModelHandler());

        // 2. Mock a Context and inject it – the handler inherits from
        //    ContextAwareBase which provides setContext().
        Context mockContext = Mockito.mock(Context.class);
        handler.setContext(mockContext);

        // 3. Mock the ModelInterpretationContext.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // No configurator hint (null) – we want to reach the type‑check branch.
        Mockito.when(mic.getConfiguratorHint()).thenReturn(null);
        // The top model is irrelevant for this branch, but we set it to null
        // to avoid any accidental NPEs later in the method.
        Mockito.when(mic.getTopModel()).thenReturn(null);
        // The subst method is also irrelevant; return the argument unchanged.
        Mockito.when(mic.subst(Mockito.anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // 4. Provide a Model that is NOT a SerializeModelModel.
        Model nonSerializeModel = Mockito.mock(Model.class);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        try {
            handler.handle(mic, nonSerializeModel);
        } catch (ModelHandlerException e) {
            // The method under test does not throw in this path; if it does,
            // the test should fail.
            fail("Unexpected ModelHandlerException: " + e.getMessage());
        }

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // 1. Verify that a warning was logged about the wrong model type.
        Mockito.verify(handler).addWarn(
                Mockito.contains("Model parameter is not of type SerializeModelModel"));

        // 2. Verify that writeModel was never invoked.
        Mockito.verify(handler, Mockito.never())
                .writeModel(anyString(), any(Model.class));
    }
}
