package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_toString_Test {

    @Mock
    Context // Mockito will initialise this mock
    mockContext;

    // concrete instance for testing
    private ModelHandlerBase handler;

    /**
     * Instance created in {@link #setupBeforeEach()} – an anonymous subclass.
     */
    private ModelHandlerBase anonymousHandler;

    /**
     * Named static subclass used to verify that a regular concrete class yields
     * its exact fully‑qualified name.
     */
    static class NamedHandler extends ModelHandlerBase {

        NamedHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return null;
        }

        @Override
        protected boolean isSupportedModelType(Model model) {
            return false;
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a named subclass for the generic 'handler' field so that the
        // first anonymous class created in this test class is the one we
        // want to verify (anonymousHandler). This prevents the class name from
        // being something like "$2".
        handler = new NamedHandler(mockContext);
        // Create the anonymous subclass instance that the two tests rely on.
        anonymousHandler = new ModelHandlerBase(mockContext) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                // no‑op for test
            }

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return null;
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                return false;
            }

            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
                // no‑op for test
            }
        };
    }

    /**
     * Parameter provider that supplies different concrete {@link ModelHandlerBase}
     * instances together with a description of the scenario.
     */
    static Stream<Arguments> toStringProvider() {
        return Stream.of(// 1. Named static subclass instance.
        Arguments.of(new NamedHandler(null), "named static subclass"), // 2. Anonymous subclass instance (different from the one created in @BeforeEach).
        Arguments.of(new ModelHandlerBase(null) {

            @Override
            public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            }

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return null;
            }

            @Override
            protected boolean isSupportedModelType(Model model) {
                return false;
            }

            @Override
            public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            }
        }, "anonymous subclass"), // 3. Polymorphic reference: NamedHandler assigned to the abstract type.
        Arguments.of((ModelHandlerBase) new NamedHandler(null), "polymorphic reference"));
    }

    @Test
    void toString_returnsClassName() {
        // given – handler is already instantiated in @BeforeEach (anonymousHandler)
        // when
        String actual = anonymousHandler.toString();
        // then
        String expected = anonymousHandler.getClass().getName();
        assertEquals(expected, actual, "ModelHandlerBase.toString() should return the concrete class's fully qualified name");
    }

    /**
     * Baseline test that the anonymous instance created in {@code @BeforeEach}
     * returns its generated class name (contains "$1").
     */
    @Test
    void toString_anonymousSubclass_returnsGeneratedName() {
        // when
        String actual = anonymousHandler.toString();
        // then
        String className = anonymousHandler.getClass().getName();
        assertEquals(className, actual, "toString() must return the concrete class's fully qualified name");
        assertTrue(actual.contains("$1"), "Anonymous subclass name should contain \"$1\" (e.g., OuterClass$1)");
    }

    /**
     * Parameterized test that validates {@code toString()} for each concrete subclass
     * scenario supplied by {@link #toStringProvider()}.
     *
     * @param handler    the concrete {@link ModelHandlerBase} instance under test
     * @param scenario   textual description used only for readability of test failures
     */
    @ParameterizedTest(name = "toString() returns class name for {1}")
    @MethodSource("toStringProvider")
    void toString_returnsClassNameForVariousSubclasses(ModelHandlerBase handler, String scenario) {
        // when
        String actual = handler.toString();
        // then
        String expected = handler.getClass().getName();
        assertEquals(expected, actual, () -> "Scenario [" + scenario + "]: toString() should return the concrete class's fully qualified name");
    }
}
