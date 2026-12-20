package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// import ch.qos.logback.core.model.SimpleModel;
// import ch.qos.logback.core.model.CompositeModel;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_sanityCheck_Test {

    private TestJoranConfiguratorBase configurator;

    @Mock
    private Model mockModel;

    /**
     * Concrete test subclass that records the arguments passed to {@code performCheck}
     * and optionally throws a configured exception.
     */
    private static class TestJoranConfiguratorBase extends JoranConfiguratorBase<Object> {

        // Captured arguments for verification
        final List<SanityChecker> capturedCheckers = new ArrayList<>();

        final List<Model> capturedModels = new ArrayList<>();

        // If non‑null, this exception will be thrown from performCheck()
        RuntimeException exceptionToThrow;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // Record the call
            capturedCheckers.add(sc);
            capturedModels.add(model);
            // Simulate failure if requested
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
        }

        // -----------------------------------------------------------------
        // Stub implementations for the abstract members – not needed for these tests.
        // -----------------------------------------------------------------
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op
        }

        /**
         * Public wrapper delegating to the protected {@code sanityCheck}.
         */
        void invokeSanityCheck(Model model) {
            sanityCheck(model);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestJoranConfiguratorBase();
    }

//     private static Stream<Arguments> basicForwardingProvider() {
//         return Stream.of(Arguments.of("Non‑null SimpleModel", new SimpleModel("test")), Arguments.of("null Model", null));
//     }

//     private static Stream<Arguments> modelSubclassProvider() {
//         Model composite = new CompositeModel("composite");
//         Model anonymous = new Model() {
// 
//             @Override
//             public String getName() {
//                 return "anonymous";
//             }
//         };
//         return Stream.of(Arguments.of("CompositeModel instance", composite), Arguments.of("Anonymous Model implementation", anonymous));
//     }

    @Test
    void sanityCheckInvokesPerformCheckWithCorrectCheckerAndModel() {
        configurator.invokeSanityCheck(mockModel);
        // Verify that exactly one call was recorded
        assertEquals(1, configurator.capturedCheckers.size(), "performCheck should have been called exactly once");
        assertEquals(1, configurator.capturedModels.size(), "performCheck should have received exactly one model");
        // Verify the captured SanityChecker
        SanityChecker checker = configurator.capturedCheckers.get(0);
        assertNotNull(checker, "performCheck should have received a non‑null SanityChecker");
        assertTrue(checker instanceof AppenderWithinAppenderSanityChecker, "Expected an AppenderWithinAppenderSanityChecker");
        // Verify the captured Model
        assertSame(mockModel, configurator.capturedModels.get(0), "The Model passed to sanityCheck must be forwarded unchanged");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicForwardingProvider")
    void sanityCheckForwardsModelAndCreatesChecker(String description, Model inputModel) {
        // WHEN
        configurator.invokeSanityCheck(inputModel);
        // THEN – exactly one call recorded
        assertEquals(1, configurator.capturedCheckers.size(), "performCheck should be invoked exactly once");
        assertEquals(1, configurator.capturedModels.size(), "performCheck should receive exactly one model");
        // the checker must be an AppenderWithinAppenderSanityChecker instance
        SanityChecker sc = configurator.capturedCheckers.get(0);
        assertNotNull(sc, "SanityChecker argument must not be null");
        assertTrue(sc instanceof AppenderWithinAppenderSanityChecker, "Expected an AppenderWithinAppenderSanityChecker");
        // the model must be the same instance that we passed
        assertSame(inputModel, configurator.capturedModels.get(0), "The Model instance must be forwarded unchanged");
    }

//     @Test
//     void sanityCheckPropagatesRuntimeExceptionFromPerformCheck() {
//         // GIVEN – configure performCheck to throw a RuntimeException
//         RuntimeException boom = new RuntimeException("boom");
//         configurator.exceptionToThrow = boom;
//         // WHEN / THEN – the same exception must propagate
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.invokeSanityCheck(new SimpleModel("exception-test")));
//         assertSame(boom, thrown, "The RuntimeException should be propagated unchanged");
//     }

//     @Test
//     void sanityCheckPropagatesIllegalStateExceptionFromChecker() {
//         configurator.exceptionToThrow = new IllegalStateException("nested appender");
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.invokeSanityCheck(new SimpleModel("nested")));
//         assertEquals("nested appender", ex.getMessage());
//     }

    @Test
    void sanityCheckPropagatesNullPointerExceptionWhenModelIsNull() {
        configurator.exceptionToThrow = new NullPointerException("model is null");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.invokeSanityCheck(null));
        assertEquals("model is null", npe.getMessage());
    }

//     @Test
//     void sanityCheckPropagatesIllegalArgumentExceptionForInvalidModel() {
//         configurator.exceptionToThrow = new IllegalArgumentException("invalid name");
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> configurator.invokeSanityCheck(new SimpleModel(null)));
//         assertEquals("invalid name", iae.getMessage());
//     }

//     @Test
//     void sanityCheckPropagatesRuntimeExceptionWrappingCheckedException() {
//         configurator.exceptionToThrow = new RuntimeException(new IOException("io failure"));
//         RuntimeException re = assertThrows(RuntimeException.class, () -> configurator.invokeSanityCheck(new SimpleModel("checked-exception-test")));
//         assertTrue(re.getCause() instanceof IOException, "Cause should be the original IOException");
//         assertEquals("io failure", re.getCause().getMessage());
//     }

//     @Test
//     void eachCallCreatesDistinctAppenderWithinAppenderSanityChecker() {
//         // First call
//         configurator.invokeSanityCheck(new SimpleModel("first"));
//         // Reset captured list to observe second call separately
//         configurator.capturedCheckers.clear();
//         configurator.capturedModels.clear();
//         // Second call
//         configurator.invokeSanityCheck(new SimpleModel("second"));
//         // Verify that two distinct checker instances were created
//         assertEquals(1, configurator.capturedCheckers.size(), "Second call should have recorded exactly one checker");
//         // dummy for comparison
//         SanityChecker firstChecker = new AppenderWithinAppenderSanityChecker();
//         SanityChecker secondChecker = configurator.capturedCheckers.get(0);
//         // The two instances must not be the same object (fresh instance per call)
//         assertNotSame(firstChecker, secondChecker, "A fresh AppenderWithinAppenderSanityChecker must be created for each invocation");
//     }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("modelSubclassProvider")
    void sanityCheckHandlesDifferentModelSubclasses(String description, Model model) {
        configurator.invokeSanityCheck(model);
        assertEquals(1, configurator.capturedModels.size(), "performCheck should be called once");
        assertSame(model, configurator.capturedModels.get(0), "The exact Model subclass instance must be forwarded unchanged");
    }

//     @Test
//     void sanityCheckDoesNotMutateModelState() {
//         SimpleModel model = new SimpleModel("immutable-test");
//         // sanityCheck should not change the name field
//         configurator.invokeSanityCheck(model);
//         assertEquals("immutable-test", model.getName(), "The model's state must remain unchanged after sanityCheck");
//     }
}