package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.naming.NamingException;
import java.util.HashMap;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_handle_Test {

    @Mock
    Context // mock for the Logback Context
    mockContext;

    // real MIC – we only need its substitution logic
    ModelInterpretationContext mic;

    // the class under test (spied to verify protected calls)
    InsertFromJNDIModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext – it only needs a Context instance
        mic = new ModelInterpretationContext(mockContext);
        // Spy the handler so we can verify calls to protected addError/addInfo methods
        handler = spy(new InsertFromJNDIModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
        clearInvocations(mockContext);
    }

    /**
     * Helper to create a mock InsertFromJNDIModel with the supplied attribute values.
     */
    private InsertFromJNDIModel mockModel(String envEntryName, String asKey, String scopeStr) {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn(envEntryName);
        when(model.getAs()).thenReturn(asKey);
        when(model.getScopeStr()).thenReturn(scopeStr);
        return model;
    }

    @Test
    void whenEnvEntryNameMissing_thenAddErrorAndReturn() throws Exception {
        InsertFromJNDIModel model = mockModel("", "someKey", "context");
        handler.handle(mic, model);
        // verify that an error about the missing envEntryName attribute was logged
        verify(handler, times(1)).addError(contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR));
        // ensure no further processing (lookup, property set) happened
        verifyNoInteractions(mockContext);
    }

    @Test
    void whenAsKeyMissing_thenAddErrorAndReturn() throws Exception {
        InsertFromJNDIModel model = mockModel("java:comp/env/myVar", "", "context");
        handler.handle(mic, model);
        verify(handler, times(1)).addError(contains(InsertFromJNDIModel.AS_ATTR));
        verifyNoInteractions(mockContext);
    }

    @Test
    void whenLookupSucceedsAndValueIsNonEmpty_thenPropertyIsSet() throws Exception {
        String envName = "java:comp/env/myVar";
        String asKey = "myVar";
        String scopeStr = "context";
        String lookupValue = "theValue";
        InsertFromJNDIModel model = mockModel(envName, asKey, scopeStr);
        // Mock static JNDIUtil methods
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
            MockedStatic<PropertyModelHandlerHelper> propMock = mockStatic(PropertyModelHandlerHelper.class)) {
            // Use the JNDI Context (javax.naming.Context) for lookup
            javax.naming.Context initCtx = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(initCtx);
            jndiMock.when(() -> JNDIUtil.lookupString(initCtx, envName)).thenReturn(lookupValue);
            handler.handle(mic, model);
            // verify info logging
            verify(handler, times(1)).addInfo(contains("Setting variable"));
            // verify that the helper was called with the right arguments
            propMock.verify(() -> PropertyModelHandlerHelper.setProperty(eq(mic), eq(asKey), eq(lookupValue), eq(ActionUtil.stringToScope(scopeStr))), times(1));
        }
    }

    @Test
    void whenLookupReturnsEmpty_thenAddError() throws Exception {
        String envName = "java:comp/env/emptyVar";
        String asKey = "emptyVar";
        String scopeStr = "local";
        InsertFromJNDIModel model = mockModel(envName, asKey, scopeStr);
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            javax.naming.Context initCtx = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(initCtx);
            // all spaces
            jndiMock.when(() -> JNDIUtil.lookupString(initCtx, envName)).thenReturn("   ");
            handler.handle(mic, model);
            verify(handler, times(1)).addError(contains(envName));
            // ensure property helper was never called
            try (MockedStatic<PropertyModelHandlerHelper> propMock = mockStatic(PropertyModelHandlerHelper.class)) {
                propMock.verifyNoInteractions();
            }
        }
    }

    @Test
    void whenLookupThrowsNamingException_thenAddError() throws Exception {
        String envName = "java:comp/env/badVar";
        String asKey = "badVar";
        String scopeStr = "context";
        InsertFromJNDIModel model = mockModel(envName, asKey, scopeStr);
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            javax.naming.Context initCtx = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(initCtx);
            jndiMock.when(() -> JNDIUtil.lookupString(initCtx, envName)).thenThrow(new NamingException("lookup failed"));
            handler.handle(mic, model);
            verify(handler, times(1)).addError(contains("Failed to lookup JNDI env-entry"));
        }
    }
}
