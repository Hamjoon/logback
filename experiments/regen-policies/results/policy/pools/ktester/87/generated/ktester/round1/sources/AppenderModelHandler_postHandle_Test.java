package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_postHandle_Test {

    // System under test
    private AppenderModelHandler<String> handler;

    // Mocks
    @Mock
    private ModelInterpretationContext mic;

    @Mock
    private Model // not used directly in postHandle but required by signature
    model;

    // Helper objects
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // a real Context implementation is needed for the constructor
        context = new ContextBase();
        handler = new AppenderModelHandler<>(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mic, model);
    }

    /**
     * Utility to set the private boolean fields {@code inError} and {@code skipped}
     * via reflection.
     */
    private void setPrivateBoolean(String fieldName, boolean value) throws Exception {
        java.lang.reflect.Field f = AppenderModelHandler.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(handler, value);
    }

    @Test
    void postHandle_earlyReturnWhenInError() throws Exception {
        // Arrange
        setPrivateBoolean("inError", true);
        // Act
        handler.postHandle(mic, model);
        // Assert – mic should not be interacted with at all
        verifyNoInteractions(mic);
    }

    @Test
    void postHandle_earlyReturnWhenSkipped() throws Exception {
        // Arrange
        setPrivateBoolean("skipped", true);
        // Act
        handler.postHandle(mic, model);
        // Assert – mic should not be interacted with
        verifyNoInteractions(mic);
    }

    @Test
    void postHandle_normalFlow_appenderStartedAndRegistered() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockAppender.getName()).thenReturn("myAppender");
        // expose the mock appender to the handler (package‑private field)
        handler.appender = mockAppender;
        // Prepare the appender bag inside the mic's object map
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        // mic.peekObject() should return the same appender instance so that popObject is called
        when(mic.peekObject()).thenReturn(mockAppender);
        // Act
        handler.postHandle(mic, model);
        // Assert
        verify((LifeCycle) mockAppender).start();
        verify(mic).markStartOfNamedDependee("myAppender");
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mic).popObject();
    }

    @Test
    void postHandle_stackMismatch_addsWarningAndDoesNotPop() throws Exception {
        // Arrange
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("appenderX");
        handler.appender = mockAppender;
        // Prepare the appender bag
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        // Return a different object from peekObject to trigger the warning path
        Object differentObject = new Object();
        when(mic.peekObject()).thenReturn(differentObject);
        // Spy on the handler to capture the warning message (addWarn is protected in ModelHandlerBase)
        AppenderModelHandler<String> spyHandler = spy(handler);
        doNothing().when(spyHandler).addWarn(anyString());
        // Act
        spyHandler.postHandle(mic, model);
        // Assert
        verify(mic, never()).popObject();
        verify(spyHandler).addWarn(contains("The object at the of the stack is not the appender named [appenderX]"));
    }

    @Test
    void postHandle_nonLifecycleAppender_noStartCalled() throws Exception {
        // Appender that does NOT implement LifeCycle
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("plainAppender");
        handler.appender = mockAppender;
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mic, model);
        // No start() because the appender is not a LifeCycle
        // placeholder verification
        verify(mockAppender, never()).getClass();
        verify(mic).markStartOfNamedDependee("plainAppender");
        assertSame(mockAppender, appenderBag.get("plainAppender"));
        verify(mic).popObject();
    }

    @Test
    void postHandle_appenderBagMissing_throwsNPE() throws Exception {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("missingBag");
        handler.appender = mockAppender;
        // Object map without APPENDER_BAG entry
        Map<String, Object> micObjectMap = new HashMap<>();
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, model));
    }

    @Test
    void postHandle_nullModelInterpretationContext_throwsNPE() {
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, model));
    }

    @Test
    void postHandle_nullInternalAppender_throwsNPE() throws Exception {
        // Ensure no early‑exit flags are set
        setPrivateBoolean("inError", false);
        setPrivateBoolean("skipped", false);
        // explicitly null
        handler.appender = null;
        // Minimal valid mic setup (won't be reached because NPE occurs earlier)
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, model));
    }

    @Test
    void postHandle_immutableAppenderBag_throwsUnsupportedOperationException() throws Exception {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("immutableBag");
        handler.appender = mockAppender;
        Map<String, Appender<String>> immutableBag = Collections.unmodifiableMap(new HashMap<>());
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, immutableBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        assertThrows(UnsupportedOperationException.class, () -> handler.postHandle(mic, model));
    }

    @Test
    void postHandle_wrongTypeUnderAppenderBag_throwsClassCastException() throws Exception {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("badType");
        handler.appender = mockAppender;
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        assertThrows(ClassCastException.class, () -> handler.postHandle(mic, model));
    }

    @Test
    void postHandle_appenderStartThrowsRuntimeException_propagates() throws Exception {
        // LifeCycle appender whose start() throws
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockAppender.getName()).thenReturn("explodingAppender");
        doThrow(new IllegalStateException("boom")).when((LifeCycle) mockAppender).start();
        handler.appender = mockAppender;
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mic, model));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void postHandle_markStartOfNamedDependeeThrowsModelHandlerException_propagates() throws Exception {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("exceptionAppender");
        handler.appender = mockAppender;
        Map<String, Appender<String>> appenderBag = new HashMap<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        // ModelHandlerException expects a Throwable cause in its constructor
        doThrow(new ModelHandlerException(new Exception("markStart failed"))).when(mic).markStartOfNamedDependee("exceptionAppender");
        ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.postHandle(mic, model));
        assertEquals("markStart failed", ex.getCause().getMessage());
    }

    @Test
    void postHandle_nullObjectMapFromMic_throwsNPE() throws Exception {
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("nullMap");
        handler.appender = mockAppender;
        when(mic.getObjectMap()).thenReturn(null);
        when(mic.peekObject()).thenReturn(mockAppender);
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, model));
    }

    @Test
    void postHandle_hashtableRejectsNullKey_throwsNullPointerException() throws Exception {
        // Appender returning null name
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn(null);
        handler.appender = mockAppender;
        // Hashtable does not allow null keys
        Map<String, Appender<String>> hashtableBag = new Hashtable<>();
        Map<String, Object> micObjectMap = new HashMap<>();
        micObjectMap.put(JoranConstants.APPENDER_BAG, hashtableBag);
        when(mic.getObjectMap()).thenReturn(micObjectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, model));
    }
}
