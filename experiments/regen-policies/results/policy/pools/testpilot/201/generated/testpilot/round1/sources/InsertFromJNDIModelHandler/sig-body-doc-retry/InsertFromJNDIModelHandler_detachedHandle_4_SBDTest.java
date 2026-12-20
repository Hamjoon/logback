package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import org.mockito.Mockito;

import javax.naming.NamingException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModelHandler_detachedHandle_4_SBDTest {

    @Test
    public void testDetachedHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the container that performs property substitution
        ContextAwarePropertyContainer capc = Mockito.mock(ContextAwarePropertyContainer.class);
        Mockito.when(capc.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the model with required attributes
        InsertFromJNDIModel ifjm = Mockito.mock(InsertFromJNDIModel.class);
        Mockito.when(ifjm.getEnvEntryName()).thenReturn("java:comp/env/myEntry");
        Mockito.when(ifjm.getAs()).thenReturn("myVar");
        Mockito.when(ifjm.getScopeStr()).thenReturn("context"); // ActionUtil.stringToScope will map to CONTEXT

        // Mock the Logback Context required by the handler's constructor
        Context mockContext = Mockito.mock(Context.class);

        // Spy the handler so we can verify addInfo / addError calls
        InsertFromJNDIModelHandler handler = Mockito.spy(new InsertFromJNDIModelHandler(mockContext));

        // Mock JNDI static utilities
        javax.naming.Context mockJndiCtx = Mockito.mock(javax.naming.Context.class);
        try (var jndiUtilMock = Mockito.mockStatic(JNDIUtil.class);
             var propHelperMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            jndiUtilMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
            jndiUtilMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, "java:comp/env/myEntry"))
                        .thenReturn("value123");

            // PropertyModelHandlerHelper.setProperty is void – we just verify the call later
            propHelperMock.when(() -> PropertyModelHandlerHelper.setProperty(
                    capc, "myVar", "value123", Scope.CONTEXT))
                    .thenAnswer(invocation -> null);

            // ----- Act ---------------------------------------------------------
            handler.detachedHandle(capc, ifjm);

            // ----- Assert ------------------------------------------------------
            // Verify that the JNDI lookup was performed
            jndiUtilMock.verify(JNDIUtil::getInitialContext);
            jndiUtilMock.verify(() -> JNDIUtil.lookupString(mockJndiCtx, "java:comp/env/myEntry"));

            // Verify that the property was set with the correct scope
            propHelperMock.verify(() -> PropertyModelHandlerHelper.setProperty(
                    capc, "myVar", "value123", Scope.CONTEXT));

            // Verify that an informational message was logged
            Mockito.verify(handler).addInfo(Mockito.argThat(
                    msg -> msg.contains("Setting variable [myVar] to [value123]") &&
                           msg.contains("[" + Scope.CONTEXT + "] scope")));

            // Ensure no error messages were logged
            Mockito.verify(handler, Mockito.never()).addError(Mockito.anyString());
        }
    }
}
