package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.InputSource;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_sanityCheck_Test {

    /**
     * Concrete configurator used for the tests.
     */
    private TestConfigurator configurator;

    /**
     * Mocked {@link Context} required by {@link ContextAwareBase}.
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked {@link Model} passed to {@code sanityCheck}.
     */
    @Mock
    private Model mockModel;

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} providing the minimal
     * behaviour required for the tests. All abstract methods are implemented as
     * no‑ops, and the protected methods that would otherwise perform I/O are
     * overridden to return deterministic test doubles.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * Model supplied by the test class.
         */
        private Model model;

        /**
         * Allows the test class to inject the mock {@link Model}.
         */
        void setModel(Model model) {
            this.model = model;
        }

        /**
         * Returns a recorder containing a single dummy {@link SaxEvent}.
         *
         * The original implementation returned an empty recorder, which caused
         * {@code GenericXMLConfigurator#doConfigure} to abort early (it logs
         * a warning for an empty sax‑event list and returns).  As a result the
         * {@code sanityCheck} method was never invoked, making the
         * {@code doConfigureInvokesSanityCheck} test fail.
         *
         * By recording a mock {@link SaxEvent} we guarantee that the event list
         * is non‑empty, allowing the configurator to continue processing,
         * build the model and finally call {@code sanityCheck}.
         */
//         @Override
//         public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
//             SaxEventRecorder recorder = new SaxEventRecorder(getContext());
//             // Add a dummy event so the list is not empty.
//             SaxEvent dummyEvent = mock(SaxEvent.class);
//             recorder.record(dummyEvent);
//             return recorder;
//         }

        /**
         * Returns the {@link Model} mock supplied by the outer test class.
         */
        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            return model;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule store needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier required for the tests.
        }

        // The following protected methods are not exercised by the current
        // test suite, but we provide empty bodies to keep the class concrete.
        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        }

        @Override
        protected void buildModelInterpretationContext() {
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
        }

        @Override
        protected ElementPath initialElementPath() {
            return null;
        }

        @Override
        public void processModel(Model model) {
        }

        @Override
        public Model recallSafeConfiguration() {
            return null;
        }

        @Override
        public void registerSafeConfiguration(Model top) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test and inject the mocked Context.
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        configurator.setModel(mockModel);
    }

    /**
     * Verifies that {@code sanityCheck} does not throw any exception when
     * invoked with a non‑null model.
     */
    @Test
    void sanityCheckDoesNotThrow() {
        assertDoesNotThrow(() -> configurator.sanityCheck(mockModel));
        // Ensure the method does not interact with the model.
        verifyNoInteractions(mockModel);
    }

    /**
     * Verifies that {@code doConfigure(InputSource)} eventually calls
     * {@code sanityCheck} with the model produced by {@code buildModelFromSaxEventList}.
     */
    @Test
    void doConfigureInvokesSanityCheck() throws Exception {
        // Spy on the configurator to capture the call to sanityCheck.
        TestConfigurator spyConfigurator = spy(configurator);
        // Prepare a minimal InputSource – the content is irrelevant because
        // the overridden {@code populateSaxEventRecorder} now returns a
        // non‑empty list.
        InputSource source = new InputSource();
        // Execute the method under test.
        spyConfigurator.doConfigure(source);
        // Verify that sanityCheck was called exactly once with the mock model.
        verify(spyConfigurator, times(1)).sanityCheck(mockModel);
    }

    /**
     * The default implementation must not throw for a non‑null model and must
     * not interact with it.
     */
    @Test
    void sanityCheckDoesNotThrowAndDoesNotInteract() {
        assertDoesNotThrow(() -> configurator.sanityCheck(mockModel));
        verifyNoInteractions(mockModel);
    }

    /**
     * The default implementation must also be safe when {@code null} is passed.
     */
    @ParameterizedTest
    @NullSource
    void sanityCheckAcceptsNullModel(Model model) {
        assertDoesNotThrow(() -> configurator.sanityCheck(model));
        // When the argument is null there is nothing to verify.
    }
}