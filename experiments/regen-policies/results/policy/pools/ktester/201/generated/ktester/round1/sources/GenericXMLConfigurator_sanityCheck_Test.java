package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_sanityCheck_Test {

    /**
     * Spy of the concrete configurator so that we can verify protected logging calls.
     */
    @InjectMocks
    TestConfigurator configurator;

    /**
     * Mocked model – the actual content is irrelevant for the current implementation.
     */
    @Mock
    Model mockModel;

    /**
     * Concrete subclass exposing the protected {@code sanityCheck} method.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for testing
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for testing
        }

        /**
         * Public wrapper used by the test class.
         */
        public void invokeSanityCheck(Model model) {
            sanityCheck(model);
        }
    }

    /**
     * A minimal concrete {@link Model} implementation used for the
     * {@code sanityCheck_simpleModel} test case.  The real {@code Model}
     * class is abstract; extending it with an empty body is sufficient
     * for compilation because the method under test does not interact with
     * any of its behaviour.
     */
    static class SimpleModel extends Model {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the spy; Mockito will inject the @Mock fields automatically.
        configurator = spy(new TestConfigurator());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(configurator);
    }

    /**
     * Helper that asserts the configurator did not emit any log messages.
     */
    private void verifyNoLogging() {
        verify(configurator, never()).addError(anyString());
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
        verify(configurator, never()).addWarn(anyString());
        verify(configurator, never()).addInfo(anyString());
    }

    @Test
    @DisplayName("sanityCheck does not log errors or warnings for a normal model")
    void sanityCheckDoesNotLogErrorsOrWarnings() {
        // When
        configurator.invokeSanityCheck(mockModel);
        // Then – verify that none of the ContextAwareBase logging helpers were called.
        verify(configurator, never()).addError(anyString());
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
        verify(configurator, never()).addWarn(anyString());
        verify(configurator, never()).addInfo(anyString());
    }

    @Test
    @DisplayName("sanityCheck tolerates a null model without throwing")
    void sanityCheckAcceptsNullModel() {
        // When / Then – simply ensure no exception propagates.
        assertDoesNotThrow(() -> configurator.invokeSanityCheck(null));
        // And still no logging should have happened.
        verify(configurator, never()).addError(anyString());
        verify(configurator, never()).addWarn(anyString());
    }

    @Test
    @DisplayName("sanityCheck does not log or throw for a minimal concrete Model")
    void sanityCheckWithSimpleModel() {
        Model simpleModel = new SimpleModel();
        // The method should complete without throwing.
        assertDoesNotThrow(() -> configurator.invokeSanityCheck(simpleModel));
        // Verify that no logging took place.
        verifyNoLogging();
    }

    @Test
    @DisplayName("sanityCheck tolerates a Mockito mock Model without side‑effects")
    void sanityCheckWithMockModel() {
        // mockModel is injected by Mockito; it represents a fully‑featured mock.
        assertDoesNotThrow(() -> configurator.invokeSanityCheck(mockModel));
        // Ensure the configurator stayed silent.
        verifyNoLogging();
    }

    @Test
    @DisplayName("sanityCheck can be invoked repeatedly on the same Model")
    void sanityCheckMultipleInvocations() {
        Model simpleModel = new SimpleModel();
        // Invoke three times in a row.
        for (int i = 0; i < 3; i++) {
            assertDoesNotThrow(() -> configurator.invokeSanityCheck(simpleModel));
        }
        // Still no logging should have been produced.
        verifyNoLogging();
    }
}
