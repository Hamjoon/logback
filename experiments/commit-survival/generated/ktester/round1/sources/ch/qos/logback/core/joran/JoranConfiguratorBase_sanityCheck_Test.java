package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import java.util.concurrent.atomic.AtomicInteger;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_sanityCheck_Test {

    /**
     * Concrete subclass used only for testing – all abstract methods are given no‑op implementations.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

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
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for this test
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }
    }

    /**
     * Subclass that overrides {@code performCheck} to count invocations.
     */
    private static class CounterConfigurator extends TestConfigurator {

        final AtomicInteger counter = new AtomicInteger(0);

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // simply count, do not delegate further
            counter.incrementAndGet();
        }
    }

    /**
     * Subclass that throws an {@link IllegalArgumentException} for a sentinel model.
     */
    private static class ExceptionConfigurator extends TestConfigurator {

        private final Model sentinel;

        ExceptionConfigurator(Model sentinel) {
            this.sentinel = sentinel;
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            if (model == sentinel) {
                throw new IllegalArgumentException("Invalid model supplied");
            }
        }
    }

    @Test
    void sanityCheck_delegatesToPerformCheckWithAppenderWithinAppenderSanityChecker() {
        // GIVEN
        Model mockModel = mock(Model.class);
        TestConfigurator realConfigurator = new TestConfigurator();
        // Spy the configurator so we can verify the protected performCheck call.
        TestConfigurator spyConfigurator = Mockito.spy(realConfigurator);
        // Stub performCheck – we only want to capture its arguments, not execute the real logic.
        doNothing().when(spyConfigurator).performCheck(any(), any());
        // WHEN
        spyConfigurator.sanityCheck(mockModel);
        // THEN
        // Capture the arguments passed to performCheck.
        ArgumentCaptor<SanityChecker> checkerCaptor = ArgumentCaptor.forClass(SanityChecker.class);
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);
        verify(spyConfigurator, times(1)).performCheck(checkerCaptor.capture(), modelCaptor.capture());
        // The sanity checker must be an instance of AppenderWithinAppenderSanityChecker.
        assertTrue(checkerCaptor.getValue() instanceof AppenderWithinAppenderSanityChecker, "Expected an AppenderWithinAppenderSanityChecker instance");
        // The model argument must be the same instance that was supplied.
        assertSame(mockModel, modelCaptor.getValue(), "The model passed to performCheck should be the one supplied to sanityCheck");
    }

    @Test
    void sanityCheck_delegatesWithNullModel() {
        // GIVEN
        Model nullModel = null;
        TestConfigurator realConfigurator = new TestConfigurator();
        TestConfigurator spyConfigurator = Mockito.spy(realConfigurator);
        doNothing().when(spyConfigurator).performCheck(any(), any());
        // WHEN
        spyConfigurator.sanityCheck(nullModel);
        // THEN
        ArgumentCaptor<SanityChecker> checkerCaptor = ArgumentCaptor.forClass(SanityChecker.class);
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);
        verify(spyConfigurator, times(1)).performCheck(checkerCaptor.capture(), modelCaptor.capture());
        assertTrue(checkerCaptor.getValue() instanceof AppenderWithinAppenderSanityChecker, "Expected an AppenderWithinAppenderSanityChecker instance");
        assertNull(modelCaptor.getValue(), "When null is supplied to sanityCheck, null must be forwarded to performCheck");
    }

    @Test
    void sanityCheck_callsOverriddenPerformCheckExactlyOnce() {
        // GIVEN
        Model mockModel = mock(Model.class);
        CounterConfigurator configurator = new CounterConfigurator();
        // WHEN
        configurator.sanityCheck(mockModel);
        // THEN
        assertEquals(1, configurator.counter.get(), "Even when performCheck is overridden, sanityCheck must invoke it exactly once");
    }

    @Test
    void sanityCheck_propagatesExceptionFromPerformCheck() {
        // GIVEN
        Model sentinelModel = mock(Model.class);
        ExceptionConfigurator configurator = new ExceptionConfigurator(sentinelModel);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.sanityCheck(sentinelModel), "sanityCheck should let exceptions from performCheck propagate");
        assertEquals("Invalid model supplied", thrown.getMessage());
    }
}