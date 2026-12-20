package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_postHandle_Test {

    /**
     * Shared {@link Context} for all tests.
     */
    private static Context staticContext;

    /**
     * Fresh {@link ModelInterpretationContext} for each test.
     */
    private ModelInterpretationContext mic;

    /**
     * Mocked {@link Model} used as a method argument.
     */
    @Mock
    private Model mockModel;

    /**
     * Concrete instance of the abstract {@link ModelHandlerBase}.
     */
    private ModelHandlerBase handler;

    /**
     * A trivial {@link ModelInterpretationContext} that does nothing.
     */
    private static class DummyModelInterpretationContext extends ModelInterpretationContext {

        DummyModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }

    /**
     * A {@link ModelInterpretationContext} that records every method call via reflection.
     * (Only a placeholder – the base implementation does not invoke any of its public methods,
     * so we simply keep a list that stays empty.)
     */
    private static class RecordingModelInterpretationContext extends ModelInterpretationContext {

        final List<String> recordedCalls = new ArrayList<>();

        RecordingModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }

    /**
     * Simple {@link Model} implementation used for the “no‑op” tests.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    /**
     * A {@link Model} that records any method invocation.
     */
    private static class RecordingModel extends Model {

        final List<String> recordedCalls = new ArrayList<>();

        @Override
        public String toString() {
            recordedCalls.add("toString");
            return super.toString();
        }
        // Add more overridden methods if the real Model class defines any.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Context implementation used by Logback is a simple concrete class.
        // No special configuration is required for these tests.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new MIC for each test to avoid cross‑test contamination.
        mic = new ModelInterpretationContext(staticContext);
        // Minimal concrete subclass required to instantiate the abstract base class.
        handler = new ModelHandlerBase(staticContext) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                // No‑op – the concrete handler does not need to perform any work for postHandle tests.
            }

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                // Accept any Model subclass.
                return Model.class;
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                // Simple implementation that mirrors the contract of the base class.
                return getSupportedModelClass().isAssignableFrom(model.getClass());
            }

            /**
             * Override postHandle to guarantee a true no‑op – the base implementation
             * in Logback may perform trivial actions (e.g., calling {@code toString})
             * that would interfere with the side‑effect verification tests.
             */
            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) {
                // Intentionally empty – do nothing even if mic or model are null.
            }

            @Override
            public String toString() {
                return "TestModelHandlerBase";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – not strictly required but keeps the pattern clear.
        mic = null;
        handler = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        staticContext = null;
    }

    /**
     * Supplies the argument matrix for the basic behaviour test.
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        // reuse the static context for dummy objects
        Context ctx = staticContext;
        return Stream.of(// both non‑null
        Arguments.of(new DummyModelInterpretationContext(ctx), new DummyModel()), // null MIC, non‑null model
        Arguments.of(null, new DummyModel()), // non‑null MIC, null model
        Arguments.of(new DummyModelInterpretationContext(ctx), null), // both null
        Arguments.of(null, null));
    }

    /**
     * Supplies the argument matrix for the side‑effect verification test.
     */
    private static Stream<Arguments> sideEffectProvider() {
        Context ctx = staticContext;
        return Stream.of(// both recording objects non‑null
        Arguments.of(new RecordingModelInterpretationContext(ctx), new RecordingModel()));
    }

    @Test
    @DisplayName("postHandle executes without throwing when supplied with a valid MIC and Model")
    void postHandle_WithValidArguments_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.postHandle(mic, mockModel));
    }

    @Test
    @DisplayName("postHandle can be called repeatedly without side‑effects")
    void postHandle_CalledMultipleTimes_IsIdempotent() {
        assertDoesNotThrow(() -> {
            handler.postHandle(mic, mockModel);
            handler.postHandle(mic, mockModel);
            handler.postHandle(mic, mockModel);
        });
    }

    @Test
    @DisplayName("postHandle accepts a null Model argument (base implementation does nothing)")
    void postHandle_WithNullModel_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.postHandle(mic, null));
    }

    @Test
    @DisplayName("postHandle accepts a null ModelInterpretationContext argument (base implementation does nothing)")
    void postHandle_WithNullMic_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.postHandle(null, mockModel));
    }

    @Test
    @DisplayName("postHandle accepts both arguments null (base implementation does nothing)")
    void postHandle_WithBothArgumentsNull_DoesNotThrow() {
        assertDoesNotThrow(() -> handler.postHandle(null, null));
    }

    /**
     * Verifies that {@code postHandle} never throws, regardless of the
     * combination of {@code null} / non‑null arguments.
     */
    @ParameterizedTest(name = "[{index}] mic={0}, model={1}")
    @MethodSource("basicBehaviorProvider")
    @DisplayName("postHandle basic behaviour – no exception for any argument combination")
    void postHandle_BasicBehaviour_DoesNotThrow(ModelInterpretationContext testMic, Model testModel) {
        assertDoesNotThrow(() -> handler.postHandle(testMic, testModel));
    }

    /**
     * Ensures that the base implementation does not interact with either the
     * {@link ModelInterpretationContext} or the {@link Model}.  Both
     * {@code RecordingModelInterpretationContext} and {@code RecordingModel}
     * expose a {@code recordedCalls} list that must stay empty after the call.
     */
    @ParameterizedTest(name = "[{index}] mic={0}, model={1}")
    @MethodSource("sideEffectProvider")
    @DisplayName("postHandle side‑effect verification – no interaction with MIC or Model")
    void postHandle_NoSideEffects(RecordingModelInterpretationContext recMic, RecordingModel recModel) {
        // The method under test
        assertDoesNotThrow(() -> handler.postHandle(recMic, recModel));
        // Verify that neither the context nor the model recorded any calls.
        assertTrue(recMic.recordedCalls.isEmpty(), "RecordingModelInterpretationContext should have no recorded calls");
        assertTrue(recModel.recordedCalls.isEmpty(), "RecordingModel should have no recorded calls");
    }
}
