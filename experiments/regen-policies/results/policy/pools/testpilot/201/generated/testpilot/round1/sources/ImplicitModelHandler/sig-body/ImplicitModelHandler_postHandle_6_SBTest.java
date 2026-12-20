package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)}.
 * The test verifies that when the handler holds a non‑error
 * {@link ImplicitModelDataForComplexProperty}, the protected
 * {@code postHandleComplex} method is invoked.
 */
public class ImplicitModelHandler_postHandle_6_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Create a spy of the handler so we can verify protected method calls.
        ImplicitModelHandler handler = Mockito.spy(new ImplicitModelHandler());

        // Mock the required arguments.
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Create a mock complex‑property data object.
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        // The data object must not be in error state.
        // The field is public in the real class, but we guard against it being a method.
        // If it is a field, we set it via reflection; otherwise we stub the getter.
        try {
            Field inErrorField = ImplicitModelDataForComplexProperty.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            inErrorField.setBoolean(complexData, false);
        } catch (NoSuchFieldException ignored) {
            // Assume a getter method exists; stub it to return false.
            when(complexData.inError).thenReturn(false);
        }

        // Inject the mock data and ensure the handler is not in error.
        Field implicitDataField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        implicitDataField.setAccessible(true);
        implicitDataField.set(handler, complexData);

        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // Stub the protected postHandleComplex method – we only want to know that it
        // was called, not to execute its real logic.
        doNothing().when(handler).postHandleComplex(any(ModelInterpretationContext.class),
                                                    any(Model.class),
                                                    any(ImplicitModelDataForComplexProperty.class));

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        handler.postHandle(mic, model);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Verify that postHandleComplex was invoked exactly once with the same
        // arguments we passed to postHandle.
        verify(handler, times(1)).postHandleComplex(eq(mic), eq(model), eq(complexData));

        // --------------------------------------------------------------------
        // Additional sanity checks – ensure no unexpected interactions.
        // --------------------------------------------------------------------
        verifyNoMoreInteractions(handler);
    }
}
