package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_handle_Test {

    // for closing @Mock resources if needed
    private static AutoCloseable mocksCloser;

    // ----- per‑test fixtures ---------------------------------------------------
    private NOPSiftModelHandler handler;

    private ModelInterpretationContext mic;

    @Mock
    private Context // Context is an interface, safe to mock
    mockContext;

    @Mock
    private Model // Model is abstract; we only need a dummy instance
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required for @Mock fields when not using
        // the MockitoExtension's automatic injection – kept for clarity).
        mocksCloser = MockitoAnnotations.openMocks(this);
        // Create a fresh ModelInterpretationContext for each test.
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the handler under test.
        handler = new NOPSiftModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the handler did not interact with the model (the method is a NOP).
        verifyNoInteractions(mockModel);
        // Close the Mockito open mocks to avoid memory leaks.
        if (mocksCloser != null) {
            mocksCloser.close();
        }
    }

    /**
     * Supplies argument combinations for {@link #handleDoesNotThrowAndPerformsNoInteraction}.
     */
    private static Stream<Arguments> handleArgumentsProvider() {
        return Stream.of(// Both arguments non‑null.
        Arguments.of(new ModelInterpretationContext((Context) null), new SiftModel()), // Null ModelInterpretationContext, non‑null model.
        Arguments.of(null, new SiftModel()), // Non‑null ModelInterpretationContext, null model.
        Arguments.of(new ModelInterpretationContext((Context) null), null), // Both arguments null.
        Arguments.of(null, null));
    }

    // -------------------------------------------------------------------------
//     @Test
//     void handleDoesNotThrowAndPerformsNoInteraction() {
//         // The method should complete without throwing any exception regardless of
//         // null‑ness of its arguments.
//         assertDoesNotThrow(() -> handler.handle(micParam, modelParam));
//     }

    // The original simple test is kept for completeness.
    @Test
    void handleDoesNotThrowAndPerformsNoInteraction_simple() {
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
        // No further assertions are required – the method is intentionally empty.
    }
}