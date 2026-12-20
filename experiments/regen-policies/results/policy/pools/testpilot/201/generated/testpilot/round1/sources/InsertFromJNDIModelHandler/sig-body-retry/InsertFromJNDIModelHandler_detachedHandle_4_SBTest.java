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

import javax.naming.NamingException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_detachedHandle_4_SBTest {

    @Test
    public void testDetachedHandle() throws NamingException {
        // ----- arrange -------------------------------------------------------
        // mocks for the container and the model
        ContextAwarePropertyContainer capc = Mockito.mock(ContextAwarePropertyContainer.class);
        InsertFromJNDIModel ifjm = Mockito.mock(InsertFromJNDIModel.class);

        // values that will be returned by the model
        final String envEntryName = "java:comp/env/myEnv";
        final String asKey = "myKey";
        final String scopeStr = "context";

        Mockito.when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
        Mockito.when(ifjm.getAs()).thenReturn(asKey);
        Mockito.when(ifjm.getScopeStr()).thenReturn(scopeStr);

        // the container simply returns the same string for subst()
        Mockito.when(capc.subst(envEntryName)).thenReturn(envEntryName);
        Mockito.when(capc.subst(asKey)).thenReturn(asKey);
        Mockito.when(capc.subst(scopeStr)).thenReturn(scopeStr);

        // capture info / error messages emitted by the handler
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        // mock Logback Context required by the handler's constructor
        Context logbackContext = Mockito.mock(Context.class);

        InsertFromJNDIModelHandler handler = new InsertFromJNDIModelHandler(logbackContext) {
            @Override
            public void addInfo(String msg) {
                infos.add(msg);
            }

            @Override
            public void addError(String msg) {
                errors.add(msg);
            }
        };

        // ----- static mocks --------------------------------------------------
        try (MockedStatic<ActionUtil> actionUtilMock = Mockito.mockStatic(ActionUtil.class);
             MockedStatic<JNDIUtil> jndiUtilMock = Mockito.mockStatic(JNDIUtil.class);
             MockedStatic<PropertyModelHandlerHelper> helperMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            // ActionUtil.stringToScope returns a known scope
            ActionUtil.Scope expectedScope = ActionUtil.Scope.LOCAL; // any valid enum constant
            actionUtilMock.when(() -> ActionUtil.stringToScope(scopeStr)).thenReturn(expectedScope);

            // JNDIUtil static behaviour
            javax.naming.Context jndiCtx = Mockito.mock(javax.naming.Context.class);
            jndiUtilMock.when(JNDIUtil::getInitialContext).thenReturn(jndiCtx);
            jndiUtilMock.when(() -> JNDIUtil.lookupString(jndiCtx, envEntryName)).thenReturn("theValue");

            // PropertyModelHandlerHelper.setProperty should be called with the resolved values
            helperMock.when(() -> PropertyModelHandlerHelper.setProperty(
                    Mockito.eq(capc),
                    Mockito.eq(asKey),
                    Mockito.eq("theValue"),
                    Mockito.eq(expectedScope)))
                    .thenAnswer(invocation -> null); // no‑op

            // ----- act ---------------------------------------------------------
            handler.detachedHandle(capc, ifjm);

            // ----- assert ------------------------------------------------------
            // No errors should have been recorded
            assertTrue("No errors expected", errors.isEmpty());

            // An info message should have been added
            assertEquals(1, infos.size());
            String expectedInfo = "Setting variable [" + asKey + "] to [theValue] in [" + expectedScope + "] scope";
            assertEquals(expectedInfo, infos.get(0));

            // Verify that the helper was invoked exactly once with the expected arguments
            helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(
                    capc, asKey, "theValue", expectedScope), Mockito.times(1));
        }
    }
}
