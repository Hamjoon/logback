package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Test that {@link JoranConfiguratorBase#addElementSelectorAndActionAssociations(RuleStore)}
 * registers the expected element selectors, actions and transparent path parts.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected method we want to test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no‑op for this test
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // no‑op for this test
        }

        /** expose the protected method for the test */
        void invokeAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        // Arrange: a mock RuleStore that records all interactions
        RuleStore mockStore = mock(RuleStore.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the method under test
        configurator.invokeAddElementSelectorAndActionAssociations(mockStore);

        // Assert: verify that every expected selector/action pair was added
        InOrder inOrder = inOrder(mockStore);

        // element selectors + actions (order matters – it is the order in the source)
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/variable")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/property")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/substitutionProperty")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/import")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/timestamp")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/shutdownHook")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/sequenceNumberGenerator")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/serializeModel")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/define")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/evaluator")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/contextProperty")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/conversionRule")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/statusListener")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/appender")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/appender/appender-ref")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("configuration/newRule")), any());
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/param")), any());

        // if‑then‑else support
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/if")), any());
        inOrder.verify(mockStore).addTransparentPathPart("if");
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/if/then")), any());
        inOrder.verify(mockStore).addTransparentPathPart("then");
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/if/else")), any());
        inOrder.verify(mockStore).addTransparentPathPart("else");

        // sift support
        inOrder.verify(mockStore).addRule(eq(new ElementSelector("*/appender/sift")), any());
        inOrder.verify(mockStore).addTransparentPathPart("sift");

        // No further interactions should have occurred
        verifyNoMoreInteractions(mockStore);
    }
}
