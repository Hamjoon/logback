package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.model.ModelUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import javax.naming.NamingException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class InsertFromJNDIModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        // Mock the Logback Context required by the handler's constructor.
        Context logbackContext = mock(Context.class);
        // Spy the handler so we can verify protected addError/addInfo calls.
        InsertFromJNDIModelHandler handler = Mockito.spy(new InsertFromJNDIModelHandler(logbackContext));

        // Mock the ModelInterpretationContext – only subst() is needed for this test.
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // subst() simply returns its argument (no variable substitution in the test).
        when(mic.subst(anyString())).thenAnswer((Answer<String>) invocation -> invocation.getArgument(0));

        // -----------------------------------------------------------------
        // SUCCESS CASE – valid attributes, JNDI lookup returns a non‑empty value
        // -----------------------------------------------------------------
        InsertFromJNDIModel successModel = mock(InsertFromJNDIModel.class);
        when(successModel.getEnvEntryName()).thenReturn("java:comp/env/myEntry");
        when(successModel.getAs()).thenReturn("myVar");
        when(successModel.getScopeStr()).thenReturn("context"); // ActionUtil.Scope.CONTEXT

        // Mock static JNDIUtil methods.
        try (var jndiMock = mockStatic(JNDIUtil.class);
             var modelUtilMock = mockStatic(ModelUtil.class)) {

            // JNDIUtil.getInitialContext() returns a dummy javax.naming.Context.
            javax.naming.Context dummyCtx = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(dummyCtx);
            // JNDIUtil.lookupString returns a non‑empty string.
            jndiMock.when(() -> JNDIUtil.lookupString(dummyCtx, "java:comp/env/myEntry"))
                    .thenReturn("jndiValue");

            // Invoke the handler.
            handler.handle(mic, successModel);

            // Verify that an informational message was logged.
            verify(handler, times(1)).addInfo(contains("Setting variable [myVar] to [jndiValue] in [CONTEXT] scope"));

            // Verify that ModelUtil.setProperty was called with the expected arguments.
            modelUtilMock.verify(() -> ModelUtil.setProperty(eq(mic), eq("myVar"), eq("jndiValue"), eq(Scope.CONTEXT)),
                    times(1));
        }

        // -----------------------------------------------------------------
        // ERROR CASE – missing required attributes (envEntryName and as)
        // -----------------------------------------------------------------
        InsertFromJNDIModel errorModel = mock(InsertFromJNDIModel.class);
        when(errorModel.getEnvEntryName()).thenReturn(""); // missing
        when(errorModel.getAs()).thenReturn(null);        // missing
        when(errorModel.getScopeStr()).thenReturn("local"); // any valid scope – won't be used

        // Reset interactions on the handler spy.
        clearInvocations(handler);
        // Ensure no static JNDI calls happen for the error path.
        try (var jndiMock = mockStatic(JNDIUtil.class);
             var modelUtilMock = mockStatic(ModelUtil.class)) {

            // Invoke the handler with the erroneous model.
            handler.handle(mic, errorModel);

            // Two errors should be reported – one for each missing attribute.
            verify(handler, times(2)).addError(anyString());

            // JNDIUtil.getInitialContext must never be called when validation fails.
            jndiMock.verifyNoInteractions();
            // ModelUtil.setProperty must never be called.
            modelUtilMock.verifyNoInteractions();
        }
    }
}
