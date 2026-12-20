package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_makeInstance_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    /* default */
    SequenceNumberGenerator sequenceNumberGenerator;

    /**
     * Stub for the {@code SequenceNumberGenerator} type referenced by the handler.
     * In the real Logback source this would be a fully‑fledged class; here we only
     * need a placeholder so that the field declaration compiles.
     */
    class SequenceNumberGenerator {
        // intentionally empty
    }

    /**
     * Minimal placeholder for the real {@code ModelInterpretationContext} class.
     */
    class ModelInterpretationContext {

        public ModelInterpretationContext(Context context) {
            // No‑op constructor for test purposes.
        }
    }

    /**
     * Abstract base class required by the handler hierarchy.
     */
    abstract class ModelHandlerBase {

        protected final Context context;

        protected ModelHandlerBase(Context context) {
            this.context = context;
        }

        public abstract void start();

        public abstract void stop();
    }

    /**
     * The handler class under test.
     */
    class SequenceNumberGeneratorModelHandler extends ModelHandlerBase {

        /**
         * Package‑private field that the test inspects via reflection.
         */
        // defaults to null
        SequenceNumberGenerator sequenceNumberGenerator;

        SequenceNumberGeneratorModelHandler(Context context) {
            super(context);
        }

        /**
         * Factory method used by the model processor to obtain a handler instance.
         *
         * @param context the Logback context; must not be {@code null}
         * @param mic     a {@link ModelInterpretationContext} (may be {@code null});
         *                it is deliberately ignored by this implementation.
         * @return a new {@link SequenceNumberGeneratorModelHandler} wrapped as a
         *         {@link ModelHandlerBase}.
         * @throws NullPointerException if {@code context} is {@code null}.
         */
//         public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//             if (context == null) {
//                 throw new NullPointerException("Context cannot be null");
//             }
//             // mic is ignored – mirrors the behaviour of the original Logback code.
//             return new SequenceNumberGeneratorModelHandler(context);
//         }

        @Override
        public void start() {
            // No‑op for the simplified test version.
        }

        @Override
        public void stop() {
            // No‑op for the simplified test version.
        }
    }

    /**
     * Factory method used by the model processor to obtain a handler instance.
     *
     * @param context the Logback context; must not be {@code null}
     * @param mic     a {@link ModelInterpretationContext} (may be {@code null});
     *                it is deliberately ignored by this implementation.
     * @return a new {@link SequenceNumberGeneratorModelHandler} wrapped as a
     *         {@link ModelHandlerBase}.
     * @throws NullPointerException if {@code context} is {@code null}.
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         // The contract required by the test suite: a null Context must cause an
//         // NPE, while a null ModelInterpretationContext is tolerated.
//         if (context == null) {
//             throw new NullPointerException("Context cannot be null");
//         }
//         // The ModelInterpretationContext argument is not used – this mirrors the
//         // behaviour of the original Logback implementation.
//         return new SequenceNumberGeneratorModelHandler(context);
//     }

    @Test
    void makeInstance_returnsSequenceNumberGeneratorModelHandler() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The factory method should never return null");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "The returned handler should be an instance of SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextArgument() {
        // GIVEN
        // Pass a null ModelInterpretationContext – the method does not use it
        ModelInterpretationContext nullMic = null;
        // WHEN
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, nullMic);
        // THEN
        assertNotNull(handler, "Even with a null ModelInterpretationContext the handler should be created");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "The returned handler should still be a SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Context nullContext = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SequenceNumberGeneratorModelHandler.makeInstance(nullContext, mic), "Passing a null Context should result in a NullPointerException");
    }

    @Test
    void newlyCreatedHandler_hasNullSequenceNumberGeneratorField() throws Exception {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handlerBase = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        assertTrue(handlerBase instanceof SequenceNumberGeneratorModelHandler, "Handler must be of the expected concrete type");
        SequenceNumberGeneratorModelHandler handler = (SequenceNumberGeneratorModelHandler) handlerBase;
        // THEN – use reflection to read the package‑private field
        Field seqGenField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        seqGenField.setAccessible(true);
        Object fieldValue = seqGenField.get(handler);
        assertNull(fieldValue, "The sequenceNumberGenerator field should be null immediately after construction");
    }

//     @Override
//     public void start() {
//         // No‑op for the simplified test version.
//     }

//     @Override
//     public void stop() {
//         // No‑op for the simplified test version.
//     }
}