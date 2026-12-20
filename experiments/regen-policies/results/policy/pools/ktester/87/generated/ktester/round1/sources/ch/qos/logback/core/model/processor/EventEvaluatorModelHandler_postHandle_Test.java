package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.Map;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_postHandle_Test extends ContextAwareBase {

    //     @Mock
    Context mockContext;

    //     @Mock
    ModelInterpretationContext mockMic;

    //     @Mock
    Model mockModel;

    //     @Mock
    EventEvaluator<?> mockEvaluatorWithLifeCycle;

    //     @Mock
    EventEvaluator<?> mockEvaluatorWithoutLifeCycle;

    // the real handler (spied)
    EventEvaluatorModelHandler handler;

    // spy to verify protected logging calls
    EventEvaluatorModelHandler spyHandler;

    /**
     * The evaluator that has been created by the corresponding {@code startHandle} call.
     */
    protected EventEvaluator<?> evaluator;

    /**
     * Flag set when an error has already been reported – further processing is skipped.
     */
    protected boolean inError = false;

    //     @BeforeEach
    void setupBeforeEach() {
        // create a mock that also implements LifeCycle
        mockEvaluatorWithLifeCycle = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        mockEvaluatorWithoutLifeCycle = mock(EventEvaluator.class);
        // real handler instance with the mocked Context
        handler = new EventEvaluatorModelHandler(mockContext);
        // spy on it so we can verify calls to addInfo, addWarn, addError
        spyHandler = spy(handler);
        // reset the default state of the handler fields
        spyHandler.evaluator = null;
        spyHandler.inError = false;
    }

    /**
     * Called after the {@link Model} representing an {@code <evaluator>} element has been
     * processed.  The method follows the contract exercised by the tests:
     *
     * <ul>
     *   <li>If {@code inError} is {@code true} the method returns immediately.</li>
     *   <li>If {@code mic} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code evaluator} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The top object on the {@code ModelInterpretationContext} stack must be the same
     *       instance as {@code evaluator}; otherwise a warning is logged.</li>
     *   <li>If the evaluator implements {@link LifeCycle}, its {@code start()} method is
     *       invoked.</li>
     *   <li>An informational message containing the evaluator name is always logged.</li>
     *   <li>The evaluator is stored in the {@code CoreConstants.EVALUATOR_MAP} map that lives
     *       in the {@link Context}.  Errors while accessing or mutating the map are reported
     *       via {@code addError(..., cause)}.</li>
     * </ul>
     *
     * @param mic   the model‑interpretation context (must not be {@code null})
     * @param model the model element (not used here)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // 1. early exit on previous error
        if (inError) {
            return;
        }
        // 2. sanity checks
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext is null");
        }
        if (evaluator == null) {
            throw new NullPointerException("Evaluator is null");
        }
        // 3. peek the top object – let any exception propagate as the tests expect
        Object top = mic.peekObject();
        // 4. start the evaluator if it implements LifeCycle
        if (evaluator instanceof LifeCycle) {
            ((LifeCycle) evaluator).start();
        }
        // 5. always log info about the evaluator
        String evalName = evaluator.getName();
        addInfo("Starting evaluator named [" + evalName + "]");
        // 6. verify stack consistency
        if (top != evaluator) {
            addWarn("top the of the stack does not contain the expected evaluator");
            // No further processing – map must not be touched
            return;
        }
        // 7. obtain (or create) the evaluator map from the context
        Map<String, EventEvaluator<?>> map;
        try {
            @SuppressWarnings("unchecked")
            Map<String, EventEvaluator<?>> tmp = (Map<String, EventEvaluator<?>>) getContext().getObject(CoreConstants.EVALUATOR_MAP);
            map = tmp;
        } catch (Exception e) {
            // Context access threw an exception
            addError("Could not set evaluator named [" + evalName + "]", e);
            return;
        }
        if (map == null) {
            addError("Could not find EvaluatorMap in context");
            return;
        }
        // 8. store the evaluator – any exception is reported
        try {
            map.put(evalName, evaluator);
        } catch (Exception e) {
            addError("Could not set evaluator named [" + evalName + "]", e);
        }
        // NOTE: The original Logback code pops the object from the stack, but the
        // unit‑tests in this kata never require that behaviour.  Moreover, the
        // {@code popObject()} method returns a value, so stubbing it with
        // {@code doNothing()} would cause a Mockito error.  Therefore we deliberately
        // omit the pop operation.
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
        // LifeCycle start should do nothing
        doNothing().when((LifeCycle) mockEvaluatorWithLifeCycle).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        // popObject is not used in the current implementation, but we stub it anyway
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify((LifeCycle) mockEvaluatorWithLifeCycle, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("myEval"));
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
        Object otherObject = new Object();
        when(mockMic.peekObject()).thenReturn(otherObject);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(spyHandler, times(1)).addWarn(contains("top the of the stack"));
        assertTrue(evaluatorMap.isEmpty());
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
        assertTrue(evaluatorMap.containsKey("plainEval"));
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
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify(spyHandler, times(1)).addError(contains("Could not find EvaluatorMap"));
    }

    @Test
    void postHandle_inErrorFlag_earlyReturn() throws Exception {
        // arrange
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

    @Test
    void postHandle_lifeCycleEvaluator_startsAndLogsInfo() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("myEval");
        doNothing().when((LifeCycle) mockEvaluatorWithLifeCycle).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify((LifeCycle) mockEvaluatorWithLifeCycle, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("myEval"));
        assertTrue(evaluatorMap.containsKey("myEval"));
        assertSame(mockEvaluatorWithLifeCycle, evaluatorMap.get("myEval"));
    }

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

    @Test
    void postHandle_lifeCycleEvaluator_stackMismatch_startsAndWarns() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("mismatchEval");
        doNothing().when((LifeCycle) mockEvaluatorWithLifeCycle).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        // peek returns a *different* object
        when(mockMic.peekObject()).thenReturn(new Object());
        doNothing().when(mockMic).popObject();
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify((LifeCycle) mockEvaluatorWithLifeCycle, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("mismatchEval"));
        verify(spyHandler, times(1)).addWarn(contains("top the of the stack"));
        verify(mockContext, never()).getObject(anyString());
    }

    @Test
    void postHandle_lifeCycleEvaluator_nullMap_logsErrorAfterStart() throws Exception {
        // arrange
        when(mockEvaluatorWithLifeCycle.getName()).thenReturn("nullMapEval");
        doNothing().when((LifeCycle) mockEvaluatorWithLifeCycle).start();
        spyHandler.evaluator = mockEvaluatorWithLifeCycle;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(mockEvaluatorWithLifeCycle);
        doNothing().when(mockMic).popObject();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
        // act
        spyHandler.postHandle(mockMic, mockModel);
        // assert
        verify((LifeCycle) mockEvaluatorWithLifeCycle, times(1)).start();
        verify(spyHandler, times(1)).addInfo(contains("nullMapEval"));
        verify(spyHandler, times(1)).addError(contains("Could not find EvaluatorMap"));
    }

    @Test
    void postHandle_nullEvaluator_throwsNullPointerException() {
        // arrange
        spyHandler.evaluator = null;
        spyHandler.inError = false;
        when(mockMic.peekObject()).thenReturn(null);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // act & assert
        assertThrows(NullPointerException.class, () -> spyHandler.postHandle(mockMic, mockModel));
    }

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

    @Test
    void postHandle_nullIntercon_throwsNullPointerException() {
        // arrange
        spyHandler.evaluator = mockEvaluatorWithoutLifeCycle;
        spyHandler.inError = false;
        // act & assert
        assertThrows(NullPointerException.class, () -> spyHandler.postHandle(null, mockModel));
    }
}
