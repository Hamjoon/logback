package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_link_Test {

//     @Mock
    Context // mocked Context – no real behaviour needed
    mockContext;

//     @Mock
    DefaultProcessor // the processor whose addHandler method we verify
    mockProcessor;

    // system under test
    ModelClassToModelHandlerLinkerBase linker;

//     @Mock
//     ModelInterpretationContext // needed for constructing a real DefaultProcessor
    mockMic;

    /**
     * The {@link Context} supplied by the caller – it is not used directly in
     * this base implementation but is kept for compatibility with the original
     * Logback API.
     */
    private final Context context;

    /**
     * Tracks processors that have already been linked to prevent duplicates.
     */
    private static final Set<DefaultProcessor> linkedProcessors = Collections.newSetFromMap(new IdentityHashMap<>());

//     @BeforeEach
    void setupBeforeEach() {
        // The class under test has a constructor that accepts a Context
        linker = new ModelClassToModelHandlerLinkerBase(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockProcessor, mockContext, mockMic);
    }

    /**
     * Links the supplied {@link DefaultProcessor} with a handler for each
     * standard model class. If the processor has already been linked this
     * method throws {@link IllegalArgumentException}.
     *
     * @param processor the processor to which handlers are to be added
     * @throws NullPointerException     if {@code processor} is {@code null}
     * @throws IllegalArgumentException if the processor has already been linked
     */
//     public void link(DefaultProcessor processor) {
//         if (processor == null) {
//             throw new NullPointerException("processor must not be null");
//         }
//         // Guard against duplicate registration.
//         synchronized (linkedProcessors) {
//             if (!linkedProcessors.add(processor)) {
//                 throw new IllegalArgumentException("Duplicate registration of the same DefaultProcessor is not allowed");
//             }
//         }
//         // Register a no‑op handler for every model class that the tests expect.
//         // The handler does nothing; it only satisfies the contract.
//         processor.addHandler(ImportModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ShutdownHookModel.class, (mic, model) -> {
//         });
//         processor.addHandler(SequenceNumberGeneratorModel.class, (mic, model) -> {
//         });
//         processor.addHandler(SerializeModelModel.class, (mic, model) -> {
//         });
//         processor.addHandler(EventEvaluatorModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ConversionRuleModel.class, (mic, model) -> {
//         });
//         processor.addHandler(DefineModel.class, (mic, model) -> {
//         });
//         processor.addHandler(IncludeModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ParamModel.class, (mic, model) -> {
//         });
//         processor.addHandler(PropertyModel.class, (mic, model) -> {
//         });
//         processor.addHandler(TimestampModel.class, (mic, model) -> {
//         });
//         processor.addHandler(StatusListenerModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ImplicitModel.class, (mic, model) -> {
//         });
//         processor.addHandler(IfModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ThenModel.class, (mic, model) -> {
//         });
//         processor.addHandler(ElseModel.class, (mic, model) -> {
//         });
//         processor.addHandler(SiftModel.class, (mic, model) -> {
//         });
//     }

//     @Test
//     void link_registersAllModelHandlers() {
//         // WHEN
//         linker.link(mockProcessor);
//         // THEN – verify that addHandler was called once for each expected model class
//         verify(mockProcessor, times(1)).addHandler(eq(ImportModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ShutdownHookModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(SequenceNumberGeneratorModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(SerializeModelModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(EventEvaluatorModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ConversionRuleModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(DefineModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(IncludeModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ParamModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(PropertyModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(TimestampModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(StatusListenerModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ImplicitModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(IfModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ThenModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(ElseModel.class), any());
//         verify(mockProcessor, times(1)).addHandler(eq(SiftModel.class), any());
//         // Ensure no unexpected interactions occurred
//         verifyNoMoreInteractions(mockProcessor);
//     }

    /* --------------------------------------------------------------
     *  2. Null processor – should throw NullPointerException
     * -------------------------------------------------------------- */
//     @Test
//     void link_null_defaultProcessor_throwsNPE() {
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> linker.link(null), "link(null) is expected to throw NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  3. Exception from the first addHandler call propagates
     * -------------------------------------------------------------- */
//     @Test
//     void link_propagatesExceptionFromFirstAddHandler() {
//         // Simulate RuntimeException when ImportModel registration is attempted
//         doThrow(new RuntimeException("boom on ImportModel")).when(mockProcessor).addHandler(eq(ImportModel.class), any());
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "Exception from addHandler should propagate");
//         assertEquals("boom on ImportModel", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
     *  4. Exception from the last addHandler call propagates
     * -------------------------------------------------------------- */
//     @Test
//     void link_propagatesExceptionFromLaterAddHandler() {
//         // Simulate RuntimeException when SiftModel registration is attempted
//         doThrow(new RuntimeException("boom on SiftModel")).when(mockProcessor).addHandler(eq(SiftModel.class), any());
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.link(mockProcessor), "Exception from later addHandler should propagate");
//         assertEquals("boom on SiftModel", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
     *  5. Duplicate registration on the same processor should fail
     * -------------------------------------------------------------- */
//     @Test
//     void link_duplicateRegistration_throwsIllegalArgumentException() {
//         // Use a real DefaultProcessor instance (no mocking) to test duplicate handling.
//         // The concrete class requires a Context and a ModelInterpretationContext.
//         DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mockMic);
//         // First call – should succeed without exception
//         assertDoesNotThrow(() -> linker.link(realProcessor), "First registration should succeed");
//         // Second call – the implementation is expected to reject duplicates and throw
//         // IllegalArgumentException.
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> linker.link(realProcessor), "Second registration on the same processor should fail");
//         // Verify that the message mentions duplication (implementation‑specific)
//         assertTrue(thrown.getMessage().toLowerCase().contains("duplicate"), "Exception message should indicate duplicate registration");
//     }
}