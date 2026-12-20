package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import javax.naming.NamingException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_handle_Test{

    private Context mockContext;
    private ModelInterpretationContext mic;
    private InsertFromJNDIModelHandler handler;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed
    }

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
        handler = spy(new InsertFromJNDIModelHandler(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void whenEnvEntryNameMissing_thenAddErrorAndReturn() throws Exception {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn("");
        when(model.getAs()).thenReturn("myVar");
        when(model.getScopeStr()).thenReturn("context");

        handler.handle(mic, model);

        verify(handler).addError(contains(InsertFromJNDIModel.ENV_ENTRY_NAME_ATTR + "] missing"));
        verify(handler, never()).addInfo(anyString());
        // JNDIUtil must not be called
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            jndiMock.verifyNoInteractions();
        }
    }

    @Test
    void whenAsKeyMissing_thenAddErrorAndReturn() throws Exception {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn("java:comp/env/entry");
        when(model.getAs()).thenReturn("");
        when(model.getScopeStr()).thenReturn("context");

        handler.handle(mic, model);

        verify(handler).addError(contains(InsertFromJNDIModel.AS_ATTR + "] missing"));
        verify(handler, never()).addInfo(anyString());
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            jndiMock.verifyNoInteractions();
        }
    }

    @Test
    void whenLookupSucceeds_thenSetPropertyAndAddInfo() throws Exception {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn("java:comp/env/entry");
        when(model.getAs()).thenReturn("myVar");
        when(model.getScopeStr()).thenReturn("context");

        // Mock static JNDIUtil
        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
             MockedStatic<ModelUtil> modelUtilMock = mockStatic(ModelUtil.class)) {

            javax.naming.Context jndiContext = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(jndiContext);
            jndiMock.when(() -> JNDIUtil.lookupString(jndiContext, "java:comp/env/entry"))
                    .thenReturn("lookupValue");

            handler.handle(mic, model);

            // verify info logging
            verify(handler).addInfo(contains("Setting variable [myVar] to [lookupValue] in ["));
            // verify that ModelUtil.setProperty was called with correct args
            Scope expectedScope = ActionUtil.stringToScope("context");
            modelUtilMock.verify(() -> ModelUtil.setProperty(mic, "myVar", "lookupValue", expectedScope));
        }
    }

    @Test
    void whenLookupReturnsNullOrEmpty_thenAddError() throws Exception {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn("java:comp/env/empty");
        when(model.getAs()).thenReturn("myVar");
        when(model.getScopeStr()).thenReturn("context");

        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            javax.naming.Context jndiContext = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(jndiContext);
            jndiMock.when(() -> JNDIUtil.lookupString(jndiContext, "java:comp/env/empty"))
                    .thenReturn("");

            handler.handle(mic, model);

            verify(handler).addError(contains("[java:comp/env/empty] has null or empty value"));
            verify(handler, never()).addInfo(anyString());
        }
    }

    @Test
    void whenNamingExceptionOccurs_thenAddError() throws Exception {
        InsertFromJNDIModel model = mock(InsertFromJNDIModel.class);
        when(model.getEnvEntryName()).thenReturn("java:comp/env/bad");
        when(model.getAs()).thenReturn("myVar");
        when(model.getScopeStr()).thenReturn("context");

        try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
            javax.naming.Context jndiContext = mock(javax.naming.Context.class);
            jndiMock.when(JNDIUtil::getInitialContext).thenReturn(jndiContext);
            jndiMock.when(() -> JNDIUtil.lookupString(jndiContext, "java:comp/env/bad"))
                    .thenThrow(new NamingException("lookup failed"));

            handler.handle(mic, model);

            verify(handler).addError(contains("Failed to lookup JNDI env-entry [java:comp/env/bad]"));
            verify(handler, never()).addInfo(anyString());
        }
    }
}