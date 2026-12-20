package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Test for {@link InsertFromJNDIModelHandler#handle(ModelInterpretationContext, InsertFromJNDIModel)}.
 */
public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the MIC and the model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);

        // The real InsertFromJNDIModel class (in the version used for the test)
        // exposes the following accessor methods – adapt the stubbing to those.
        when(model.getVariable()).thenReturn("myVar");               // var attribute
        when(model.getJndiName()).thenReturn("java:comp/env/myObj"); // jndiName attribute
        when(model.getDefaultValue()).thenReturn(null);              // defaultValue attribute
        when(model.getScope()).thenReturn("context");                // scope attribute

        // Mock a Context – required by the handler's constructor
        Context context = mock(Context.class);

        // -----------------------------------------------------------------
        // Mock static collaborators
        // -----------------------------------------------------------------
        try (var jndiMock = Mockito.mockStatic(JNDIUtil.class);
             var propMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            // JNDIUtil.lookup(String, Context) is the signature used by the handler
            jndiMock.when(() -> JNDIUtil.lookup("java:comp/env/myObj", context))
                    .thenReturn("lookupValue");

            // -----------------------------------------------------------------
            // Act
            // -----------------------------------------------------------------
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);
            handler.handle(mic, model);

            // -----------------------------------------------------------------
            // Assert – verify interactions with the static helpers
            // -----------------------------------------------------------------
            jndiMock.verify(() -> JNDIUtil.lookup("java:comp/env/myObj", context));

            propMock.verify(() -> PropertyModelHandlerHelper.setProperty(
                    mic,
                    "myVar",
                    "lookupValue",
                    ActionUtil.Scope.CONTEXT));
        }
    }
}
