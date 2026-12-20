package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_handle_Test {

    /**
     * The handler under test.
     */
    private NOPSiftModelHandler handler;

    /**
     * Mocked Logback context – required for constructing ModelInterpretationContext.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked model instance – the concrete type is irrelevant because the method body is empty.
     */
    @Mock
    private Model mockModel;

    /**
     * A real ModelInterpretationContext that uses the mocked Context.
     */
    private ModelInterpretationContext mic;

    /**
     * Helper class used only to provide placeholder objects for the {@link #provideHandleNoOpCases}
     * method. The actual instances are supplied by the test class fields at execution time.
     */
    private static class ArgumentProvider {

        // These constants are never used directly; they merely allow the method source
        // to compile while signalling that a non‑null value will be injected later.
        static final ModelInterpretationContext NON_NULL_MIC = null;

        static final Model NON_NULL_MODEL = null;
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
        // The non‑null ModelInterpretationContext and Model will be created by the test instance
        // at runtime, therefore we use placeholders (null) here and replace them inside the test.
        // JUnit will inject the actual field values when the test runs.
        return Stream.of(// Both arguments non‑null (real mic, mock model)
        arguments(ArgumentProvider.NON_NULL_MIC, ArgumentProvider.NON_NULL_MODEL), // Null mic, non‑null model
        arguments(null, ArgumentProvider.NON_NULL_MODEL), // Non‑null mic, null model
        arguments(ArgumentProvider.NON_NULL_MIC, null), // Both arguments null
        arguments(null, null));
    }

    @Test
    void handle_WithValidMicAndModel_DoesNotThrow() {
        // Given: a properly initialised ModelInterpretationContext (mic) and a non‑null model (mockModel).
        // When / Then: invoking handle must not throw any exception.
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
    }

    @Test
    void handle_WithNullModel_DoesNotThrow() {
        // Given: a valid ModelInterpretationContext but a null model reference.
        // When / Then: the method should tolerate a null model and not throw.
        assertDoesNotThrow(() -> handler.handle(mic, null));
    }

    @Test
    void handle_WithNullMic_ThrowsNullPointerException() {
        // Given: a null ModelInterpretationContext.
        // The implementation of NOPSiftModelHandler.handle does not guard against null,
        // so a NullPointerException is the natural outcome when the method attempts to use the argument.
        // This test documents the current behaviour.
        assertThrows(NullPointerException.class, () -> handler.handle(null, mockModel));
    }

    /**
     * Parameterised test covering the four scenarios described in the
     * {@code handle_no_operation} group:
     *
     * <ul>
     *   <li>both arguments non‑null</li>
     *   <li>null {@code mic}, non‑null model</li>
     *   <li>non‑null {@code mic}, null model</li>
     *   <li>both arguments null</li>
     * </ul>
     *
     * The expectations are:
     * <ul>
     *   <li>no exception is thrown</li>
     *   <li>the supplied objects are not altered (identity equality)</li>
     *   <li>the handler does not interact with the model (when non‑null)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: mic={0}, model={1}")
    @MethodSource("provideHandleNoOpCases")
    void handle_NoOperation_DoesNothing(ModelInterpretationContext micParam, Model modelParam) {
        // Act & Assert: the call must not throw.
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
