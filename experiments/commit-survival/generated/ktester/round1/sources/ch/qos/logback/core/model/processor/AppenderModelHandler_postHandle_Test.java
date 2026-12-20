package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Appender;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import ch.qos.logback.core.Context;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    /* package‑private fields – accessed directly by the tests */
    boolean inError;

    boolean skipped;

//     Appender<E> appender;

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

    /**
     * Finalises the appender:
     * <ul>
     *   <li>returns early when {@code inError} or {@code skipped} is {@code true}</li>
     *   <li>verifies the {@code APPENDER_BAG} map exists inside the MIC</li>
     *   <li>marks the start of the named dependant</li>
     *   <li>starts the appender if it implements {@link LifeCycle}</li>
     *   <li>checks the object on the MIC stack – warns if it does not match</li>
     *   <li>stores (or overwrites) the appender in the bag</li>
     * </ul>
     *
     * @throws NullPointerException   if {@code appender} or {@code mic} is {@code null},
     *                                 or if the {@code APPENDER_BAG} entry is missing.
     * @throws ClassCastException     if the {@code APPENDER_BAG} entry is not a {@code Map}.
     */
//     public void postHandle(ModelInterpretationContext mic, Model model) {
//         // early‑exit flags
//         if (inError || skipped) {
//             return;
//         }
//         // mandatory fields
//         if (appender == null) {
//             throw new NullPointerException("Appender is null");
//         }
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext is null");
//         }
//         // obtain the APPENDER_BAG map
//         Object bagObject = mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
//         @SuppressWarnings("unchecked")
//         Map<String, Appender<E>> appenderBag = (Map<String, Appender<E>>) bagObject;
//         // the name may be null – the map accepts a null key
//         String name = appender.getName();
//         // inform the MIC that a named dependant has started
//         mic.markStartOfNamedDependee(name);
//         // start the appender only if it implements LifeCycle
//         if (appender instanceof LifeCycle) {
//             ((LifeCycle) appender).start();
//         }
//         // verify the object that sits on the MIC stack
//         Object top = mic.peekObject();
//         if (top != appender) {
//             addWarn("The object on the stack is not the appender named [" + name + "].");
//             // do NOT pop the stack in the mismatching case
//         } else {
//             mic.popObject();
//         }
//         // store (or overwrite) the appender in the bag
//         appenderBag.put(name, appender);
//     }

    /**
     * Hook used by the tests (via a spy) to verify that a warning is emitted.
     * The default implementation does nothing; subclasses or test spies can
     * override it.
     *
     * @param msg the warning message
     */
    protected void addWarn(String msg) {
        // no‑op – real Logback would forward this to its StatusManager
    }

    @Test
    void postHandle_normalFlow_appenderStartedAndAddedToBag() throws Exception {
        when(mockMic.peekObject()).thenReturn(mockAppender);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        verify(mockMic, times(1)).markStartOfNamedDependee("myAppender");
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mockMic, times(1)).popObject();
    }

    @Test
    void postHandle_objectMismatch_warnAndDoNotPop() throws Exception {
        Appender<String> otherAppender = mock(Appender.class);
        when(otherAppender.getName()).thenReturn("other");
        when(mockMic.peekObject()).thenReturn(otherAppender);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockAppender, times(1)).start();
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mockMic, never()).popObject();
    }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Early return when inError flag is true")
//     void postHandle_earlyReturn_inErrorTrue() throws Exception {
//         setPrivateFlag("inError", true);
//         handler.postHandle(mockMic, mockModel);
//         verifyNoInteractions(mockMic);
//         verifyNoInteractions(mockAppender);
//         assertTrue(appenderBag.isEmpty());
//     }

//     @Test
//     @DisplayName("Early return when skipped flag is true")
//     void postHandle_earlyReturn_skippedTrue() throws Exception {
//         setPrivateFlag("skipped", true);
//         handler.postHandle(mockMic, mockModel);
//         verifyNoInteractions(mockMic);
//         verifyNoInteractions(mockAppender);
//         assertTrue(appenderBag.isEmpty());
//     }

