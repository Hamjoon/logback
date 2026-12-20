package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_toString_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // concrete instance of the abstract class
    private ModelHandlerBase handler;

    /**
     * Simple static concrete subclass – the most straightforward case.
     */
    static class SimpleModelHandler extends ModelHandlerBase {

        SimpleModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return null;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            return false;
        }

        @Override
        public void postHandle(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }
    }

    /**
     * Non‑static inner subclass – its name contains the outer class name.
     */
    class InnerModelHandler extends ModelHandlerBase {

        InnerModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return null;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            return false;
        }

        @Override
        public void postHandle(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass for testing.
        handler = new ModelHandlerBase(mockContext) {

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                // not relevant for toString()
                return null;
            }

            @Override
            public void handle(ModelInterpretationContext intercon, Model model) {
                // no‑op
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                // not relevant for toString()
                return false;
            }

            @Override
            public void postHandle(ModelInterpretationContext intercon, Model model) {
                // no‑op
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references for GC; not strictly necessary but keeps the pattern consistent
        handler = null;
    }

    @Test
    void toStringShouldReturnFullyQualifiedClassName() {
        // GIVEN – the concrete handler instance created in @BeforeEach
        String expected = handler.getClass().getName();
        // WHEN
        String actual = handler.toString();
        // THEN
        assertEquals(expected, actual, "toString() must return the concrete class's fully qualified name");
    }

    @Test
    void toStringShouldReturnFullyQualifiedClassName_forAnonymousSubclass() {
        // GIVEN – an anonymous subclass created inside the test method
        ModelHandlerBase anonymous = new ModelHandlerBase(mockContext) {

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return null;
            }

            @Override
            public void handle(ModelInterpretationContext intercon, Model model) {
                // no‑op
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                return false;
            }

            @Override
            public void postHandle(ModelInterpretationContext intercon, Model model) {
                // no‑op
            }
        };
        // e.g. ModelHandlerBase_toString_Test$1
        String expected = anonymous.getClass().getName();
        // WHEN
        String actual = anonymous.toString();
        // THEN
        assertEquals(expected, actual, "toString() must return the fully‑qualified name of the anonymous subclass");
    }

    @Test
    void toStringShouldReturnFullyQualifiedClassName_forStaticConcreteSubclass() {
        // GIVEN – a static concrete subclass
        ModelHandlerBase staticHandler = new SimpleModelHandler(mockContext);
        String expected = SimpleModelHandler.class.getName();
        // WHEN
        String actual = staticHandler.toString();
        // THEN
        assertEquals(expected, actual, "toString() must return the fully‑qualified name of the static concrete subclass");
    }

    @Test
    void toStringShouldReturnFullyQualifiedClassName_forInnerNonStaticSubclass() {
        // GIVEN – a non‑static inner subclass instance
        ModelHandlerBase innerHandler = new InnerModelHandler(mockContext);
        // includes outer class name
        String expected = InnerModelHandler.class.getName();
        // WHEN
        String actual = innerHandler.toString();
        // THEN
        assertEquals(expected, actual, "toString() must return the fully‑qualified name of the inner (non‑static) subclass");
    }

    @Test
    void toStringShouldBeConsistentAcrossMultipleInvocations() {
        // GIVEN – any concrete instance (use the static one for clarity)
        ModelHandlerBase consistentHandler = new SimpleModelHandler(mockContext);
        String expected = consistentHandler.getClass().getName();
        // WHEN – call toString repeatedly
        String firstCall = consistentHandler.toString();
        String secondCall = consistentHandler.toString();
        String thirdCall = consistentHandler.toString();
        // THEN – all results must be identical
        assertAll(() -> assertEquals(expected, firstCall, "First invocation should match expected class name"), () -> assertEquals(expected, secondCall, "Second invocation should match expected class name"), () -> assertEquals(expected, thirdCall, "Third invocation should match expected class name"));
    }

    @Test
    void toStringShouldReturnFullyQualifiedClassName_usingDefaultAnonymousHandler() {
        // This test mirrors the original simple test but keeps it explicit.
        String expected = handler.getClass().getName();
        String actual = handler.toString();
        assertEquals(expected, actual, "toString() must return the concrete class's fully qualified name");
    }
}