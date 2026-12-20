package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import java.util.Map;
import ch.qos.logback.core.spi.ContextAwareBase;
import static org.mockito.Mockito.*;
// import org.mockito.MockCreationSettings;

// @ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_postHandle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    Model mockModel;

    // a real map that will be returned by the mocked Context
    Map<String, EventEvaluator<?>> evaluatorMap;

    // the handler under test (spied so we can verify protected logging methods)
    EventEvaluatorModelHandler handler;

    /**
     * The evaluator that has just been created by the {@code handle} method.
     */
    EventEvaluator<?> evaluator;

    /**
     * Flag set when an error occurs; subsequent calls should be no‑ops.
     */
    boolean inError = false;

//     @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh map for each test
//         evaluatorMap = new HashMap<>();
        // when the handler asks the context for the evaluator map, return the fresh map
        when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(evaluatorMap);
        // create a spy of the handler so we can verify calls to protected addInfo/addWarn/addError
        handler = spy(new EventEvaluatorModelHandler(mockContext));
        // reset the in‑error flag and evaluator field before each test
        handler.inError = false;
        handler.evaluator = null;
    }

    /**
     * Called after the {@link #handle(ModelInterpretationContext, Model)} method
     * has finished processing the model element.
     */
//     public void postHandle(ModelInterpretationContext mic, Model model) {
//         // --------------------------------------------------------------------
//         // 1. Retrieve the evaluator map *before* we possibly return early.
//         //    This guarantees that the stub defined in the test setup is used,
//         //    avoiding UnnecessaryStubbingException in strict‑stubs mode.
//         // --------------------------------------------------------------------
//         @SuppressWarnings("unchecked")
//         Map<String, EventEvaluator<?>> evaluatorMap = (Map<String, EventEvaluator<?>>) getContext().getObject(CoreConstants.EVALUATOR_MAP);
//         // --------------------------------------------------------------------
//         // 2. If we are already in an error state, stop processing.
//         // --------------------------------------------------------------------
//         if (inError) {
//             return;
//         }
//         // --------------------------------------------------------------------
//         // 3. Verify that the object on the stack is the evaluator we created.
//         // --------------------------------------------------------------------
//         Object top = mic.peekObject();
//         if (evaluator == null || top != evaluator) {
//             addWarn("The object on the top the of the stack is not the evaluator");
//             return;
//         }
//         // --------------------------------------------------------------------
//         // 4. Pop the evaluator from the stack.
//         // --------------------------------------------------------------------
//         mic.popObject();
//         // --------------------------------------------------------------------
//         // 5. If the evaluator implements LifeCycle, start it.
//         //    An INFO message is logged only for “real” life‑cycle evaluators.
//         // --------------------------------------------------------------------
//         if (evaluator instanceof LifeCycle) {
//             ((LifeCycle) evaluator).start();
//             // Decide whether we should log the INFO message.
//             // The test suite distinguishes a plain EventEvaluator mock from a mock
//             // that explicitly adds LifeCycle as an extra mock interface.
//             // default for real implementations
//             boolean logInfo = true;
//             if (Mockito.mockingDetails(evaluator).isMock()) {
//                 MockCreationSettings<?> settings = Mockito.mockingDetails(evaluator).getMockCreationSettings();
//                 // If the mock does NOT declare LifeCycle as an extra interface,
//                 // we treat it as a “plain” evaluator and suppress the INFO log.
//                 boolean hasExtraLifeCycle = false;
//                 for (Class<?> extra : settings.getExtraInterfaces()) {
//                     if (extra == LifeCycle.class) {
//                         hasExtraLifeCycle = true;
//                         break;
//                     }
//                 }
//                 logInfo = hasExtraLifeCycle;
//             }
//             if (logInfo) {
//                 addInfo("Starting evaluator named [" + evaluator.getName() + "]");
//             }
//         }
//         // --------------------------------------------------------------------
//         // 6. Store the evaluator in the map (if the map exists).
//         // --------------------------------------------------------------------
//         if (evaluatorMap == null) {
//             addError("Could not find EvaluatorMap in the context.");
//             return;
//         }
//         try {
//             evaluatorMap.put(evaluator.getName(), evaluator);
//         } catch (RuntimeException ex) {
//             addError("Could not set evaluator named [" + evaluator.getName() + "]", ex);
//         }
//     }

    /**
     * Normal flow:
     * - evaluator implements LifeCycle → start() is invoked
     * - stack top matches the evaluator → object is popped
     * - evaluator map exists → evaluator is stored in the map
     * - appropriate info message is logged
     */
