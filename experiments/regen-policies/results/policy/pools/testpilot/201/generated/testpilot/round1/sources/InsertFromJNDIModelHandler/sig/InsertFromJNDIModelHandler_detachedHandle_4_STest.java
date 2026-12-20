package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelHandler_detachedHandle_4_STest {

    @Test
    public void testDetachedHandle() {
        // Arrange
        ContextAwarePropertyContainer capc = Mockito.mock(ContextAwarePropertyContainer.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(capc.getContext()).thenReturn(context);

        InsertFromJNDIModel ifjm = Mockito.mock(InsertFromJNDIModel.class);
        String jndiName = "java:comp/env/myJndiValue";
        String propertyName = "myProperty";
        Mockito.when(ifjm.getJndiName()).thenReturn(jndiName);
        Mockito.when(ifjm.getPropertyName()).thenReturn(propertyName);

        // Mock static JNDIUtil.lookup to return a known value
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class);
             MockedStatic<PropertyModelHandlerHelper> helperMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            String lookedUpValue = "lookedUpValue";
            jndiMock.when(() -> JNDIUtil.lookup(jndiName)).thenReturn(lookedUpValue);

            // Act
            InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler();
            handler.detachedHandle(capc, ifjm);

            // Assert
            // Verify that JNDIUtil.lookup was called with the correct JNDI name
            jndiMock.verify(() -> JNDIUtil.lookup(jndiName));

            // Verify that PropertyModelHandlerHelper.setProperty was called with the expected arguments
            helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(capc, propertyName, lookedUpValue));
        }
    }
}
