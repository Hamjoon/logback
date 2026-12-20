package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;
import ch.qos.logback.core.model.processor.DefaultProcessor;

// <-- added import
// import ch.qos.logback.core.joran.sanity.SanityCheckException;
@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_sanityCheck_Test {

    private TestJoranConfigurator configurator;

    private Model mockModel;

    /**
     * Concrete configurator used only for the test.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {

        // fields to capture the arguments passed to performCheck
        SanityChecker capturedSanityChecker;

        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // capture arguments for later assertions
            this.capturedSanityChecker = sc;
            this.capturedModel = model;
            // No further processing – we only want to verify the call.
        }

        // -----------------------------------------------------------------
        // Boiler‑plate implementations of the abstract members required by
        // JoranConfiguratorBase. They are intentionally empty because the
        // sanityCheck test does not depend on their behaviour.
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

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }
    }

    /**
     * Configurator that deliberately throws a pre‑configured exception from
     * {@code performCheck}. This allows us to verify that {@code sanityCheck}
     * propagates whatever exception the sanity checker may raise.
     */
    private static class ExceptionThrowingJoranConfigurator extends JoranConfiguratorBase<Object> {

        /**
         * Exception that should be thrown from {@code performCheck}.
         */
        RuntimeException exceptionToThrow;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            throw exceptionToThrow;
        }

        // Boiler‑plate abstract method implementations (no‑op)
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        }

        @Override
        public void buildModelInterpretationContext() {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestJoranConfigurator();
        mockModel = org.mockito.Mockito.mock(Model.class);
    }

    /**
     * Supplies the different exception instances required for the parameterized test.
     */
    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of(new NullPointerException("model is null")), Arguments.of(new IllegalStateException("circular reference detected")), Arguments.of(new ClassCastException("unexpected model class")), // If SanityCheckException were a checked exception we could wrap it,
        // but for this test we simply use a RuntimeException wrapper.
        Arguments.of(new RuntimeException(new IllegalArgumentException("illegal nested appender"))));
    }

    @Test
    void sanityCheck_invokesPerformCheckWithAppenderWithinAppenderSanityChecker() {
        // GIVEN – a mock Model (already prepared in @BeforeEach)
        // WHEN
        configurator.sanityCheck(mockModel);
        // THEN
        assertNotNull(configurator.capturedSanityChecker, "performCheck should have been called with a SanityChecker instance");
        assertTrue(configurator.capturedSanityChecker instanceof AppenderWithinAppenderSanityChecker, "The SanityChecker passed to performCheck must be an AppenderWithinAppenderSanityChecker");
        assertSame(mockModel, configurator.capturedModel, "The Model passed to performCheck must be the one supplied to sanityCheck");
    }

    /**
     * Null model should result in a NullPointerException (as defined by the original implementation).
     */
    @Test
    void sanityCheck_nullModel_throwsNullPointerException() {
        // GIVEN
        TestJoranConfigurator nullConfigurator = new TestJoranConfigurator();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullConfigurator.sanityCheck(null), "Calling sanityCheck with a null Model should raise NullPointerException");
    }

    /**
     * Parameterized test that verifies exception propagation from {@code performCheck}.
     *
     * <p>The JSON test specification lists four distinct exception types that may be
     * thrown by the underlying sanity checker. We simulate each by configuring an
     * {@link ExceptionThrowingJoranConfigurator} instance to throw the corresponding
     * exception when {@code performCheck} is invoked.
     */
    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("exceptionPropagationProvider")
    void sanityCheck_propagatesExceptions(RuntimeException exceptionToThrow) {
        // GIVEN
        ExceptionThrowingJoranConfigurator exceptionConfigurator = new ExceptionThrowingJoranConfigurator();
        exceptionConfigurator.exceptionToThrow = exceptionToThrow;
        Model model = Mockito.mock(Model.class);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(exceptionToThrow.getClass(), () -> exceptionConfigurator.sanityCheck(model), "sanityCheck should propagate the exception thrown by performCheck");
        assertSame(exceptionToThrow, thrown, "The propagated exception instance should be the same as the one thrown by performCheck");
    }

    /**
     * Null model should not cause an exception – the base implementation simply
     * forwards the null model to {@code performCheck}. This test verifies that
     * no unexpected exception is thrown.
     */
    @Test
    void sanityCheck_nullModel_doesNotThrow() {
        // GIVEN
        TestJoranConfigurator nullConfigurator = new TestJoranConfigurator();
        // WHEN / THEN
        assertDoesNotThrow(() -> nullConfigurator.sanityCheck(null), "Calling sanityCheck with a null Model should not throw an exception");
    }
}
