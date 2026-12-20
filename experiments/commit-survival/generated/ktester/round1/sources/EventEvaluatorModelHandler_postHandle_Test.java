package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_postHandle_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    Model mockModel;

    // the handler under test – we will spy it so that we can verify protected logging calls
    EventEvaluatorModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test and spy it
        handler = spy(new EventEvaluatorModelHandler(mockContext));
    }

    /**
     * Verify that when the evaluator implements {@link LifeCycle} it is started,
     * an info message is logged and the evaluator is stored in the evaluator map
     * held by the {@link Context}.
     */
    @Test
    void testPostHandleStartsLifeCycleAndRegistersEvaluator() throws Exception {
        // ----- given ---------------------------------------------------------
        // Create a mock evaluator that also implements LifeCycle
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("myEvaluator");
        // inject the evaluator into the handler (package‑private field)
        handler.evaluator = mockEvaluator;
        // the stack top must be the same evaluator instance
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        // popObject is a void method – just let it do nothing
        doNothing().when(mockMic).popObject();
        // prepare the evaluator map that the context will return
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // ----- when ----------------------------------------------------------
        handler.postHandle(mockMic, mockModel);
        // ----- then ----------------------------------------------------------
        // LifeCycle.start() should have been invoked
        verify((LifeCycle) mockEvaluator, times(1)).start();
        // an info message should have been logged (protected method in superclass)
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [myEvaluator]"));
        // the evaluator map must now contain the evaluator under its name
        assertTrue(evaluatorMap.containsKey("myEvaluator"));
        assertSame(mockEvaluator, evaluatorMap.get("myEvaluator"));
    }

    /**
     * Verify that when the object on top of the stack is *not* the evaluator,
     * a warning is logged and the evaluator is **not** registered.
     */
    @Test
    void testPostHandleWarnsWhenStackTopMismatch() throws Exception {
        // ----- given ---------------------------------------------------------
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
        when(mockEvaluator.getName()).thenReturn("evaluatorX");
        handler.evaluator = mockEvaluator;
        // Return a different object from the stack
        Object otherObject = new Object();
        when(mockMic.peekObject()).thenReturn(otherObject);
        // prepare a map – it should stay empty because the code path aborts before registration
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // ----- when ----------------------------------------------------------
        handler.postHandle(mockMic, mockModel);
        // ----- then ----------------------------------------------------------
        // a warning must be emitted
        verify(handler, times(1)).addWarn(contains("The object on the top the of the stack is not the evaluator"));
        // evaluator map must remain unchanged
        assertTrue(evaluatorMap.isEmpty());
    }

    /**
     * Verify that when the handler is in error state (`inError == true`) the method
     * returns early and does nothing.
     */
    @Test
    void testPostHandleNoActionWhenInError() throws Exception {
        // ----- given ---------------------------------------------------------
        // simulate error state
        handler.inError = true;
        // Even if the evaluator and context are set up, they must not be touched
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // ----- when ----------------------------------------------------------
        handler.postHandle(mockMic, mockModel);
        // ----- then ----------------------------------------------------------
        // No interactions with LifeCycle, logging or map modifications should happen
        verifyNoInteractions(mockMic);
        verifyNoInteractions(mockEvaluator);
        verify(handler, never()).addInfo(anyString());
        verify(handler, never()).addWarn(anyString());
        verify(handler, never()).addError(anyString());
        assertTrue(evaluatorMap.isEmpty());
    }

    @Test
    void testPostHandleErrorWhenEvaluatorMapMissing() throws Exception {
        // evaluator on stack, LifeCycle present, but context returns null for map
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("missingMapEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
        handler.postHandle(mockMic, mockModel);
        // start and info should happen
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [missingMapEval]"));
        // error about missing map
        verify(handler, times(1)).addError(contains("Could not find EvaluatorMap"));
    }

    @Test
    void testPostHandleErrorWhenMapPutThrowsException() throws Exception {
        // map.put throws RuntimeException
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("badPutEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> badMap = mock(Map.class);
        doThrow(new UnsupportedOperationException("bad put")).when(badMap).put(anyString(), any());
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(badMap);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [badPutEval]"));
        verify(handler, times(1)).addError(contains("Could not set evaluator named [badPutEval]"), any(RuntimeException.class));
    }

    @Test
    void testPostHandleNoLifecycleStartWhenEvaluatorDoesNotImplementLifeCycle() throws Exception {
        // evaluator without LifeCycle
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
        when(mockEvaluator.getName()).thenReturn("plainEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        handler.postHandle(mockMic, mockModel);
        // No start/info about lifecycle
        verify(handler, never()).addInfo(anyString());
        verify(handler, never()).addWarn(anyString());
        verify(handler, never()).addError(anyString());
        // Still registered
        assertEquals(mockEvaluator, evaluatorMap.get("plainEval"));
    }

    @Test
    void testPostHandleHandlesNullEvaluatorGracefully() throws Exception {
        // evaluator field is null, stack top is a dummy object
        handler.evaluator = null;
        when(mockMic.peekObject()).thenReturn("dummyString");
        handler.postHandle(mockMic, mockModel);
        verify(handler, times(1)).addWarn(contains("The object on the top the of the stack is not the evaluator"));
        // No interaction with context map
        verify(mockContext, never()).getObject(anyString());
    }

    @Test
    void testPostHandleNullModelInterpretationContextThrowsNPE() {
        // Pass null as ModelInterpretationContext
        handler.evaluator = mock(EventEvaluator.class);
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel));
    }

    @Test
    void testPostHandlePopObjectThrowsExceptionPropagates() throws Exception {
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("popFailEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doThrow(new IllegalStateException("pop failed")).when(mockMic).popObject();
        // The exception should bubble out; no logging after the failure
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel));
        assertEquals("pop failed", ex.getMessage());
        // start should have been called before popObject
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [popFailEval]"));
    }

    @Test
    void testPostHandleNullContextCausesCaughtError() throws Exception {
        // Set handler's context to null using reflection (protected field)
        try {
            java.lang.reflect.Field ctxField = EventEvaluatorModelHandler.class.getSuperclass().getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(handler, null);
        } catch (Exception e) {
            fail(e);
        }
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("nullCtxEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        // Expect error logging due to NullPointerException inside try‑catch
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [nullCtxEval]"));
        verify(handler, times(1)).addError(contains("Could not set evaluator named [nullCtxEval]"), any(NullPointerException.class));
    }

    @Test
    void testPostHandleNullEvaluatorWithMatchingStackEntryLogsError() throws Exception {
        // evaluator field null, stack top also null (matching)
        handler.evaluator = null;
        when(mockMic.peekObject()).thenReturn(null);
        doNothing().when(mockMic).popObject();
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        handler.postHandle(mockMic, mockModel);
        // No info, but error about putting null evaluator
        verify(handler, times(1)).addError(contains("Could not set evaluator named [null]"), any(NullPointerException.class));
        // Map should remain empty
        assertTrue(evaluatorMap.isEmpty());
    }

    @Test
    void testPostHandleEvaluatorGetNameThrowsDuringInfoLogging() throws Exception {
        // getName throws RuntimeException; should propagate
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenThrow(new RuntimeException("name failure"));
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mockModel));
        assertEquals("name failure", ex.getMessage());
        // start should have been called before the exception
        verify((LifeCycle) mockEvaluator, times(1)).start();
        // No error logging because exception occurs before try‑catch
        verify(handler, never()).addError(anyString(), any());
    }

    @Test
    void testPostHandleEvaluatorStartThrowsExceptionPropagates() throws Exception {
        // start throws exception; should propagate
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        doThrow(new IllegalStateException("start failure")).when((LifeCycle) mockEvaluator).start();
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        // popObject will not be reached
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel));
        assertEquals("start failure", ex.getMessage());
        // No logging after start failure
        verify(handler, never()).addInfo(anyString());
        verify(handler, never()).addError(anyString(), any());
    }

    @Test
    void testPostHandleContextReturnsNonMapObjectCausesClassCastException() throws Exception {
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn("badCastEval");
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        // Context returns a String instead of a Map
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn("I am not a map");
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [badCastEval]"));
        verify(handler, times(1)).addError(contains("Could not set evaluator named [badCastEval]"), any(ClassCastException.class));
    }

    @Test
    void testPostHandleEvaluatorWithNullNameOnConcurrentHashMapLogsError() throws Exception {
        // Use ConcurrentHashMap (disallows null keys)
        EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
        when(mockEvaluator.getName()).thenReturn(null);
        handler.evaluator = mockEvaluator;
        when(mockMic.peekObject()).thenReturn(mockEvaluator);
        doNothing().when(mockMic).popObject();
        ConcurrentHashMap<String, EventEvaluator<?>> concurrentMap = new ConcurrentHashMap<>();
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(concurrentMap);
        handler.postHandle(mockMic, mockModel);
        verify((LifeCycle) mockEvaluator, times(1)).start();
        verify(handler, times(1)).addInfo(contains("Starting evaluator named [null]"));
        verify(handler, times(1)).addError(contains("Could not set evaluator named [null]"), any(NullPointerException.class));
        // Map remains empty because put failed
        assertTrue(concurrentMap.isEmpty());
    }
}
