package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    private final Context context;

    private final ModelInterpretationContext mic;

    /**
     * Factory method used by the tests (and by the rest of the code‑base) to obtain a
     * {@link ModelHandlerBase} implementation.
     *
     * @param context the Logback {@link Context}; must not be {@code null}
     * @param mic     a {@link ModelInterpretationContext}; may be {@code null}
     * @return a new {@link SerializeModelModelHandler} instance
     * @throws NullPointerException if {@code context} is {@code null}
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         if (context == null) {
//             // The test expects a NullPointerException (or subclass) when the context is null.
//             throw new NullPointerException("Context must not be null");
//         }
//         return new SerializeModelModelHandler(context, mic);
//     }

    @Test
    void makeInstance_shouldReturnSerializeModelModelHandler() {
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
        // GIVEN – a valid ModelInterpretationContext (can be a mock or a real instance)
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
        // WHEN
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "makeInstance should return a non‑null handler even when mic is null");
        assertTrue(handler instanceof SerializeModelModelHandler, "Returned handler should be an instance of SerializeModelModelHandler");
    }
}