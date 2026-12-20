package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Test
    void makeInstance_shouldReturnSerializeModelModelHandler() {
        // GIVEN – a mock Context and a mock ModelInterpretationContext (already provided by @Mock)
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof SerializeModelModelHandler, "Returned handler should be an instance of SerializeModelModelHandler");
    }

    /**
     * Test group: {@code test_makeInstance_nullContext}
     *
     * <p>Passing a {@code null} {@code Context} is expected to cause the
     * constructor (invoked inside {@code makeInstance}) to throw a
     * {@link NullPointerException}. The exact unchecked exception type may differ,
     * but for the purpose of this test we assert that a {@code NullPointerException}
     * (or any subclass) is thrown.
     */
    @Test
    void makeInstance_nullContext_shouldThrowNullPointerException() {
        // GIVEN – a null Context and a fresh (non‑mock) ModelInterpretationContext
        // Use the mockContext (which is non‑null) to construct a valid ModelInterpretationContext
        ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SerializeModelModelHandler.makeInstance(null, realMic), "Expected makeInstance(null, mic) to throw NullPointerException");
    }

    /**
     * Test group: {@code test_makeInstance_nullMic}
     *
     * <p>The {@code mic} argument is not used inside {@code makeInstance}, therefore
     * providing {@code null} should not affect the creation of the handler.
     * The method must return a non‑null instance of {@link SerializeModelModelHandler}.
     */
    @Test
    void makeInstance_nullMic_shouldReturnInstance() {
        // GIVEN – a valid mock Context and a null ModelInterpretationContext
        // (the mockContext field is already initialised by Mockito)
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "makeInstance should return a non‑null handler even when mic is null");
        assertTrue(handler instanceof SerializeModelModelHandler, "Returned handler should be an instance of SerializeModelModelHandler");
    }
}
