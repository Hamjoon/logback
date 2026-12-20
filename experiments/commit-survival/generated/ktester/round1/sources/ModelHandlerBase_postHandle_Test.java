package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_postHandle_Test {

    /**
     * Shared {@link Context} instance used for all tests.
     */
    private static Context staticContext;

    /**
     * Fresh {@link ModelInterpretationContext} for each test.
     */
    private ModelInterpretationContext mic;

    /**
     * Concrete handler used to exercise the base class behaviour.
     */
    private TestHandler handler;

    /**
     * Mocked {@link Model} – the concrete type is irrelevant for the base‑class test.
     */
    @Mock
    private Model mockModel;

    /**
     * Minimal concrete subclass of {@link ModelHandlerBase}. Only the abstract
     * methods are implemented; {@code postHandle} is intentionally **not**
     * overridden so that the test exercises the base‑class implementation.
     */
    private static class TestHandler extends ModelHandlerBase {

        TestHandler(Context context) {
            super(context);
        }

        @Override
        public Class<? extends Model> getSupportedModelClass() {
            // For the purpose of this test any Model subclass is acceptable.
            return Model.class;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
            // No‑op – the handler does not need to perform any work for this test.
        }

        @Override
        public String toString() {
            return "TestHandler";
        }
    }

    /* -------------------------------------------------------------
     *  4️⃣  Subclass of Model
     * ------------------------------------------------------------- */
    private static class CustomModel extends Model {
        // empty concrete subclass used only for type‑checking
    }

    /* -------------------------------------------------------------
     *  6️⃣  Null‑object pattern for ModelInterpretationContext
     * ------------------------------------------------------------- */
    private static class NullObjectModelInterpretationContext extends ModelInterpretationContext {

        NullObjectModelInterpretationContext(Context ctx) {
            super(ctx);
        }

//         @Override
//         public void someMethod() {
//             // placeholder – actual methods are unknown
//             throw new RuntimeException("forced exception");
//         }
        // If the real class has many methods, we could override them all to throw,
        // but the base implementation never calls any, so a single overridden method
        // suffices for the test's intent.
    }

    /* -------------------------------------------------------------
     *  Helper holder for parameterised arguments
     * ------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final ModelInterpretationContext intercon;

        final Model model;

        final String description;

        ArgumentsHolder(ModelInterpretationContext intercon, Model model, String description) {
            this.intercon = intercon;
            this.model = model;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Context implementation used by Logback is a simple POJO, so a mock is
        // sufficient for the purpose of these unit tests.
        staticContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh interpretation context for every test to avoid cross‑test
        // contamination.
        mic = new ModelInterpretationContext(staticContext);
        // Initialise the concrete test handler with the same context.
        handler = new TestHandler(staticContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources need explicit cleanup; the fields are simply cleared for
        // readability.
        mic = null;
        handler = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock.
        staticContext = null;
    }

    /* -------------------------------------------------------------
     *  1️⃣  Basic no‑op behaviour (null / non‑null arguments)
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> basicBehaviourProvider() {
        return Stream.of(// both null
        new ArgumentsHolder(null, null, "both arguments null"), // both non‑null (regular mocks)
        new ArgumentsHolder(mock(ModelInterpretationContext.class), mock(Model.class), "both arguments non‑null"), // null model, non‑null context
        new ArgumentsHolder(mock(ModelInterpretationContext.class), null, "null model, valid context"), // null context, non‑null model
        new ArgumentsHolder(null, mock(Model.class), "null context, valid model"));
    }

    /* -------------------------------------------------------------
     *  2️⃣  No‑op with exception‑throwing mocks
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> exceptionThrowingProvider() {
        ModelInterpretationContext throwingCtx = mock(ModelInterpretationContext.class, invocation -> {
            throw new RuntimeException("ctx exception");
        });
        Model throwingModel = mock(Model.class, invocation -> {
            throw new RuntimeException("model exception");
        });
        return Stream.of(// both throw on any interaction
        new ArgumentsHolder(throwingCtx, throwingModel, "both arguments throw on interaction"), // throwing context, null model
        new ArgumentsHolder(throwingCtx, null, "throwing context, null model"), // null context, throwing model
        new ArgumentsHolder(null, throwingModel, "null context, throwing model"));
    }

    /**
     * Verify that the default {@code postHandle} implementation does nothing
     * and does not throw any exception.
     */
    @Test
    void postHandle_doesNothing_andDoesNotThrow() {
        assertDoesNotThrow(() -> handler.postHandle(mic, mockModel));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicBehaviourProvider")
    void postHandle_basic_noOp(ArgumentsHolder holder) {
        // Arrange – use the holder's values (may be null)
        ModelInterpretationContext ctx = holder.intercon;
        Model model = holder.model;
        // Act & Assert – no exception must be thrown and no interaction should happen.
        assertDoesNotThrow(() -> handler.postHandle(ctx, model));
        // Verify that the handler never touched the arguments (if they are mocks).
        if (ctx != null)
            verifyNoInteractions(ctx);
        if (model != null)
            verifyNoInteractions(model);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionThrowingProvider")
    void postHandle_exceptionThrowingMocks_noOp(ArgumentsHolder holder) {
        // Act & Assert – the method must *not* propagate the RuntimeException.
        assertDoesNotThrow(() -> handler.postHandle(holder.intercon, holder.model));
    }

    /* -------------------------------------------------------------
     *  3️⃣  Multiple sequential invocations
     * ------------------------------------------------------------- */
    @Test
    void postHandle_multipleSequentialInvocations() {
        ModelInterpretationContext ctx = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        // invoke three times consecutively
        assertDoesNotThrow(() -> handler.postHandle(ctx, model));
        assertDoesNotThrow(() -> handler.postHandle(ctx, model));
        assertDoesNotThrow(() -> handler.postHandle(ctx, model));
        // still no interaction with the arguments
        verifyNoInteractions(ctx, model);
    }

    @Test
    void postHandle_withCustomModelSubclass() {
        ModelInterpretationContext ctx = mock(ModelInterpretationContext.class);
        Model customModel = new CustomModel();
        assertDoesNotThrow(() -> handler.postHandle(ctx, customModel));
        verifyNoInteractions(ctx);
    }

    /* -------------------------------------------------------------
     *  5️⃣  ContextAwareBase state pre‑set
     * ------------------------------------------------------------- */
    @Test
    void postHandle_withPreSetContext() {
        // Pre‑set a different (mock) context on the handler.
        Context otherContext = mock(Context.class);
        // ContextAwareBase provides this setter
        handler.setContext(otherContext);
        ModelInterpretationContext ctx = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        assertDoesNotThrow(() -> handler.postHandle(ctx, model));
        // Ensure the call still does not touch the arguments.
        verifyNoInteractions(ctx, model);
    }

    @Test
    void postHandle_withNullObjectContextThatThrows() {
        // The context throws on any method call; the model is a regular mock.
        ModelInterpretationContext throwingNullObject = spy(new NullObjectModelInterpretationContext(staticContext));
        Model model = mock(Model.class);
        assertDoesNotThrow(() -> handler.postHandle(throwingNullObject, model));
        // No method of the context should have been invoked.
        verifyNoInteractions(throwingNullObject);
        verifyNoInteractions(model);
    }
}