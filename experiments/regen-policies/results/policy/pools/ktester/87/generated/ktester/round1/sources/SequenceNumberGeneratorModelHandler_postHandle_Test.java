package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_postHandle_Test {

    /**
     * Shared mock Context for all tests.
     */
    @Mock
    Context mockContext;

    /**
     * The handler under test.
     */
    SequenceNumberGeneratorModelHandler handler;

    /**
     * A dummy Model instance – the concrete type is irrelevant for the test.
     */
    @Mock
    Model dummyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test and expose the package‑private field.
        handler = new SequenceNumberGeneratorModelHandler(mockContext);
    }

    /**
     * Verifies the happy‑path: the object on the MIC stack is the same instance that
     * the handler stored, therefore the handler pops the object and registers the
     * SequenceNumberGenerator with the Context.
     */
    @Test
    void postHandle_registersGeneratorWhenStackTopMatches() throws Exception {
        // GIVEN
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // package‑private field – we can set it directly because the test resides in the same package
        handler.sequenceNumberGenerator = mockGenerator;
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // push the same generator onto the MIC stack
        mic.pushObject(mockGenerator);
        // WHEN
        handler.postHandle(mic, dummyModel);
        // THEN
        // the object should have been removed from the stack
        assertTrue(mic.objectStack.isEmpty(), "MIC stack must be empty after successful postHandle");
        // the context must receive the generator
        verify(mockContext).setSequenceNumberGenerator(mockGenerator);
    }

    /**
     * Verifies that when the object on the MIC stack is *not* the expected generator,
     * the handler logs a warning and does **not** modify the Context.
     */
    @Test
    void postHandle_warnsWhenStackTopDoesNotMatch() throws Exception {
        // GIVEN
        SequenceNumberGenerator expectedGenerator = mock(SequenceNumberGenerator.class);
        handler.sequenceNumberGenerator = expectedGenerator;
        // a different object on the stack
        Object otherObject = new Object();
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        mic.pushObject(otherObject);
        // spy the handler to capture the protected addWarn call
        SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
        // WHEN
        spyHandler.postHandle(mic, dummyModel);
        // THEN
        // the warning should have been issued
        verify(spyHandler).addWarn("The object at the of the stack is not the hook pushed earlier.");
        // the stack must remain unchanged (the mismatched object is still on top)
        assertEquals(otherObject, mic.peekObject());
        // the context must NOT be touched
        verify(mockContext, never()).setSequenceNumberGenerator(any());
    }

    /**
     * Verifies that when the handler is already in an error state, the method returns
     * immediately without interacting with the MIC or the Context.
     * <p>
     * The {@code inError} flag is private, therefore we use reflection only for
     * test‑setup purposes – this does not constitute invoking a private *method*.
     */
    @Test
    void postHandle_earlyReturnWhenInError() throws Exception {
        // GIVEN
        // put the handler into error mode via reflection
        java.lang.reflect.Field errorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(handler, true);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // push something just to ensure the method would have acted if not in error
        mic.pushObject(new Object());
        // WHEN
        handler.postHandle(mic, dummyModel);
        // THEN
        // No interaction with the context
        verifyNoInteractions(mockContext);
        // Stack must be untouched
        assertEquals(1, mic.objectStack.size());
    }

    /**
     * Verifies that a {@code null} {@link ModelInterpretationContext} causes a
     * {@link NullPointerException}. The method attempts to call {@code mic.peekObject()}
     * before any other logic, so the NPE should be thrown immediately.
     */
    @Test
    void postHandle_throwsNPEWhenMicIsNull() {
        // GIVEN – handler already instantiated in @BeforeEach
        // WHEN & THEN
        assertThrows(NullPointerException.class, () -> handler.postHandle(null, dummyModel), "postHandle should throw NPE when the ModelInterpretationContext argument is null");
        // The context must remain untouched
        verifyNoInteractions(mockContext);
    }
}