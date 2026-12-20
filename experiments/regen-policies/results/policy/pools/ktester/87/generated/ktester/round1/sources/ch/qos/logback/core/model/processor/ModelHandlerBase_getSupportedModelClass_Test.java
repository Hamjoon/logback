package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_getSupportedModelClass_Test {

    /**
     * Mocked {@link Context} required by the {@code ModelHandlerBase} constructor.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete instance of {@link ModelHandlerBase} used in the tests.
     */
    ModelHandlerBase handler;

    /**
     * Concrete instance of {@link ModelHandlerBase} used for the default‑behavior tests.
     */
    ModelHandlerBase defaultHandler;

    /**
     * Simple concrete {@link Model} subclass used for the overridden‑behavior test.
     */
    static class TestModel extends Model {
        // No additional state or behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that does **not** override
        // getSupportedModelClass() – this is the object used by the default tests.
        defaultHandler = new ModelHandlerBase(mockContext) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // no‑op for test
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                // Simplistic implementation – not relevant for this test.
                return true;
            }

            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) {
                // no‑op for test
            }

            @Override
            public String toString() {
                return "TestModelHandlerBase";
            }
        };
    }

    /**
     * Verifies that {@code getSupportedModelClass()} returns the {@link Model} class,
     * which is the default implementation in {@code ModelHandlerBase}.
     */
    @Test
    void getSupportedModelClass_returnsModelClass() {
        // When
        Class<? extends Model> result = defaultHandler.getSupportedModelClass();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(Model.class, result, "ModelHandlerBase#getSupportedModelClass() should return Model.class by default");
    }

    /**
     * Additional assertions for the default implementation:
     * <ul>
     *   <li>Result is not {@code null}.</li>
     *   <li>Result is assignable to {@link Model}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Default: non‑null and assignable to Model")
    void getSupportedModelClass_defaultBehavior_checks() {
        Class<? extends Model> result = defaultHandler.getSupportedModelClass();
        assertNotNull(result, "Returned class must never be null");
        assertTrue(Model.class.isAssignableFrom(result), "Returned class should be assignable to Model");
    }

    /**
     * Creates a fresh anonymous subclass that does **not** override
     * {@code getSupportedModelClass()} and confirms it still inherits the
     * default behaviour (i.e., returns {@link Model}.class).
     */
    @Test
    @DisplayName("Subclass without override: still returns Model.class")
    void getSupportedModelClass_subclassNoOverride_returnsModelClass() {
        ModelHandlerBase handler = new ModelHandlerBase(mockContext) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                /* no‑op */
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                return true;
            }

            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) {
                /* no‑op */
            }

            @Override
            public String toString() {
                return "NoOverrideHandler";
            }
        };
        Class<? extends Model> result = handler.getSupportedModelClass();
        assertNotNull(result, "Result must not be null");
        assertEquals(Model.class, result, "Even without overriding, the handler should return Model.class");
    }

    /**
     * Subclass that overrides {@code getSupportedModelClass()} to return
     * {@link TestModel}.class and verifies the overridden value.
     */
    @Test
    @DisplayName("Subclass with override: returns TestModel.class")
    void getSupportedModelClass_overriddenBehavior_returnsTestModelClass() {
        ModelHandlerBase handler = new ModelHandlerBase(mockContext) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                /* no‑op */
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                return true;
            }

            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) {
                /* no‑op */
            }

            @Override
            public String toString() {
                return "OverrideHandler";
            }

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                // Overridden behaviour – specific model type.
                return TestModel.class;
            }
        };
        Class<? extends Model> result = handler.getSupportedModelClass();
        assertNotNull(result, "Overridden method must not return null");
        assertEquals(TestModel.class, result, "Overridden getSupportedModelClass() should return TestModel.class");
        assertTrue(Model.class.isAssignableFrom(result), "Returned class must be assignable to Model");
    }
}
