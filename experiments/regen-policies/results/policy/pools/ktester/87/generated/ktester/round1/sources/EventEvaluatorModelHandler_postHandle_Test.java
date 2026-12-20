package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_postHandle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    Model mockModel;

    // a generic EventEvaluator mock that also implements LifeCycle
    @Mock
    EventEvaluator<?> mockEvaluatorWithLifeCycle;

    @Mock
    EventEvaluator<?> mockEvaluatorWithoutLifeCycle;

    // the real handler (spied)
    EventEvaluatorModelHandler handler;

    // spy to verify protected logging calls
    EventEvaluatorModelHandler spyHandler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real handler instance with the mocked Context
        handler = new EventEvaluatorModelHandler(mockContext);
        // Spy on it so we can verify calls to protected methods (addInfo, addWarn, addError)
        spyHandler = spy(handler);
        // Reset the default state of the handler fields
        spyHandler.evaluator = null;
        spyHandler.inError = false;
    }

    /**
     * Normal flow:
     * - evaluator implements LifeCycle
     * - top of the stack is the same evaluator
     * - context already contains an evaluator map
     * Expect:
     *   * evaluator.start() is invoked
     *   * addInfo is called with a message containing the evaluator name
     *   * evaluator is stored in the map
     */
    @Test
    void postHandle_normalFlow_successful() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("myEval");
        // make the mock also implement LifeCycle
        LifeCycle lc = (LifeCycle) mockEvaluatorWithLifeCycle;
        doNothing().when(lc).start();
        // set handler fields
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        // MIC stack behaviour
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        // popObject does nothing (void)
        doNothing().when(mockMic).popObject();
        // context map – we provide a mutable map so we can assert later
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        // LifeCycle.start should have been called
        verify(lc, times(1)).start();
        // addInfo should have been called (message contains evaluator name)
        verify(spyHandler, times(1)).addInfo(contains("myEval"));
        // evaluator should be stored in the map under its name
        assertTrue(evaluatorMap.containsKey("myEval"));
        assertSame(mockEvaluatorWithLifeCycle, evaluatorMap.get("myEval"));
    }

    /**
     * When the object on top of the stack is NOT the evaluator,
     * the handler should emit a warning and NOT modify the evaluator map.
     */
    @Test
    void postHandle_topObjectMismatch_warnsAndDoesNotStore() throws Exception {
        // arrange
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        // MIC returns a different object
        Object otherObject = new Object();
        when(mockMic.peekObject()).thenReturn(otherObject);
        // popObject should never be called
        doNothing().when(mockMic).popObject();
        // context map – should stay untouched
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(spyHandler, times(1)).addWarn(contains("top the of the stack"));
        // evaluator map must stay empty
        assertTrue(evaluatorMap.isEmpty());
        // popObject must not be invoked because the branch does not reach it
        verify(mockMic, never()).popObject();
    }

    /**
     * If the evaluator does NOT implement LifeCycle, start() must not be called
     * and no info message about starting should be logged.
     */
    @Test
    void postHandle_evaluatorNotLifeCycle_noStartNoInfo() throws Exception {
        // arrange
        when(mockEvaluatorWithoutLifeCycle.getName()).thenReturn("plainEval");
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithoutLifeCycle);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        // No start() because evaluator is not a LifeCycle
        // (cannot verify directly, just ensure no exception and map contains evaluator)
        assertTrue(evaluatorMap.containsKey("plainEval"));
        // No info about starting should be logged
        verify(spyHandler, never()).addInfo(contains("Starting evaluator"));
    }

    /**
     * If the context does not contain an evaluator map, an error should be logged.
     */
    @Test
    void postHandle_missingEvaluatorMap_logsError() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("noMapEval");
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        doNothing().when(mockMic).popObject();
        // Context returns null for the evaluator map
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(spyHandler, times(1)).addError(contains("Could not find EvaluatorMap"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_inErrorFlag_earlyReturn() throws Exception {
        // arrange
        // flag forces early return
        spyHandler.inError = true;
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert – no interaction with the MIC or logging methods
        verifyNoInteractions(mockMic);
        verify(spyHandler, never()).addInfo(anyString());
        verify(spyHandler, never()).addWarn(anyString());
        verify(spyHandler, never()).addError(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_lifeCycleEvaluator_startsAndLogsInfo() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("myEval");
        // make the mock also implement LifeCycle
        LifeCycle lc = (LifeCycle) mockEvaluatorWithLifeCycle;
        doNothing().when(lc).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(lc, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("myEval"));
        assertTrue(evaluatorMap.containsKey("myEval"));
        assertSame(mockEvaluatorWithLifeCycle, evaluatorMap.get("myEval"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_evaluatorMapPutSuccess_storesEvaluator() throws Exception {
        // arrange
        when(mockEvaluatorWithoutLifeCycle.getName()).thenReturn("plainEval");
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithoutLifeCycle);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        assertTrue(evaluatorMap.containsKey("plainEval"));
        assertSame(mockEvaluatorWithoutLifeCycle, evaluatorMap.get("plainEval"));
        verify(spyHandler, never()).addInfo(anyString());
        verify(spyHandler, never()).addWarn(anyString());
        verify(spyHandler, never()).addError(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_exceptionDuringMapPut_logsErrorWithCause() throws Exception {
        // arrange
        when(mockEvaluatorWithoutLifeCycle.getName()).thenReturn("badMapEval");
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithoutLifeCycle);
        doNothing().when(mockMic).popObject();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> mockMap = mock(Map.class);
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(mockMap);
        doThrow(new UnsupportedOperationException("unmodifiable")).when(mockMap).put(anyString(), any());
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert – error logged with the original exception as cause
        verify(spyHandler, times(1)).addError(contains("Could not set evaluator named"), any(UnsupportedOperationException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_lifeCycleEvaluator_stackMismatch_startsAndWarns() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("mismatchEval");
        LifeCycle lc = (LifeCycle) mockEvaluatorWithLifeCycle;
        doNothing().when(lc).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        // peek returns a *different* object
        when(mockMic.peekObject()).thenReturn(new Object());
        // popObject must not be called
        doNothing().when(mockMic).popObject();
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        // evaluator started
        verify(lc, times(1)).start();
        // info logged
        verify(spyHandler, times(1)).addInfo(contains("mismatchEval"));
        // warning
        verify(spyHandler, times(1)).addWarn(contains("top the of the stack"));
        // map must not be touched – we can verify that getObject was never called
        verify(mockContext, never()).getObject(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_lifeCycleEvaluator_nullMap_logsErrorAfterStart() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("nullMapEval");
        LifeCycle lc = (LifeCycle) mockEvaluatorWithLifeCycle;
        doNothing().when(lc).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        doNothing().when(mockMic).popObject();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(lc, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("nullMapEval"));
        verify(spyHandler, times(1)).addError(contains("Could not find EvaluatorMap"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_nullEvaluator_throwsNullPointerException() {
        // arrange
        // explicit null
        spyHandler.evaluator = null;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(null);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act & assert
        assertThrows(NullPointerException.class, () -> spyHandler.postHandle(mockMic, mockModel));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_peekObjectThrowsException_propagates() {
        // arrange
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenThrow(new RuntimeException("peek failure"));
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyHandler.postHandle(mockMic, mockModel));
        assertEquals("peek failure", ex.getMessage());
        // ensure no further interactions
        verify(spyHandler, never()).addInfo(anyString());
        verify(spyHandler, never()).addWarn(anyString());
        verify(spyHandler, never()).addError(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_popObjectThrowsException_propagates() {
        // arrange
        when(mockEvaluatorWithoutLifeCycle.getName()).thenReturn("popFailEval");
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithoutLifeCycle);
        doThrow(new IllegalStateException("pop failure")).when(mockMic).popObject();
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyHandler.postHandle(mockMic, mockModel));
        assertEquals("pop failure", ex.getMessage());
        // map handling must not happen
        verify(mockContext, never()).getObject(anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_contextGetObjectThrowsException_logsError() throws Exception {
        // arrange
        when(mockEvaluatorWithoutLifeCycle.getName()).thenReturn("ctxFailEval");
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithoutLifeCycle);
        doNothing().when(mockMic).popObject();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenThrow(new RuntimeException("context failure"));
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert – error logged with the original exception as cause
        verify(spyHandler, times(1)).addError(contains("Could not set evaluator named"), any(RuntimeException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void postHandle_nullIntercon_throwsNullPointerException() {
        // arrange
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        // act & assert
        assertThrows(NullPointerException.class, () -> spyHandler.postHandle(null, mockModel));
    }
}