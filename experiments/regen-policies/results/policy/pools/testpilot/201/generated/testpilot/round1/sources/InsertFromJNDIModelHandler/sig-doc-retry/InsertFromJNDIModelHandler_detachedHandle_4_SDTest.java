package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_detachedHandle_4_SDTest {

    @Test
    public void testDetachedHandle() {
        // Arrange
        Context context = mock(Context.class);
        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(context);

        ContextAwarePropertyContainer capc = mock(ContextAwarePropertyContainer.class);
        InsertFromJNDIModel ifjm = mock(InsertFromJNDIModel.class);

        final String jndiName = "java:comp/env/myJndiValue";
        final String propertyName = "myProperty";
        final String jndiLookupResult = "resolvedValue";
        final Scope scope = Scope.LOCAL;

        // The real model uses getJndiName() (not getName())
        when(ifjm.getJndiName()).thenReturn(jndiName);
        when(ifjm.getPropertyName()).thenReturn(propertyName);
        when(ifjm.getScope()).thenReturn(scope);

        // Mock static JNDIUtil.lookup(String, Context) to return a known value
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class)) {
            jndiMock.when(() -> JNDIUtil.lookup(jndiName, context)).thenReturn(jndiLookupResult);

            // Mock static PropertyModelHandlerHelper.setProperty to verify the call
            try (MockedStatic<PropertyModelHandlerHelper> helperMock =
                         Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

                // Act
                handler.detachedHandle(capc, ifjm);

                // Assert
                // Verify that JNDIUtil.lookup was called with the correct JNDI name and context
                jndiMock.verify(() -> JNDIUtil.lookup(jndiName, context), times(1));

                // Verify that the property was set on the container with the correct arguments
                helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(
                        capc,
                        propertyName,
                        jndiLookupResult,
                        scope), times(1));
            }
        }
    }
}
