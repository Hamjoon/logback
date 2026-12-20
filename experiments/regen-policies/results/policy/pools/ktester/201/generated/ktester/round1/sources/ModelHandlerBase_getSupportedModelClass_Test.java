package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_getSupportedModelClass_Test {

    /**
     * Mocked Logback context required by the constructor of {@link ModelHandlerBase}.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete instance of the abstract class under test.
     */
    TestModelHandler handler;

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestModelHandler extends ModelHandlerBase {

        TestModelHandler(Context context) {
            super(context);
        }

        /**
         * Expose the protected method as public for the test.
         */
        public Class<? extends Model> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members – they are not
        // exercised by the current test, but they must be present for the
        // class to be concrete.
        // -----------------------------------------------------------------
        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            // delegate to the protected method we are testing
            return getSupportedModelClassPublic().isInstance(model);
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op
        }

        @Override
        public String toString() {
            return "TestModelHandler";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        handler = new TestModelHandler(mockContext);
    }

    @Test
    void getSupportedModelClass_returnsModelClass() {
        // GIVEN – the handler is already instantiated in @BeforeEach
        // WHEN
        Class<? extends Model> result = handler.getSupportedModelClassPublic();
        // THEN
        assertEquals(Model.class, result, "ModelHandlerBase#getSupportedModelClass() should return Model.class by default");
    }

    /**
     * Call {@code getSupportedModelClass()} twice on the same instance to ensure
     * the method consistently returns the same {@code Class} object (no internal
     * state is altered between calls).
     */
    @Test
    void getSupportedModelClass_isConsistentAcrossMultipleCalls() {
        // GIVEN – a fresh handler instance (already provided by @BeforeEach)
        // WHEN – first call
        Class<? extends Model> firstCall = handler.getSupportedModelClassPublic();
        // AND – second call
        Class<? extends Model> secondCall = handler.getSupportedModelClassPublic();
        // THEN – both calls should return the exact same Class object
        assertEquals(Model.class, firstCall, "First call should return Model.class");
        assertEquals(Model.class, secondCall, "Second call should also return Model.class");
        assertSame(firstCall, secondCall, "The two returned Class instances should be the same (identity equality)");
    }
}