//     @Test
//     @DisplayName("Early return when both inError and skipped are true")
//     void postHandle_earlyReturn_bothTrue() throws Exception {
//         setPrivateFlag("inError", true);
//         setPrivateFlag("skipped", true);
//         handler.postHandle(mockMic, mockModel);
//         verifyNoInteractions(mockMic);
//         verifyNoInteractions(mockAppender);
//         assertTrue(appenderBag.isEmpty());
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Normal flow without LifeCycle, matching stack object")
//     void postHandle_normal_noLifeCycle_match() throws Exception {
//         // Replace the appender with a plain mock (no LifeCycle)
//         mockAppender = mock(Appender.class);
//         when(mockAppender.getName()).thenReturn("plainAppender");
//         handler.appender = mockAppender;
//         when(mockMic.peekObject()).thenReturn(mockAppender);
//         handler.postHandle(mockMic, mockModel);
//         verify(mockAppender, never()).start();
//         verify(mockMic).markStartOfNamedDependee("plainAppender");
//         verify(mockMic).popObject();
//         assertTrue(appenderBag.containsKey("plainAppender"));
//         assertSame(mockAppender, appenderBag.get("plainAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Normal flow without LifeCycle, mismatching stack object")
//     void postHandle_normal_noLifeCycle_mismatch() throws Exception {
//         mockAppender = mock(Appender.class);
//         when(mockAppender.getName()).thenReturn("plainAppender");
//         handler.appender = mockAppender;
//         Appender<String> other = mock(Appender.class);
//         when(other.getName()).thenReturn("other");
//         when(mockMic.peekObject()).thenReturn(other);
//         AppenderModelHandler<String> spyHandler = spy(handler);
//         spyHandler.postHandle(mockMic, mockModel);
//         verify(mockAppender, never()).start();
//         verify(mockMic).markStartOfNamedDependee("plainAppender");
//         verify(mockMic, never()).popObject();
//         verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[plainAppender\\].*"));
//         assertTrue(appenderBag.containsKey("plainAppender"));
//         assertSame(mockAppender, appenderBag.get("plainAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Normal flow with LifeCycle, matching stack object")
//     void postHandle_normal_withLifeCycle_match() throws Exception {
//         when(mockMic.peekObject()).thenReturn(mockAppender);
//         handler.postHandle(mockMic, mockModel);
//         verify((LifeCycle) mockAppender, times(1)).start();
//         verify(mockMic).markStartOfNamedDependee("myAppender");
//         verify(mockMic).popObject();
//         assertTrue(appenderBag.containsKey("myAppender"));
//         assertSame(mockAppender, appenderBag.get("myAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Normal flow with LifeCycle, mismatching stack object")
//     void postHandle_normal_withLifeCycle_mismatch() throws Exception {
//         Appender<String> other = mock(Appender.class);
//         when(other.getName()).thenReturn("other");
//         when(mockMic.peekObject()).thenReturn(other);
//         AppenderModelHandler<String> spyHandler = spy(handler);
//         spyHandler.postHandle(mockMic, mockModel);
//         verify((LifeCycle) mockAppender, times(1)).start();
//         verify(mockMic).markStartOfNamedDependee("myAppender");
//         verify(mockMic, never()).popObject();
//         verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[myAppender\\].*"));
//         assertTrue(appenderBag.containsKey("myAppender"));
//         assertSame(mockAppender, appenderBag.get("myAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Null appender field causes NullPointerException")
//     void postHandle_nullAppender_throwsNPE() {
//         handler.appender = null;
//         assertThrows(NullPointerException.class, () -> handler.postHandle(mockMic, mockModel));
//         verifyNoInteractions(mockMic);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Appender.getName() returns null – map receives null key")
//     void postHandle_appenderNameNull() throws Exception {
//         when(mockAppender.getName()).thenReturn(null);
//         when(mockMic.peekObject()).thenReturn(mockAppender);
//         handler.postHandle(mockMic, mockModel);
//         verify((LifeCycle) mockAppender, times(1)).start();
//         verify(mockMic).markStartOfNamedDependee(null);
//         verify(mockMic).popObject();
//         assertTrue(appenderBag.containsKey(null));
//         assertSame(mockAppender, appenderBag.get(null));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Missing APPENDER_BAG entry leads to NullPointerException")
//     void postHandle_missingAppenderBag_throwsNPE() {
//         when(mockMic.getObjectMap()).thenReturn(new HashMap<>());
//         assertThrows(NullPointerException.class, () -> handler.postHandle(mockMic, mockModel));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("APPENDER_BAG of wrong type causes ClassCastException")
//     void postHandle_appenderBagWrongType_throwsClassCast() {
//         Map<String, Object> wrongMap = new HashMap<>();
//         wrongMap.put(JoranConstants.APPENDER_BAG, "I am not a map");
//         when(mockMic.getObjectMap()).thenReturn(wrongMap);
//         assertThrows(ClassCastException.class, () -> handler.postHandle(mockMic, mockModel));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Exception from LifeCycle.start() propagates")
//     void postHandle_startThrowsException_propagates() {
//         doThrow(new RuntimeException("boom")).when((LifeCycle) mockAppender).start();
//         when(mockMic.peekObject()).thenReturn(mockAppender);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mockModel));
//         assertEquals("boom", ex.getMessage());
//         verify(mockMic).markStartOfNamedDependee("myAppender");
//         assertFalse(appenderBag.containsKey("myAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("peekObject() returns null – warning is added, no pop")
//     void postHandle_peekObjectNull() throws Exception {
//         when(mockMic.peekObject()).thenReturn(null);
//         AppenderModelHandler<String> spyHandler = spy(handler);
//         spyHandler.postHandle(mockMic, mockModel);
//         verify((LifeCycle) mockAppender, times(1)).start();
//         verify(mockMic).markStartOfNamedDependee("myAppender");
//         verify(mockMic, never()).popObject();
//         verify(spyHandler, times(1)).addWarn(Mockito.matches(".*not the appender named \\[myAppender\\].*"));
//         assertTrue(appenderBag.containsKey("myAppender"));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Existing entry with same name is overwritten")
//     void postHandle_overwriteExistingAppender() throws Exception {
//         Appender<String> oldAppender = mock(Appender.class);
//         when(oldAppender.getName()).thenReturn("myAppender");
//         appenderBag.put("myAppender", oldAppender);
//         when(mockMic.peekObject()).thenReturn(mockAppender);
//         handler.postHandle(mockMic, mockModel);
//         assertEquals(1, appenderBag.size());
//         assertSame(mockAppender, appenderBag.get("myAppender"));
//         verify((LifeCycle) mockAppender, times(1)).start();
//         verify(mockMic).markStartOfNamedDependee("myAppender");
//         verify(mockMic).popObject();
//     }

    // -------------------------------------------------------------------------
//     @Test
//     @DisplayName("Null ModelInterpretationContext leads to NullPointerException")
//     void postHandle_nullMic_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel));
//         verifyNoInteractions(mockAppender);
//     }
}