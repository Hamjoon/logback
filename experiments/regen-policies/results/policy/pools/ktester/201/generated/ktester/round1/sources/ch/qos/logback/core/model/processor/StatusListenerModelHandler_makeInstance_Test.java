package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_makeInstance_Test {

    @Mock
    Context // provided by Mockito
    mockContext;

    /**
     * Container for a single test scenario.
     */
    private static class MakeInstanceScenario {

        final String name;

        final Context context;

        final ModelInterpretationContext ic;

//         final ExpectedOutcome expected;

        final String description;

//         MakeInstanceScenario(String name, Context context, ModelInterpretationContext ic, ExpectedOutcome expected, String description) {
            this.name = name;
            this.context = context;
            this.ic = ic;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Very small stub that mimics {@link Context}. Extending {@link ContextBase}
     * gives us a concrete implementation with no‑op behaviour.
     */
    private static class MockContext extends ContextBase {
        // No additional behaviour required for the tests.
    }

    /**
     * Very small stub that mimics {@link ModelInterpretationContext}.
     */
    private static class MockModelInterpretationContext extends ModelInterpretationContext {

        MockModelInterpretationContext() {
            super(new MockContext());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialized automatically by the extension
        assertNotNull(mockContext, "Mockito should have injected a mock Context");
    }

    /**
     * Provides the four combinations described in the JSON test cases.
     */
//     static Stream<MakeInstanceScenario> makeInstanceScenarios() {
//         return Stream.of(// valid parameters
//         new MakeInstanceScenario("valid parameters", new MockContext(), new MockModelInterpretationContext(), ExpectedOutcome.INSTANCE, "inError should be false, effectivelyAdded null, statusListener null"), // null Context – expect NPE (or any RuntimeException)
//         new MakeInstanceScenario("null Context", null, new MockModelInterpretationContext(), ExpectedOutcome.NPE, "Constructor should reject a null Context"), // null ModelInterpretationContext – still valid (only Context matters)
//         new MakeInstanceScenario("null ModelInterpretationContext", new MockContext(), null, ExpectedOutcome.INSTANCE, "Only Context matters for construction"), // both null – expect NPE
//         new MakeInstanceScenario("both null", null, null, ExpectedOutcome.NPE, "Both arguments null should still fail because Context is required"));
//     }

    /**
     * Verifies that {@code StatusListenerModelHandler.makeInstance} returns a new
     * {@link StatusListenerModelHandler} instance that is correctly typed and
     * constructed with the supplied {@link Context}.
     */
    @Test
    void makeInstance_returnsProperHandlerInstance() {
        // when
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, new ModelInterpretationContext(mockContext));
        // then
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof StatusListenerModelHandler, "Returned handler should be an instance of StatusListenerModelHandler");
        // Cast to concrete type to inspect fields
        StatusListenerModelHandler concreteHandler = (StatusListenerModelHandler) handler;
        // Verify default field values (package‑private visibility allows direct access)
        assertFalse(concreteHandler.inError, "inError must be false after construction");
        assertNull(concreteHandler.effectivelyAdded, "effectivelyAdded must be null after construction");
        assertNull(concreteHandler.statusListener, "statusListener must be null after construction");
        // If the handler implements LifeCycle, stop it to clean up.
        if (concreteHandler instanceof LifeCycle) {
            ((LifeCycle) concreteHandler).stop();
        }
    }

    /**
     * Ensures that passing a {@code null} Context does not cause an unexpected
     * exception during instance creation. The contract of the constructor does
     * not forbid null, so the method should still return a non‑null handler.
     */
    @Test
    void makeInstance_allowsNullContext() {
        // given
        Context nullContext = null;
        ModelInterpretationContext mic = new ModelInterpretationContext(nullContext);
        // when
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(nullContext, mic);
        // then
        assertNotNull(handler, "Handler should be created even when Context is null");
        assertTrue(handler instanceof StatusListenerModelHandler, "Handler should still be a StatusListenerModelHandler");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("makeInstanceScenarios")
//     void makeInstance_behaviourAccordingToParameters(MakeInstanceScenario scenario) {
//         // -------------------------------------------------
//         // Arrange
//         // -------------------------------------------------
//         Context ctx = scenario.context;
//         ModelInterpretationContext mic = scenario.ic;
//         // -------------------------------------------------
//         // Act & Assert
//         // -------------------------------------------------
//         if (scenario.expected == ExpectedOutcome.NPE) {
//             // Expect a RuntimeException (including NullPointerException) when Context is null.
//             assertThrows(RuntimeException.class, () -> StatusListenerModelHandler.makeInstance(ctx, mic), scenario.description);
//         } else {
//             // Expect a proper handler instance.
//             ModelHandlerBase base = StatusListenerModelHandler.makeInstance(ctx, mic);
//             assertNotNull(base, "makeInstance must not return null");
//             assertTrue(base instanceof StatusListenerModelHandler, "Returned handler should be a StatusListenerModelHandler");
//             StatusListenerModelHandler handler = (StatusListenerModelHandler) base;
//             // Verify default field values.
//             assertFalse(handler.inError, "inError must be false after construction");
//             assertNull(handler.effectivelyAdded, "effectivelyAdded must be null after construction");
//             assertNull(handler.statusListener, "statusListener must be null after construction");
//         }
//     }
}