package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_postHandle_Test {

    // System under test
    private AppenderModelHandler<String> handler;

    // Mocks
    @Mock
    private Context mockContext;

    @Mock
    private ModelInterpretationContext mockMic;

    @Mock
    private Model mockModel;

    // The appender used in the tests (implements both Appender and LifeCycle)
    @SuppressWarnings("unchecked")
    private Appender<String> mockAppender;

    // The APPENDER_BAG map that lives inside the ModelInterpretationContext
    private Map<String, Appender<String>> appenderBag;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock that implements both Appender and LifeCycle
        mockAppender = mock(Appender.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockAppender.getName()).thenReturn("myAppender");
        // Initialise the handler and inject the mock appender (field has package visibility)
        handler = new AppenderModelHandler<>(mockContext);
        handler.appender = mockAppender;
        // Prepare the APPENDER_BAG map that the handler expects inside the MIC
        appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mockMic.getObjectMap()).thenReturn(objectMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
        reset(mockContext, mockMic, mockModel, mockAppender);
    }

    /**
     * Set a private boolean field (inError / skipped) via reflection.
     */
    private void setPrivateFlag(String fieldName, boolean value) throws Exception {
        Field f = AppenderModelHandler.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(handler, value);
    }

    @Test
    void postHandle_normalFlow_appenderStartedAndAddedToBag() throws Exception {
        // Arrange
        when(mockMic.peekObject()).thenReturn(mockAppender);
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic, times(1)).markStartOfNamedDependee("myAppender");
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mockMic, times(1)).popObject();
    }

    @Test
    void postHandle_objectMismatch_warnAndDoNotPop() throws Exception {
        // Arrange
        Appender<String> otherAppender = mock(Appender.class);
        when(otherAppender.getName()).thenReturn("other");
        when(mockMic.peekObject()).thenReturn(otherAppender);
        // Act
        handler.postHandle(mockMic, mockModel);
        // Assert
        verify((LifeCycle) mockAppender, times(1)).start();
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mockMic, never()).popObject();
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Early return when inError flag is true")
    void postHandle_earlyReturn_inErrorTrue() throws Exception {
        setPrivateFlag("inError", true);
        handler.postHandle(mockMic, mockModel);
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockAppender);
        assertTrue(appenderBag.isEmpty());
    }

    @Test
    @DisplayName("Early return when skipped flag is true")
    void postHandle_earlyReturn_skippedTrue() throws Exception {
        setPrivateFlag("skipped", true);
        handler.postHandle(mockMic, mockModel);
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockAppender);
        assertTrue(appenderBag.isEmpty());
    }

    @Test
    @DisplayName("Early return when both inError and skipped are true")
    void postHandle_earlyReturn_bothTrue() throws Exception {
        setPrivateFlag("inError", true);
        setPrivateFlag("skipped", true);
        handler.postHandle(mockMic, mockModel);
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockAppender);
        assertTrue(appenderBag.isEmpty());
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Normal flow without LifeCycle, matching stack object")
    void postHandle_normal_noLifeCycle_match() throws Exception {
        // Replace the appender with a plain mock (no LifeCycle)
        mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("plainAppender");
        handler.appender = mockAppender;
        when(mockMic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mockMic, mockModel);
        verify(mockAppender, never()).start();
        verify(mockMic).markStartOfNamedDependee("plainAppender");
        verify(mockMic).popObject();
        assertTrue(appenderBag.containsKey("plainAppender"));
        assertSame(mockAppender, appenderBag.get("plainAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Normal flow without LifeCycle, mismatching stack object")
    void postHandle_normal_noLifeCycle_mismatch() throws Exception {
        mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("plainAppender");
        handler.appender = mockAppender;
        Appender<String> other = mock(Appender.class);
        when(other.getName()).thenReturn("other");
        when(mockMic.peekObject()).thenReturn(other);
        AppenderModelHandler<String> spyHandler = spy(handler);
        spyHandler.postHandle(mockMic, mockModel);
        verify(mockAppender, never()).start();
        verify(mockMic).markStartOfNamedDependee("plainAppender");
        verify(mockMic, never()).popObject();
        verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[plainAppender\\].*"));
        assertTrue(appenderBag.containsKey("plainAppender"));
        assertSame(mockAppender, appenderBag.get("plainAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Normal flow with LifeCycle, matching stack object")
    void postHandle_normal_withLifeCycle_match() throws Exception {
        when(mockMic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic).markStartOfNamedDependee("myAppender");
        verify(mockMic).popObject();
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Normal flow with LifeCycle, mismatching stack object")
    void postHandle_normal_withLifeCycle_mismatch() throws Exception {
        Appender<String> other = mock(Appender.class);
        when(other.getName()).thenReturn("other");
        when(mockMic.peekObject()).thenReturn(other);
        AppenderModelHandler<String> spyHandler = spy(handler);
        spyHandler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic).markStartOfNamedDependee("myAppender");
        verify(mockMic, never()).popObject();
        verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[myAppender\\].*"));
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Null appender field causes NullPointerException")
    void postHandle_nullAppender_throwsNPE() {
        handler.appender = null;
        assertThrows(NullPointerException.class, () -> handler.postHandle(mockMic, mockModel));
        verifyNoInteractions(mockMic);
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Appender.getName() returns null – map receives null key")
    void postHandle_appenderNameNull() throws Exception {
        when(mockAppender.getName()).thenReturn(null);
        when(mockMic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic).markStartOfNamedDependee(null);
        verify(mockMic).popObject();
        assertTrue(appenderBag.containsKey(null));
        assertSame(mockAppender, appenderBag.get(null));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Missing APPENDER_BAG entry leads to NullPointerException")
    void postHandle_missingAppenderBag_throwsNPE() {
        when(mockMic.getObjectMap()).thenReturn(new HashMap<>());
        assertThrows(NullPointerException.class, () -> handler.postHandle(mockMic, mockModel));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("APPENDER_BAG of wrong type causes ClassCastException")
    void postHandle_appenderBagWrongType_throwsClassCast() {
        Map<String, Object> wrongMap = new HashMap<>();
        wrongMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
        when(mockMic.getObjectMap()).thenReturn(wrongMap);
        assertThrows(ClassCastException.class, () -> handler.postHandle(mockMic, mockModel));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exception from LifeCycle.start() propagates")
    void postHandle_startThrowsException_propagates() {
        doThrow(new RuntimeException("boom")).when((LifeCycle) mockAppender).start();
        when(mockMic.peekObject()).thenReturn(mockAppender);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mockModel));
        assertEquals("boom", ex.getMessage());
        verify(mockMic).markStartOfNamedDependee("myAppender");
        assertFalse(appenderBag.containsKey("myAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("peekObject() returns null – warning is added, no pop")
    void postHandle_peekObjectNull() throws Exception {
        when(mockMic.peekObject()).thenReturn(null);
        AppenderModelHandler<String> spyHandler = spy(handler);
        spyHandler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic).markStartOfNamedDependee("myAppender");
        verify(mockMic, never()).popObject();
        verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[myAppender\\].*"));
        assertTrue(appenderBag.containsKey("myAppender"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Existing entry with same name is overwritten")
    void postHandle_overwriteExistingAppender() throws Exception {
        Appender<String> oldAppender = mock(Appender.class);
        when(oldAppender.getName()).thenReturn("myAppender");
        appenderBag.put("myAppender", oldAppender);
        when(mockMic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mockMic, mockModel);
        assertEquals(1, appenderBag.size());
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic).markStartOfNamedDependee("myAppender");
        verify(mockMic).popObject();
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Null ModelInterpretationContext leads to NullPointerException")
    void postHandle_nullMic_throwsNPE() {
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel));
        verifyNoInteractions(mockAppender);
    }
}
