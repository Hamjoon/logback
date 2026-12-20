package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link PropertyModelHandler#handle(ModelInterpretationContext, Model)} method.
 * The test exercises the path where none of the recognised attribute groups
 * (file, resource, value/name) are present, which should result in an
 * {@code INVALID_ATTRIBUTES} error being recorded via {@code addError(...)}.
 */
public class PropertyModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock a Context required by the PropertyModelHandler constructor.
        Context context = mock(Context.class);

        // Create a real handler and spy on it so we can verify protected calls.
        PropertyModelHandler handler = Mockito.spy(new PropertyModelHandler(context));

        // Mock the interpretation context – only the subst method is used in the
        // code path we are testing, and it can simply return its argument.
        ModelInterpretationContext interpretationContext = mock(ModelInterpretationContext.class);
        when(interpretationContext.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock a PropertyModel that has *no* file, resource, name or value set.
        // This forces the handler to fall through to the INVALID_ATTRIBUTES case.
        PropertyModel propertyModel = mock(PropertyModel.class);
        when(propertyModel.getScopeStr()).thenReturn(null);
        when(propertyModel.getFile()).thenReturn(null);
        when(propertyModel.getResource()).thenReturn(null);
        when(propertyModel.getName()).thenReturn(null);
        when(propertyModel.getValue()).thenReturn(null);

        // The handler expects a Model, so we cast the mock.
        Model model = propertyModel;

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        handler.handle(interpretationContext, model);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Verify that addError was called exactly once with a message that
        // contains the constant text used for invalid attribute errors.
        // The constant is defined in PropertyModelHandler as
        //   private static final String INVALID_ATTRIBUTES = "Invalid attributes";
        // Since it is private we match on the substring.
        verify(handler, times(1)).addError(Mockito.argThat(msg ->
                msg != null && msg.toLowerCase().contains("invalid")));
    }
}
