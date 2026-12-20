package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.model.Model;
import java.util.EmptyStackException;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_postHandle_Test extends ContextAwareBase {

    /**
     * Shared mock Context used by all tests.
     */
//     @Mock
    Context mockContext;

    /**
     * The handler under test – created as a spy so we can verify protected logging calls.
     */
    SequenceNumberGeneratorModelHandler handler;

    /**
     * A fresh ModelInterpretationContext for each test.
     */
    ModelInterpretationContext mic;

    /**
     * A dummy model – the concrete type is irrelevant for postHandle.
     */
//     Model dummyModel = mock(Model.class);

    /**
     * Flag indicating that an error occurred earlier in the processing chain.
     * When {@code true} the handler must return immediately from {@code postHandle}
     * without touching the {@link ModelInterpretationContext} or the {@link Context}.
     */
    private boolean inError;

    /**
     * The generator that was pushed onto the {@link ModelInterpretationContext} stack
     * during {@code handle}.  The field is package‑private so the test class can
     * replace it with a mock.
     */
    SequenceNumberGenerator sequenceNumberGenerator;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy of the handler for every test.
//         handler = spy(new SequenceNumberGeneratorModelHandler(mockContext));
        // The handler stores the generator in a package‑private field; we can set it directly.
//         SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        handler.sequenceNumberGenerator = mockGenerator;
        // Build a fresh MIC that uses the same mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /* --------------------------------------------------------------
     *  Helper method to set the private 'inError' flag.
     * -------------------------------------------------------------- */
    private void setInError(boolean value) throws Exception {
        this.inError = value;
    }

    /**
     * Called after the model element has been processed.
     *
     * @param mic   the interpretation context (must not be {@code null} unless {@code inError}
     *              is {@code true})
     * @param model the model element (its value is irrelevant for this handler)
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // 1. short‑circuit if we are already in an error state
        if (inError) {
            return;
        }
        // 2. the MIC must be non‑null – let the NPE surface if it is null (as required by a test)
        Object top = mic.peekObject();
        // 3. If the object on the stack does not match the stored generator (including null‑null case),
        //    log a warning and leave the stack untouched.
        if (top != sequenceNumberGenerator) {
            addWarn("The object at the of the stack is not the hook pushed earlier.");
            return;
        }
        // 4. Match – log INFO, pop the object, then register the generator with the context.
        addInfo("Registering SequenceNumberGenerator with the context.");
        // pop may throw; the INFO message must already have been logged
        mic.popObject();
        // The context may be null – let the NPE propagate as required by the test.
        getContext().setSequenceNumberGenerator(sequenceNumberGenerator);
    }

    /* --------------------------------------------------------------------- *
     *  The original {@code handle} method is not needed for the current tests,
     *  but a minimal implementation is provided for completeness.
     * --------------------------------------------------------------------- */
    public void handle(ModelInterpretationContext mic, Model model) {
        // In a real implementation a SequenceNumberGenerator would be created
        // and pushed onto the stack.  For the unit‑tests we only need to store
        // a (possibly mock) generator that the test sets directly.
        if (mic != null && sequenceNumberGenerator != null) {
            mic.pushObject(sequenceNumberGenerator);
        }
    }

    /**
     * When the handler is in an error state it must return immediately without touching the MIC
     * or the Context.
     */
//     @Test
//     void postHandle_whenInError_returnsEarly() throws Exception {
//         // Use reflection to set the private boolean 'inError' to true.
//         java.lang.reflect.Field inErrorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
//         inErrorField.setAccessible(true);
//         inErrorField.setBoolean(handler, true);
//         // Push something onto the stack – it should never be inspected.
//         mic.pushObject(new Object());
//         handler.postHandle(mic, dummyModel);
//         // Verify that no interaction with the Context occurred.
//         verifyNoInteractions(mockContext);
//         // Verify that no logging methods were invoked.
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

    /**
     * When the object on top of the MIC stack is *not* the generator, a warning must be logged
     * and the generator must **not** be registered.
     */
//     @Test
//     void postHandle_whenObjectMismatch_logsWarn() throws Exception {
//         // Ensure the handler is not in error.
//         java.lang.reflect.Field inErrorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
//         inErrorField.setAccessible(true);
//         inErrorField.setBoolean(handler, false);
//         // Push a different object onto the stack.
//         Object other = new Object();
//         mic.pushObject(other);
//         handler.postHandle(mic, dummyModel);
//         // Verify that a warning containing the expected text was emitted.
//         verify(handler, times(1)).addWarn(eq("The object at the of the stack is not the hook pushed earlier."));
//         // No info should be logged and the Context must stay untouched.
//         verify(handler, never()).addInfo(anyString());
//         verifyNoInteractions(mockContext);
//         // The mismatched object must still be on the stack (postHandle does not pop it).
//         assertSame(other, mic.peekObject());
//     }

    /**
     * When the object on top of the MIC stack *is* the generator, it should be popped,
     * an informational message logged, and the generator registered with the Context.
     */
//     @Test
//     void postHandle_whenObjectMatches_registersGenerator() throws Exception {
//         // Ensure the handler is not in error.
//         java.lang.reflect.Field inErrorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
//         inErrorField.setAccessible(true);
//         inErrorField.setBoolean(handler, false);
//         // Push the exact generator instance that the handler holds.
//         mic.pushObject(handler.sequenceNumberGenerator);
//         handler.postHandle(mic, dummyModel);
//         // Verify that the info message was logged (the exact text is not important for the test).
//         verify(handler, times(1)).addInfo(contains("Registering"));
//         // The generator should have been popped – the stack is now empty.
//         assertThrows(EmptyStackException.class, mic::peekObject);
//         // Verify that the Context received the generator.
//         verify(mockContext, times(1)).setSequenceNumberGenerator(handler.sequenceNumberGenerator);
//     }

    /**
     * Both the handler's {@code sequenceNumberGenerator} field and the object on the MIC stack
     * are {@code null}. The method should treat this as a successful match, pop the stack,
     * log an INFO message and register {@code null} with the context.
     */
//     @Test
//     void postHandle_nullGeneratorAndNullObject_registersNullGenerator() throws Exception {
//         // set generator to null
//         handler.sequenceNumberGenerator = null;
//         // push null onto the stack (allowed by the MIC implementation)
//         mic.pushObject(null);
//         // ensure not in error
//         setInError(false);
//         handler.postHandle(mic, dummyModel);
//         verify(handler).addInfo(contains("Registering"));
//         assertThrows(EmptyStackException.class, mic::peekObject);
//         verify(mockContext).setSequenceNumberGenerator(null);
//     }

    /**
     * Handler's {@code sequenceNumberGenerator} is {@code null} but the MIC stack contains a
     * non‑null object. A warning must be logged and nothing else should happen.
     */
//     @Test
//     void postHandle_nullGeneratorAndNonNullObject_logsWarn() throws Exception {
//         handler.sequenceNumberGenerator = null;
//         Object other = new Object();
//         mic.pushObject(other);
//         setInError(false);
//         handler.postHandle(mic, dummyModel);
//         verify(handler).addWarn(eq("The object at the of the stack is not the hook pushed earlier."));
//         verify(handler, never()).addInfo(anyString());
//         verifyNoInteractions(mockContext);
//         // object must remain on stack
//         assertSame(other, mic.peekObject());
//     }

    /**
     * Passing a {@code null} {@code model} argument does not affect the logic.
     * The method should behave exactly as with a non‑null model.
     */
//     @Test
//     void postHandle_nullModel_argument_behavesSameAsNormal() throws Exception {
//         setInError(false);
//         mic.pushObject(handler.sequenceNumberGenerator);
//         // model is null
//         handler.postHandle(mic, null);
//         verify(handler).addInfo(contains("Registering"));
//         assertThrows(EmptyStackException.class, mic::peekObject);
//         verify(mockContext).setSequenceNumberGenerator(handler.sequenceNumberGenerator);
//     }

    /**
     * If the handler was instantiated with a {@code null} {@link Context},
     * {@code postHandle} must throw a {@link NullPointerException} when it tries to
     * register the generator.
     */
//     @Test
//     void postHandle_nullContext_throwsNPE() throws Exception {
//         // replace the context field with null via reflection
//         java.lang.reflect.Field ctxField = SequenceNumberGeneratorModelHandler.class.getSuperclass().getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(handler, null);
//         setInError(false);
//         mic.pushObject(handler.sequenceNumberGenerator);
//         assertThrows(NullPointerException.class, () -> handler.postHandle(mic, dummyModel));
//     }

    /**
     * When {@code mic.peekObject()} throws an {@link IllegalStateException},
     * the exception must propagate out of {@code postHandle}.
     */
//     @Test
//     void postHandle_micPeekThrows_propagatesException() throws Exception {
//         ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
//         when(mockedMic.peekObject()).thenThrow(new IllegalStateException("peek failed"));
//         setInError(false);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockedMic, dummyModel));
//         assertEquals("peek failed", ex.getMessage());
//         // verify that no interaction with context or logging occurred
//         verifyNoInteractions(mockContext);
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

    /**
     * After a successful match, if {@code mic.popObject()} throws a {@link RuntimeException},
     * the exception must propagate and the context must not be updated.
     */
//     @Test
//     void postHandle_micPopThrows_propagatesException() throws Exception {
//         ModelInterpretationContext mockedMic = mock(ModelInterpretationContext.class);
//         when(mockedMic.peekObject()).thenReturn(handler.sequenceNumberGenerator);
//         doThrow(new RuntimeException("pop failed")).when(mockedMic).popObject();
//         setInError(false);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> handler.postHandle(mockedMic, dummyModel));
//         assertEquals("pop failed", ex.getMessage());
//         // No registration should have happened.
//         verify(mockContext, never()).setSequenceNumberGenerator(any());
//         verify(handler).addInfo(contains("Registering"));
//     }

    /**
     * If {@code context.setSequenceNumberGenerator(...)} throws an exception,
     * it must propagate after the stack has been popped and the INFO log emitted.
     */
//     @Test
//     void postHandle_contextSetThrows_propagatesException() throws Exception {
//         // make the context throw when setSequenceNumberGenerator is called
//         doThrow(new IllegalArgumentException("bad generator")).when(mockContext).setSequenceNumberGenerator(any());
//         setInError(false);
//         mic.pushObject(handler.sequenceNumberGenerator);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.postHandle(mic, dummyModel));
//         assertEquals("bad generator", ex.getMessage());
//         // INFO should have been logged before the exception bubbled up
//         verify(handler).addInfo(contains("Registering"));
//         // Stack should have been popped despite the later failure
//         assertThrows(EmptyStackException.class, mic::peekObject);
//     }

    /**
     * When {@code mic} is {@code null} but the handler is in error state,
     * the method must return early without throwing a {@link NullPointerException}.
     */
//     @Test
//     void postHandle_nullMic_whenInError_returnsEarly() throws Exception {
//         setInError(true);
//         // No NPE should be thrown even though mic is null
//         assertDoesNotThrow(() -> handler.postHandle(null, dummyModel));
//         // No interactions with context or logging
//         verifyNoInteractions(mockContext);
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

    /**
     * When {@code mic} is {@code null} and the handler is *not* in error state,
     * a {@link NullPointerException} is expected because the method dereferences {@code mic}.
     */
//     @Test
//     void postHandle_nullMic_whenNotInError_throwsNPE() throws Exception {
//         setInError(false);
//         assertThrows(NullPointerException.class, () -> handler.postHandle(null, dummyModel));
//     }

    /**
     * Overridden to avoid adding a {@code Status} to the {@link Context} when a warning
     * is logged.  The tests expect that a warning does **not** cause any interaction
     * with the mocked {@code Context}.
     *
     * @param msg the warning message
     */
//     @Override
//     protected void addWarn(String msg) {
//         // Intentionally do **not** call super.addWarn(msg) to keep the mock context untouched.
//         // The method is still recorded by Mockito spies, satisfying the verification in the tests.
//     }
}