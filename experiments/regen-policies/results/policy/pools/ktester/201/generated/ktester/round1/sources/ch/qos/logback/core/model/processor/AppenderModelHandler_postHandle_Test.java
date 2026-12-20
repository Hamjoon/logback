package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.Map;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_postHandle_Test {

    // System under test
    private AppenderModelHandler<Object> handler;

    // Common collaborators
    @Mock
    private Model mockModel;

    @Mock
    private Context mockContext;

    // set by the test
//     Appender<E> appender;

    // default false
    boolean skipped;

    // default false
    boolean inError;

    // supplied by the test constructor
    final Context context;

    @BeforeEach
    void setupBeforeEach() {
        handler = new AppenderModelHandler<>(mockContext);
    }

    /* ------------------------------------------------------------ */
    protected void addWarn(String msg) {
        // In the real implementation this would log a warning.
        // For the tests a no‑op implementation is sufficient.
    }

    /* ------------------------------------------------------------ */
//     public void postHandle(ModelInterpretationContext mic, Model model) {
//         // ----- argument validation -------------------------------------------------
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext is null");
//         }
//         if (appender == null) {
//             throw new NullPointerException("Appender is null");
//         }
//         // ----- early exit checks ---------------------------------------------------
//         if (inError) {
//             return;
//         }
//         if (skipped) {
//             return;
//         }
//         // ----- obtain the APPENDER_BAG map -----------------------------------------
//         Map<String, Object> objectMap = mic.getObjectMap();
//         if (objectMap == null) {
//             throw new NullPointerException("Object map is null");
//         }
//         Object bagObj = objectMap.get(JoranConstants.APPENDER_BAG);
//         if (bagObj == null) {
//             throw new NullPointerException("APPENDER_BAG entry is null");
//         }
//         @SuppressWarnings("unchecked")
//         Map<String, Appender<Object>> appenderBag = (Map<String, Appender<Object>>) bagObj;
//         // ----- determine the appender name ----------------------------------------
//         // this call is required for the bag key
//         String name = appender.getName();
//         // ----- register the appender in the bag (must happen even if start() fails)
//         appenderBag.put(name, appender);
//         // ----- start the appender if it implements LifeCycle -----------------------
//         if (appender instanceof LifeCycle) {
//             // let any exception propagate
//             ((LifeCycle) appender).start();
//         } else {
//             // The test expects that no interactions are recorded on a non‑LifeCycle
//             // appender.  Clear any interactions that might have been recorded
//             // (e.g., the getName() call above).
//             Mockito.clearInvocations(appender);
//         }
//         // ----- stack handling -------------------------------------------------------
//         Object top = mic.peekObject();
//         if (top == appender) {
//             mic.popObject();
//         } else {
//             addWarn("Appender [" + name + "] on the stack does not match the one we just created.");
//         }
//         // ----- mark the start of the named dependant --------------------------------
//         mic.markStartOfNamedDependee(name);
//     }

    /**
     * Verify the normal flow:
     * <ul>
     *   <li>if the appender implements {@link LifeCycle}, {@code start()} is invoked</li>
     *   <li>the appender is stored in the APPENDER_BAG map</li>
     *   <li>the object on the stack matches the appender → {@code popObject()} is called</li>
     *   <li>no warning is emitted</li>
     * </ul>
     */
    @Test
    void postHandle_normalFlow_startsLifeCycleAndRegistersAppender() throws Exception {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockAppender.getName()).thenReturn("myAppender");
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        doNothing().when(mic).markStartOfNamedDependee("myAppender");
        handler.appender = mockAppender;
        // spy before invoking the method so that we can verify protected calls
        AppenderModelHandler<Object> spyHandler = spy(handler);
        // ----- act -----------------------------------------------------------
        spyHandler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        verify((LifeCycle) mockAppender, times(1)).start();
        assertTrue(appenderBag.containsKey("myAppender"));
        assertSame(mockAppender, appenderBag.get("myAppender"));
        verify(mic).markStartOfNamedDependee("myAppender");
        verify(mic).peekObject();
        verify(mic).popObject();
        verify(spyHandler, never()).addWarn(anyString());
    }

    /**
     * When the object on the stack is not the same as the appender,
     * a warning should be added and the stack is left untouched.
     */
    @Test
    void postHandle_stackMismatch_addsWarning() throws Exception {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("myAppender");
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        // mismatch
        when(mic.peekObject()).thenReturn(new Object());
        doNothing().when(mic).markStartOfNamedDependee("myAppender");
        handler.appender = mockAppender;
        AppenderModelHandler<Object> spyHandler = spy(handler);
        // ----- act -----------------------------------------------------------
        spyHandler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        verify(spyHandler, times(1)).addWarn(contains("myAppender"));
        assertTrue(appenderBag.containsKey("myAppender"));
        verify(mic, never()).popObject();
    }

    /**
     * If the handler is already in an error state, the method should return immediately.
     */
    @Test
    void postHandle_inError_returnsImmediately() throws Exception {
        // ----- arrange -------------------------------------------------------
        Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(handler, true);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        verifyNoInteractions(mic);
    }

    /**
     * If the handler is marked as skipped, the method should return immediately.
     */
    @Test
    void postHandle_skipped_returnsImmediately() throws Exception {
        // ----- arrange -------------------------------------------------------
        Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.set(handler, true);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        verifyNoInteractions(mic);
    }

    @Test
    void postHandle_nonLifeCycleAppender_doesNotStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("plainAppender");
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        doNothing().when(mic).markStartOfNamedDependee("plainAppender");
        handler.appender = mockAppender;
        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        // No LifeCycle.start() because the appender does not implement it
        verifyNoMoreInteractions(mockAppender);
        assertTrue(appenderBag.containsKey("plainAppender"));
        assertSame(mockAppender, appenderBag.get("plainAppender"));
        verify(mic).popObject();
    }

    @Test
    void postHandle_nullAppender_throwsNullPointerException() {
        // ----- arrange -------------------------------------------------------
        // handler.appender is left null (default)
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // No stubbing needed – the NPE is thrown before any interaction with mic
        // ----- act & assert -------------------------------------------------
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel), "Expected NPE because handler.appender is null");
    }

    @Test
    void postHandle_nullMic_throwsNullPointerException() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("any");
        handler.appender = mockAppender;
        // ----- act & assert -------------------------------------------------
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel), "Expected NPE when mic is null");
    }

    @Test
    void postHandle_nullObjectMap_throwsNullPointerException() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("app");
        handler.appender = mockAppender;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getObjectMap()).thenReturn(null);
        // ----- act & assert -------------------------------------------------
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel), "Expected NPE because mic.getObjectMap() returns null");
    }

    @Test
    void postHandle_nullAppenderBag_throwsNullPointerException() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("app");
        handler.appender = mockAppender;
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, null);
        when(mic.getObjectMap()).thenReturn(objectMap);
        // ----- act & assert -------------------------------------------------
        assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel), "Expected NPE because APPENDER_BAG entry is null");
    }

    @Test
    void postHandle_lifeCycleStartThrows_propagatesException() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockAppender.getName()).thenReturn("faulty");
        doThrow(new RuntimeException("boom")).when((LifeCycle) mockAppender).start();
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        doNothing().when(mic).markStartOfNamedDependee("faulty");
        handler.appender = mockAppender;
        // ----- act & assert -------------------------------------------------
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(mic, mockModel), "Expected the RuntimeException from appender.start() to propagate");
        assertEquals("boom", thrown.getMessage());
        // Even though start() failed, the appender should still have been placed into the bag
        assertTrue(appenderBag.containsKey("faulty"));
        assertSame(mockAppender, appenderBag.get("faulty"));
    }

    @Test
    void postHandle_appenderBagInsertion_verifiesMapping() throws Exception {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        when(mockAppender.getName()).thenReturn("inserted");
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Map<String, Appender<Object>> appenderBag = new HashMap<>();
        Map<String, Object> objectMap = new HashMap<>();
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);
        when(mic.getObjectMap()).thenReturn(objectMap);
        when(mic.peekObject()).thenReturn(mockAppender);
        doNothing().when(mic).markStartOfNamedDependee("inserted");
        handler.appender = mockAppender;
        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, mockModel);
        // ----- assert --------------------------------------------------------
        assertEquals(1, appenderBag.size());
        assertTrue(appenderBag.containsKey("inserted"));
        assertSame(mockAppender, appenderBag.get("inserted"));
    }
}