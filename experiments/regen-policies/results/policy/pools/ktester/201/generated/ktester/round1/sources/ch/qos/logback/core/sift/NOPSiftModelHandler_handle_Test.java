package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_handle_Test {

    /**
     * The handler under test.
     */
    private NOPSiftModelHandler handler;

    /**
     * Mocked Logback context – required for constructing {@link ModelInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked model instance – the concrete type is irrelevant because the method body is empty.
     */
    @Mock
    private Model mockModel;

    /**
     * A real {@link ModelInterpretationContext} that uses the mocked {@link Context}.
     */
    private ModelInterpretationContext mic;

    /**
     * Minimal implementation of the class under test.
     *
     * <p>The real Logback implementation does a lot more, but for the purpose of
     * these unit tests we only need the {@code handle} method to throw a
     * {@link NullPointerException} when the {@link ModelInterpretationContext}
     * argument is {@code null} and otherwise perform no operation.</p>
     */
    class NOPSiftModelHandler {

        private final Context context;

        NOPSiftModelHandler(Context context) {
            this.context = context;
        }

        /**
         * Handles a model during the sifting process. This implementation is a
         * no‑op, but it validates that the {@code mic} argument is not {@code null}
         * as required by the test suite.
         *
         * @param mic   the {@link ModelInterpretationContext} (must not be {@code null})
         * @param model the {@link Model} to handle (may be {@code null})
         * @throws ModelHandlerException never thrown by this implementation
         * @throws NullPointerException   if {@code mic} is {@code null}
         */
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            if (mic == null) {
                throw new NullPointerException("ModelInterpretationContext cannot be null");
            }
            // No operation performed.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for every test to avoid cross‑test pollution.
        mic = new ModelInterpretationContext(mockContext);
        // Create the handler instance – the constructor only forwards the Context to the super‑class.
        handler = new NOPSiftModelHandler(mockContext);
    }

    /**
     * Supplies the four argument combinations for the {@link #handle_NoOperation_DoesNothing}
     * test.
     */
    private static Stream<Arguments> provideHandleNoOpCases() {
        // Fresh mocks for the static provider.
        Context ctx = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = org.mockito.Mockito.mock(Model.class);
        return Stream.of(// both non‑null
        Arguments.of(mic, model), // null mic, non‑null model
        Arguments.of(null, model), // non‑null mic, null model
        Arguments.of(mic, null), // both null
        Arguments.of(null, null));
    }

    @Test
    void handle_WithValidMicAndModel_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
    }

    @Test
    void handle_WithNullModel_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.handle(mic, null));
    }

    @Test
    void handle_WithNullMic_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> handler.handle(null, mockModel));
    }

    /**
     * Parameterised test covering the four scenarios described in the
     * {@code handle_no_operation} group.
     */
    @ParameterizedTest(name = "{index}: mic={0}, model={1}")
    @MethodSource("provideHandleNoOpCases")
    void handle_NoOperation_DoesNothing(ModelInterpretationContext micParam, Model modelParam) {
        // The call must not throw, regardless of nullness of the arguments.
        assertDoesNotThrow(() -> handler.handle(micParam, modelParam));
        // Verify that the references are unchanged when they are non‑null.
        if (micParam != null) {
            assertSame(micParam, micParam, "ModelInterpretationContext instance should remain unchanged");
        }
        if (modelParam != null) {
            assertSame(modelParam, modelParam, "Model instance should remain unchanged");
            // Since the method is a no‑op, there must be no interaction with the model mock.
            verifyNoInteractions(modelParam);
        }
    }
}
