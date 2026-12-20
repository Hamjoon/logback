package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.*;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addElementSelectorAndActionAssociations_Test {

    /**
     * Mocked RuleStore that will receive the rule registrations.
     */
    @Mock
    RuleStore ruleStore;

    /**
     * Concrete configurator used only for exercising the protected method.
     */
    TestConfigurator configurator;

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that provides
     * no‑op implementations for the abstract members. This allows us to invoke the
     * protected {@code addElementSelectorAndActionAssociations} method in a
     * test context.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No model handlers needed for this unit test.
        }

        @Override
        public void buildModelInterpretationContext() {
            // No‑op.
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            return null;
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // No‑op.
        }

        @Override
        protected void sanityCheck(Model topModel) {
            // No‑op.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op.
        }

        /**
         * Exposes the protected method so the test can call it directly.
         */
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test.
        configurator = new TestConfigurator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(ruleStore);
    }

    @Test
    void addElementSelectorAndActionAssociations_registersAllExpectedRulesAndTransparentParts() {
        // WHEN
        configurator.addElementSelectorAndActionAssociations(ruleStore);
        // THEN – verify rule registrations
        verify(ruleStore).addRule(eq(new ElementSelector("*/variable")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/property")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/substitutionProperty")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/import")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/timestamp")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/shutdownHook")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/sequenceNumberGenerator")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/serializeModel")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/define")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/evaluator")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/contextProperty")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/conversionRule")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/statusListener")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/appender")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/appender/appender-ref")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("configuration/newRule")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/param")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/if")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/if/then")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/if/else")), any(Supplier.class));
        verify(ruleStore).addRule(eq(new ElementSelector("*/appender/sift")), any(Supplier.class));
        // THEN – verify transparent path parts
        verify(ruleStore).addTransparentPathPart("if");
        verify(ruleStore).addTransparentPathPart("then");
        verify(ruleStore).addTransparentPathPart("else");
        verify(ruleStore).addTransparentPathPart("sift");
        // Ensure no unexpected interactions.
        verifyNoMoreInteractions(ruleStore);
    }
}
