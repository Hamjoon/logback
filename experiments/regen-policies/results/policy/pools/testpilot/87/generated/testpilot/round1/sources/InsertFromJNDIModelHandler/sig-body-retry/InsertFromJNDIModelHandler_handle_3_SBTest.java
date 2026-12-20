package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.naming.Context as JndiContext;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class InsertFromJNDIModelHandler_handle_3_SBTest {

    /**
     * Tests the successful handling of an {@link InsertFromJNDIModel}.
     * The test verifies that:
     * <ul>
     *   <li>the JNDI lookup is performed and returns a non‑empty value,</li>
     *   <li>the variable is set via {@link PropertyModelHandlerHelper#setProperty},</li>
     *   <li>an informational message is recorded, and</li>
     *   <li>no error messages are recorded.</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // Mock InsertFromJNDIModel
        InsertFromJNDIModel model = Mockito.mock(InsertFromJNDIModel.class);

        // Test data
        final String envEntryName = "java:comp/env/myEntry";
        final String asKey = "myVar";
        final String scopeStr = "context"; // ActionUtil.stringToScope will map to Scope.CONTEXT
        final String jndiValue = "valueFromJndi";

        // mic.subst should return the original strings (no substitution)
        Mockito.when(mic.subst(envEntryName)).thenReturn(envEntryName);
        Mockito.when(mic.subst(asKey)).thenReturn(asKey);
        Mockito.when(mic.subst(scopeStr)).thenReturn(scopeStr);

        // model getters
        Mockito.when(model.getEnvEntryName()).thenReturn(envEntryName);
        Mockito.when(model.getAs()).thenReturn(asKey);
        Mockito.when(model.getScopeStr()).thenReturn(scopeStr);

        // Mock static JNDIUtil methods
        JndiContext jndiCtx = Mockito.mock(JndiContext.class);
        try (MockedStatic<JNDIUtil> jndiMock = Mockito.mockStatic(JNDIUtil.class);
             MockedStatic<PropertyModelHandlerHelper> propMock = Mockito.mockStatic(PropertyModelHandlerHelper.class)) {

            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(jndiCtx);
            jndiMock.when(() -> JNDIUtil.lookupString(jndiCtx, envEntryName)).thenReturn(jndiValue);

            // Mock Context required by the handler
            Context logbackContext = Mockito.mock(Context.class);
            // Create a test handler that records info / error messages
            TestableInsertFromJNDIModelHandler handler = new TestableInsertFromJNDIModelHandler(logbackContext);

            // ----- act ---------------------------------------------------------
            handler.handle(mic, model);

            // ----- assert ------------------------------------------------------
            // Verify that the info message was recorded correctly
            Scope expectedScope = ActionUtil.stringToScope(scopeStr);
            String expectedInfo = "Setting variable [" + asKey + "] to [" + jndiValue + "] in [" + expectedScope + "] scope";
            assertEquals(1, handler.infos.size());
            assertEquals(expectedInfo, handler.infos.get(0));

            // No errors should have been recorded
            assertTrue(handler.errors.isEmpty());

            // Verify that PropertyModelHandlerHelper.setProperty was called with the right arguments
            propMock.verify(() -> PropertyModelHandlerHelper.setProperty(mic, asKey, jndiValue, expectedScope), Mockito.times(1));
        }
    }

    /**
     * A thin subclass of {@link InsertFromJNDIModelHandler} that captures
     * calls to {@code addInfo} and {@code addError} for verification.
     */
    private static class TestableInsertFromJNDIModelHandler extends InsertFromJNDIModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableInsertFromJNDIModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }
}
