package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link InsertFromJNDIModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class InsertFromJNDIModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        InsertFromJNDIModel model = Mockito.mock(InsertFromJNDIModel.class);
        Mockito.when(model.getVar()).thenReturn("myVar");
        Mockito.when(model.getJndiName()).thenReturn("java:comp/env/myObj");
        Mockito.when(model.getDefaultValue()).thenReturn(null);
        Mockito.when(model.getScope()).thenReturn("context");

        // Mock static methods
        try (var jndiMock = Mockito.mockStatic(JNDIUtil.class);
             var propMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            // JNDI lookup should return a non‑null value
            jndiMock.when(() -> JNDIUtil.lookup("java:comp/env/myObj"))
                    .thenReturn("lookupValue");

            // Act
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();
            handler.handle(mic, model);

            // Assert
            // Verify that JNDIUtil.lookup was invoked with the expected name
            jndiMock.verify(() -> JNDIUtil.lookup("java:comp/env/myObj"));

            // Verify that the property was set with the correct scope and value
            propMock.verify(() -> PropertyModelHandlerHelper.setProperty(
                    mic,
                    "myVar",
                    "lookupValue",
                    ActionUtil.Scope.CONTEXT));
        }
    }
}