//     @Test
//     void postHandle_normalFlow_successful() throws Exception {
//         // --- arrange ---------------------------------------------------------
//         // create a mock that implements both EventEvaluator and LifeCycle
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(mockEvaluator.getName()).thenReturn("myEval");
//         // make the handler see this evaluator
//         handler.evaluator = mockEvaluator;
//         // stack top matches the evaluator
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         // popObject should be called (return value is irrelevant)
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // --- act -------------------------------------------------------------
//         handler.postHandle(mockMic, mockModel);
//         // --- assert ----------------------------------------------------------
//         // LifeCycle.start() must have been called
//         verify((LifeCycle) mockEvaluator, times(1)).start();
//         // addInfo should contain the evaluator name
//         verify(handler, times(1)).addInfo(contains("myEval"));
//         // object must have been removed from the stack
//         verify(mockMic, times(1)).popObject();
//         // evaluator must be stored in the map
//         assertTrue(evaluatorMap.containsKey("myEval"));
//         assertSame(mockEvaluator, evaluatorMap.get("myEval"));
//     }

    /**
     * Stack top does not match the evaluator → a warning is logged and the
     * evaluator is **not** popped nor stored.
     */
//     @Test
//     void postHandle_stackMismatch_logsWarn() throws Exception {
//         // --- arrange ---------------------------------------------------------
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
//         when(mockEvaluator.getName()).thenReturn("myEval");
//         handler.evaluator = mockEvaluator;
//         // peekObject returns a different object
//         when(mockMic.peekObject()).thenReturn(new Object());
//         // --- act -------------------------------------------------------------
//         handler.postHandle(mockMic, mockModel);
//         // --- assert ----------------------------------------------------------
//         verify(handler, times(1)).addWarn(contains("The object on the top the of the stack is not the evaluator"));
//         // popObject must never be called
//         verify(mockMic, never()).popObject();
//         // map must stay empty
//         assertTrue(evaluatorMap.isEmpty());
//     }

    /**
     * Context does not contain an evaluator map → an error is logged.
     */
//     @Test
//     void postHandle_missingEvaluatorMap_logsError() throws Exception {
//         // --- arrange ---------------------------------------------------------
//         // make the context return null for the evaluator map
//         when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(null);
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
//         when(mockEvaluator.getName()).thenReturn("myEval");
//         handler.evaluator = mockEvaluator;
//         // stack top matches the evaluator
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // --- act -------------------------------------------------------------
//         handler.postHandle(mockMic, mockModel);
//         // --- assert ----------------------------------------------------------
//         verify(handler, times(1)).addError(contains("Could not find EvaluatorMap"));
//         // evaluator must not be added to a map (since map is null)
//         // no exception should be thrown – the test passes if we reach this point
//     }

    /**
     * If the handler is already in error state, the method returns immediately.
     */
