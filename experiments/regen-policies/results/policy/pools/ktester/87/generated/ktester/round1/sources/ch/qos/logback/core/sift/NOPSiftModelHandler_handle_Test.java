package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class NOPSiftModelHandler_handle_Test {

    // -----------------------------------------------------------------------
    private NOPSiftModelHandler handler;

    private ModelInterpretationContext mic;

    @Mock
    private Context // mocked Context used for construction
    mockContext;

    @Mock
    private Model // mocked Model passed to handle()
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // The handler is created with a mocked Context.
        handler = new NOPSiftModelHandler(mockContext);
    }

    // -----------------------------------------------------------------------
    @Test
    void handle_shouldNotThrowException_andDoNothing() {
        // When/Then: invoking handle must not throw and must not affect the mocks.
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
    }

    /**
     * The basic contract: invoking {@code handle} with normal (non‑null) arguments
     * must not throw and must not interact with any mock.
     */
    @Test
    void handle_withValidArguments_shouldNotThrowAndDoNothing() {
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
        // Verify that the handler did not touch any of the collaborators.
        verifyNoInteractions(mockContext, mic, mockModel);
    }

    /**
     * Parameterized test that checks the method's behaviour when one or both
     * arguments are {@code null}. The implementation is a no‑op, so it should
     * still not throw and still not interact with any mock.
     *
     * @param micIsNull   whether to pass {@code null} for the {@link ModelInterpretationContext}
     * @param modelIsNull whether to pass {@code null} for the {@link Model}
     */
    @ParameterizedTest(name = "handle with micIsNull={0}, modelIsNull={1}")
    @CsvSource({ "true, false", "false, true", "true, true" })
    void handle_withNullArguments_shouldNotThrowAndDoNothing(boolean micIsNull, boolean modelIsNull) {
        ModelInterpretationContext micArg = micIsNull ? null : mic;
        Model modelArg = modelIsNull ? null : mockModel;
        assertDoesNotThrow(() -> handler.handle(micArg, modelArg));
        // Even when nulls are supplied, the handler must not have interacted
        // with the non‑null collaborators.
        verifyNoInteractions(mockContext);
        if (!micIsNull) {
            verifyNoInteractions(mic);
        }
        if (!modelIsNull) {
            verifyNoInteractions(mockModel);
        }
    }
}
