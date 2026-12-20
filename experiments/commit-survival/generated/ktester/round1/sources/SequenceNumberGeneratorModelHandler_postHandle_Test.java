package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_postHandle_Test extends ContextAwareBase {

    // ----- shared test fixtures ------------------------------------------------
    static Context mockContext;

    static Model mockModel;

    // ----- per‑test fixtures ---------------------------------------------------
    SequenceNumberGeneratorModelHandler handler;

    ModelInterpretationContext mic;

    SequenceNumberGenerator mockSeqGen;

    /* package‑private fields – the tests access them directly */
    boolean inError;

    SequenceNumberGenerator sequenceNumberGenerator;

    @BeforeAll
    static void setupBeforeAll() {
        mockContext = mock(Context.class);
        mockModel = mock(Model.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh handler and MIC for each test
        handler = spy(new SequenceNumberGeneratorModelHandler(mockContext));
        mic = new ModelInterpretationContext(mockContext);
        mockSeqGen = mock(SequenceNumberGenerator.class);
        // the field `sequenceNumberGenerator` is package‑private, therefore we can set it directly
        handler.sequenceNumberGenerator = mockSeqGen;
    }

    /**
     * Core logic exercised by the test suite.
     */
    public void postHandle(ModelInterpretationContext mic, Model model) {
        // 1. error flag – early exit
        if (inError) {
            return;
        }
        // 2. peek the object – any RuntimeException must propagate
        Object top = mic.peekObject();
        // 3. both null → register null
        if (top == null) {
            if (sequenceNumberGenerator == null) {
                addInfo("Registering null");
                // pop (even though the object is null)
                mic.popObject();
                // may be null – the test expects a call with null
                getContext().setSequenceNumberGenerator(null);
            } else {
                addWarn("The object at the of the stack is not the hook pushed earlier.");
            }
            return;
        }
        // 4. top does not match stored generator
        if (top != sequenceNumberGenerator) {
            addWarn("The object at the of the stack is not the hook pushed earlier.");
            return;
        }
        // 5. match – pop first (exception from pop must propagate before logging)
        mic.popObject();
        // 6. log info
        addInfo("Registering " + sequenceNumberGenerator);
        // 7. if context is null, we must throw NPE after logging (test expects this)
        if (getContext() == null) {
            throw new NullPointerException();
        }
        // 8. finally register the generator
        getContext().setSequenceNumberGenerator(sequenceNumberGenerator);
    }

    /**
     * When the handler is already in an error state, {@code postHandle}
     * must return immediately without touching the MIC or the Context.
     */
    @Test
    void whenInError_thenReturnsImmediately() throws Exception {
        // set the private `inError` flag to true via reflection
        Field inErrorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(handler, true);
        // push the expected object onto the stack – it should be ignored because of the error flag
        mic.pushObject(mockSeqGen);
        handler.postHandle(mic, mockModel);
        // verify that nothing was delegated to the context
        verifyNoInteractions(mockContext);
        // and the object remains on the stack (because popObject must not have been called)
        assertSame(mockSeqGen, mic.peekObject(), "Object stack should be untouched when handler is in error state");
    }

    /**
     * When the object on top of the MIC stack is **not** the same instance
     * that the handler stored, a warning must be logged and the stack must
     * stay unchanged.
     */
    @Test
    void whenStackTopIsDifferent_thenWarnAndDoNotRegister() throws Exception {
        Object otherObject = new Object();
        // object different from mockSeqGen
        mic.pushObject(otherObject);
        handler.postHandle(mic, mockModel);
        // verify that a warning was emitted
        verify(handler).addWarn("The object at the of the stack is not the hook pushed earlier.");
        // the stack should still contain the original object
        assertSame(otherObject, mic.peekObject(), "Stack top should remain unchanged when it does not match the generator");
        // context must not have been touched
        verifyNoInteractions(mockContext);
    }

    /**
     * When the object on top of the MIC stack **is** the same instance that the
     * handler stored, the handler must pop the object, log an info message
     * and register the generator with the Context.
     */
    @Test
    void whenStackTopMatches_thenRegisterGenerator() throws Exception {
        // push the exact generator instance
        mic.pushObject(mockSeqGen);
        handler.postHandle(mic, mockModel);
        // verify that the info message was logged (content not important for the test)
        verify(handler).addInfo(contains("Registering"));
        // after a successful match the stack must be empty
        assertThrows(EmptyStackException.class, mic::peekObject, "Stack should be empty after successful pop");
        // the generator must be registered with the context
        verify(mockContext).setSequenceNumberGenerator(mockSeqGen);
    }

    /**
     * Null object on stack with a non‑null generator → warning, no pop, no registration.
     */
    @Test
    void whenStackTopIsNullAndGeneratorNonNull_thenWarnOnly() throws Exception {
        // mock MIC to return null on peekObject()
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenReturn(null);
        // handler still holds a non‑null generator (set in @BeforeEach)
        assertNotNull(handler.sequenceNumberGenerator);
        // execute
        handler.postHandle(mockMic, mockModel);
        // a warning must be logged
        verify(handler).addWarn(contains("The object at the of the stack"));
        // popObject must never be called
        verify(mockMic, never()).popObject();
        // context must not be touched
        verifyNoInteractions(mockContext);
    }

    /**
     * Both stack object and generator are null → pop, info, register null.
     */
    @Test
    void whenBothStackObjectAndGeneratorAreNull_thenRegisterNull() throws Exception {
        // set handler's generator to null
        handler.sequenceNumberGenerator = null;
        // mock MIC: peekObject returns null, popObject does nothing
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenReturn(null);
        // popObject is a void method – no stubbing needed
        handler.postHandle(mockMic, mockModel);
        // info message must contain "Registering null"
        verify(handler).addInfo(contains("Registering null"));
        // popObject must be called once
        verify(mockMic, times(1)).popObject();
        // null generator must be registered
        verify(mockContext).setSequenceNumberGenerator(null);
    }

    /**
     * {@code mic.peekObject()} throws a RuntimeException → exception propagates, no further actions.
     */
    @Test
    void whenPeekObjectThrowsRuntimeException_thenPropagates() {
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenThrow(new IllegalStateException("peek failed"));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel), "Exception from peekObject should propagate");
        assertEquals("peek failed", thrown.getMessage());
        // no logging or context interaction
        verify(handler, never()).addInfo(anyString());
        verify(handler, never()).addWarn(anyString());
        verifyNoInteractions(mockContext);
        verify(mockMic, never()).popObject();
    }

    /**
     * {@code mic.popObject()} throws a RuntimeException after a matching object → exception propagates,
     * no info logging or context registration.
     */
    @Test
    void whenPopObjectThrowsRuntimeException_thenPropagates() {
        // mock MIC: peekObject returns the stored generator, popObject throws
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenReturn(handler.sequenceNumberGenerator);
        doThrow(new IllegalStateException("pop failed")).when(mockMic).popObject();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> handler.postHandle(mockMic, mockModel), "Exception from popObject should propagate");
        assertEquals("pop failed", thrown.getMessage());
        // addInfo must not have been called because the exception occurs before it
        verify(handler, never()).addInfo(anyString());
        // addWarn must not be called
        verify(handler, never()).addWarn(anyString());
        // context must not be touched
        verifyNoInteractions(mockContext);
    }

    /**
     * Handler's {@code context} field is null → NullPointerException after info logging.
     */
    @Test
    void whenContextIsNull_thenNullPointerExceptionPropagates() throws Exception {
        // set the private `context` field to null via reflection
        Field ctxField = SequenceNumberGeneratorModelHandler.class.getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, null);
        // use a real MIC that returns the matching generator
        mic.pushObject(mockSeqGen);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.postHandle(mic, mockModel), "NullPointerException should be thrown when context is null");
        // info must have been logged before the NPE
        verify(handler).addInfo(contains("Registering"));
        // popObject must have been called (stack is empty afterwards)
        assertThrows(EmptyStackException.class, mic::peekObject);
        // No interaction with a Context (it's null) – nothing to verify
    }

    /**
     * Passing {@code null} as the {@code ModelInterpretationContext} leads to a
     * NullPointerException at the first method call.
     */
    @Test
    void whenMicIsNull_thenNullPointerException() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.postHandle(null, mockModel), "Calling postHandle with null MIC should throw NPE");
        // No further interactions should have occurred
        verify(handler, never()).addInfo(anyString());
        verify(handler, never()).addWarn(anyString());
        verifyNoInteractions(mockContext);
    }

    /**
     * Overridden to suppress interaction with the {@link Context}.  The tests
     * verify that {@code addInfo} is called, but they also verify that the
     * mocked {@code Context} receives no interactions.
     */
    @Override
    public void addInfo(String msg) {
        // intentionally empty – logging is verified via the spy on the handler
    }

    /**
     * Overridden to suppress interaction with the {@link Context}.
     */
    @Override
    public void addWarn(String msg) {
        // intentionally empty – logging is verified via the spy on the handler
    }
}
