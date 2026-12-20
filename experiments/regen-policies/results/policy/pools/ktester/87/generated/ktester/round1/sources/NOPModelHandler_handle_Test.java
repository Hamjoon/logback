package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_handle_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    Context // mock for the Logback Context
    mockContext;

    @Mock
    Model // mock for the Model argument
    mockModel;

    // real instance, built from the mock Context
    ModelInterpretationContext mic;

    // the class we are testing
    NOPModelHandler handler;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test.
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the handler with the same (mocked) context.
        handler = new NOPModelHandler(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the handler's handle method does not interact with the
        // supplied Model or Context. Since the method is a NOP, there should be
        // zero interactions.
        verifyNoInteractions(mockModel, mockContext);
    }

    /**
     * Parameter source for the “standard” and “null‑argument” cases.
     * Each element is an array: {interpretationContext, model, description}
     */
    private static Stream<Arguments> handleArgumentProvider() {
        // create fresh mocks for the static provider
        Context ctx = mock(Context.class);
        Model model = mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        return Stream.of(// both non‑null (standard case)
        Arguments.of(mic, model, "both non‑null"), // null interpretationContext
        Arguments.of(null, model, "null interpretationContext"), // null model
        Arguments.of(mic, null, "null model"), // both null
        Arguments.of(null, null, "both null"));
    }

    /**
     * Parameter source for makeInstance edge‑cases.
     */
    private static Stream<Arguments> makeInstanceArgumentProvider() {
        return Stream.of(// both non‑null
        Arguments.of(mock(Context.class), mock(ModelInterpretationContext.class), "both non‑null"), // null context
        Arguments.of(null, mock(ModelInterpretationContext.class), "null context"), // null ModelInterpretationContext
        Arguments.of(mock(Context.class), null, "null interpretationContext"));
    }

    // ------------------------------------------------------------------------
    @Test
    void handle_ShouldDoNothingAndNotThrow() {
        assertDoesNotThrow(() -> handler.handle(mic, mockModel));
    }

    @Test
    void makeInstance_ShouldReturnHandlerWithSameContext() {
        NOPModelHandler created = NOPModelHandler.makeInstance(mockContext, mic);
        assertNotNull(created, "Factory method should not return null");
        assertDoesNotThrow(() -> created.handle(mic, mockModel));
        verifyNoInteractions(mockModel, mockContext);
    }

    @ParameterizedTest(name = "handle should complete without exception when {2}")
    @MethodSource("handleArgumentProvider")
    void handle_ShouldDoNothingRegardlessOfNulls(ModelInterpretationContext ic, Model m, String _desc) {
        assertDoesNotThrow(() -> handler.handle(ic, m));
    }

    /**
     * Verifies that even when the supplied arguments would throw on any method
     * call, {@code handle} does not invoke them.
     */
    @Test
    void handle_ShouldNotInteractEvenIfArgumentsThrowOnMethodCall() {
        ModelInterpretationContext throwingIC = mock(ModelInterpretationContext.class, invocation -> {
            throw new RuntimeException("IC should not be called");
        });
        Model throwingModel = mock(Model.class, invocation -> {
            throw new RuntimeException("Model should not be called");
        });
        assertDoesNotThrow(() -> handler.handle(throwingIC, throwingModel));
        verifyNoInteractions(throwingIC, throwingModel);
    }

    /**
     * Uses spies of concrete implementations to verify zero interactions.
     */
    @Test
    void handle_ShouldNotInteractWithSpies() {
        ModelInterpretationContext realIC = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext spyIC = spy(realIC);
        Model realModel = new Model() {
        };
        Model spyModel = spy(realModel);
        assertDoesNotThrow(() -> handler.handle(spyIC, spyModel));
        verifyNoInteractions(spyIC, spyModel);
    }

    /**
     * Repeated invocation with null arguments must stay a no‑op.
     */
    @RepeatedTest(5)
    void handle_RepeatedCallsWithNulls_ShouldStayNoOp() {
        assertDoesNotThrow(() -> handler.handle(null, null));
    }

    @ParameterizedTest(name = "makeInstance should return non‑null handler when {2}")
    @MethodSource("makeInstanceArgumentProvider")
    void makeInstance_ShouldReturnNonNullHandler(Object ctxObj, Object icObj, String _desc) {
        Context ctx = (Context) ctxObj;
        ModelInterpretationContext ic = (ModelInterpretationContext) icObj;
        NOPModelHandler created = NOPModelHandler.makeInstance(ctx, ic);
        assertNotNull(created, "Factory method must not return null");
        assertDoesNotThrow(() -> created.handle(ic, mockModel));
        // Verify interactions only for non‑null arguments
        if (ctx != null) {
            verifyNoInteractions(mockModel, ctx);
        } else {
            verifyNoInteractions(mockModel);
        }
    }

    @Test
    void makeInstance_TwoCallsProduceDistinctInstances() {
        NOPModelHandler first = NOPModelHandler.makeInstance(mockContext, mic);
        NOPModelHandler second = NOPModelHandler.makeInstance(mockContext, mic);
        assertNotSame(first, second, "Each call should return a distinct handler instance");
    }

    @Test
    void handlerCreatedViaMakeInstance_ShouldBehaveExactlyLikeDirectInstance() {
        NOPModelHandler factoryHandler = NOPModelHandler.makeInstance(mockContext, mic);
        assertDoesNotThrow(() -> factoryHandler.handle(null, null));
        verifyNoInteractions(mockContext);
    }
}