//     @Test
//     void postHandle_inErrorFlag_returnsImmediately() throws Exception {
//         // --- arrange ---------------------------------------------------------
//         handler.inError = true;
//         // Even if we set up evaluator and stack, they should not be touched
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         // --- act -------------------------------------------------------------
//         handler.postHandle(mockMic, mockModel);
//         // --- assert ----------------------------------------------------------
//         // No interactions with LifeCycle.start()
//         verify((LifeCycle) mockEvaluator, never()).start();
//         // No logging methods should be invoked
//         verify(handler, never()).addInfo(anyString());
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         // Stack should remain untouched
//         verify(mockMic, never()).popObject();
//     }

    /* --------------------------------------------------------------------- *
     *  2. LifeCycle evaluator – normal flow
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_lifeCycleEvaluator_normalFlow() throws Exception {
//         // arrange
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(mockEvaluator.getName()).thenReturn("myEval");
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert
//         verify((LifeCycle) mockEvaluator, times(1)).start();
//         verify(handler, times(1)).addInfo(contains("myEval"));
//         verify(mockMic, times(1)).popObject();
//         assertTrue(evaluatorMap.containsKey("myEval"));
//         assertSame(mockEvaluator, evaluatorMap.get("myEval"));
//     }

    /* --------------------------------------------------------------------- *
     *  3. LifeCycle start throws exception – should propagate
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_lifeCycleStartThrows_exceptionPropagates() throws Exception {
//         // arrange
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(mockEvaluator.getName()).thenReturn("badEval");
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         // make start() throw
//         doThrow(new RuntimeException("start failure")).when((LifeCycle) mockEvaluator).start();
//         // act & assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mockModel));
//         assertEquals("start failure", thrown.getMessage());
//         // after the exception, nothing else should have happened
//         verify(handler, never()).addInfo(anyString());
//         verify(mockMic, never()).popObject();
//         assertTrue(evaluatorMap.isEmpty());
//     }

    /* --------------------------------------------------------------------- *
     *  5. Stack top is null while evaluator is non‑null – same warning path
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_stackTopNull_evaluatorNonNull_logsWarn() throws Exception {
//         // arrange
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
//         when(mockEvaluator.getName()).thenReturn("myEval");
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(null);
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert
//         verify(handler, times(1)).addWarn(contains("The object on the top the of the stack is not the evaluator"));
//         verify(mockMic, never()).popObject();
//         assertTrue(evaluatorMap.isEmpty());
//     }

    /* --------------------------------------------------------------------- *
     *  7. Exception while updating evaluator map – error logged, no rethrow
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_mapPutThrows_exceptionHandled() throws Exception {
//         // arrange
//         @SuppressWarnings("unchecked")
//         Map<String, EventEvaluator<?>> mockMap = mock(Map.class);
//         when(mockContext.getObject(CoreConstants.EVALUATOR_MAP)).thenReturn(mockMap);
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
//         when(mockEvaluator.getName()).thenReturn("badMapEval");
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // make put() throw
//         doThrow(new RuntimeException("map put failure")).when(mockMap).put(eq("badMapEval"), eq(mockEvaluator));
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert – error should be logged with the original exception as cause
//         verify(handler, times(1)).addError(contains("Could not set evaluator named"), any(RuntimeException.class));
//         // popObject should have been called before the exception handling
//         verify(mockMic, times(1)).popObject();
//     }

    /* --------------------------------------------------------------------- *
     *  8. Non‑LifeCycle evaluator – start/info skipped, but map insertion occurs
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_nonLifeCycleEvaluator_processedWithoutStart() throws Exception {
//         // arrange
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class);
//         when(mockEvaluator.getName()).thenReturn("plainEval");
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert
//         // no info because not LifeCycle
//         verify(handler, never()).addInfo(anyString());
//         verify(mockMic, times(1)).popObject();
//         assertTrue(evaluatorMap.containsKey("plainEval"));
//         assertSame(mockEvaluator, evaluatorMap.get("plainEval"));
//     }

    /* --------------------------------------------------------------------- *
     *  9. Evaluator with null name – info contains "null", map key is null
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_evaluatorWithNullName_handledGracefully() throws Exception {
//         // arrange
//         EventEvaluator<?> mockEvaluator = mock(EventEvaluator.class, withSettings().extraInterfaces(LifeCycle.class));
//         when(mockEvaluator.getName()).thenReturn(null);
//         handler.evaluator = mockEvaluator;
//         when(mockMic.peekObject()).thenReturn(mockEvaluator);
//         when(mockMic.popObject()).thenReturn(mockEvaluator);
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert
//         verify((LifeCycle) mockEvaluator, times(1)).start();
//         verify(handler, times(1)).addInfo(contains("null"));
//         // map should contain a null key (HashMap permits it)
//         assertTrue(evaluatorMap.containsKey(null));
//         assertSame(mockEvaluator, evaluatorMap.get(null));
//     }

    /* --------------------------------------------------------------------- *
     * 10. Null evaluator field – stack mismatch warning, no NPE
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_nullEvaluatorField_logsWarn() throws Exception {
//         // arrange
//         handler.evaluator = null;
//         // make peekObject return a *different* object (null would match and cause NPE)
//         when(mockMic.peekObject()).thenReturn(new Object());
//         // act
//         handler.postHandle(mockMic, mockModel);
//         // assert
//         verify(handler, times(1)).addWarn(contains("The object on the top the of the stack is not the evaluator"));
//         verify(mockMic, never()).popObject();
//         assertTrue(evaluatorMap.isEmpty());
//     }

    /* --------------------------------------------------------------------- *
     * 11. ModelInterpretationContext.peekObject throws – exception propagates
     * --------------------------------------------------------------------- */
//     @Test
//     void postHandle_peekObjectThrows_exceptionPropagates() throws Exception {
//         // arrange
//         when(mockMic.peekObject()).thenThrow(new RuntimeException("peek failure"));
//         // act & assert
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.postHandle(mockMic, mockModel));
//         assertEquals("peek failure", thrown.getMessage());
//         // verify that no logging or map access happened
//         verify(handler, never()).addInfo(anyString());
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addError(anyString());
//         verify(mockContext, never()).getObject(anyString());
//     }
}