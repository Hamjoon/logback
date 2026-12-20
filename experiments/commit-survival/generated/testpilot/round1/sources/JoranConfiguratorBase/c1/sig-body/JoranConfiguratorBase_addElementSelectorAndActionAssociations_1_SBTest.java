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
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.ThenAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.ElseAction;
import ch.qos.logback.core.joran.action.IfAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Test for {@link JoranConfiguratorBase#addElementSelectorAndActionAssociations(RuleStore)}.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_SBTest {

    /**
     * Sub‑class that exposes the protected method for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void invokeAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        // Arrange
        RuleStore mockRuleStore = mock(RuleStore.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act
        configurator.invokeAddElementSelectorAndActionAssociations(mockRuleStore);

        // Assert – verify the number of rule registrations
        verify(mockRuleStore, times(21)).addRule(any(ElementSelector.class), any());

        // Assert – verify the number of transparent path part registrations
        verify(mockRuleStore, times(4)).addTransparentPathPart(anyString());

        // Specific selector → action checks
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/variable")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/property")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/substitutionProperty")), any());

        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/import")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/timestamp")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/shutdownHook")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/sequenceNumberGenerator")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/serializeModel")), any());

        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/define")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/evaluator")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/contextProperty")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/conversionRule")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/statusListener")), any());

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/appender")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/appender/appender-ref")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/newRule")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/param")), any());

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if/then")), any());
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if/else")), any());

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/appender/sift")), any());

        // Transparent path parts
        verify(mockRuleStore).addTransparentPathPart("if");
        verify(mockRuleStore).addTransparentPathPart("then");
        verify(mockRuleStore).addTransparentPathPart("else");
        verify(mockRuleStore).addTransparentPathPart("sift");

        // Additional sanity: capture a few factories and ensure they create the expected action class
        ArgumentCaptor<java.util.function.Supplier> factoryCaptor = ArgumentCaptor.forClass(java.util.function.Supplier.class);
        verify(mockRuleStore, atLeastOnce()).addRule(any(ElementSelector.class), factoryCaptor.capture());

        // Example: the factory for "*/if" should produce an IfAction instance
        for (int i = 0; i < factoryCaptor.getAllValues().size(); i++) {
            java.util.function.Supplier<?> factory = factoryCaptor.getAllValues().get(i);
            Object action = factory.get();
            // The action classes are all subclasses of ch.qos.logback.core.joran.action.ActionBase,
            // but we only need to ensure they are not null and belong to the expected package.
            assertNotNull("Factory produced null action", action);
            assertThat(action.getClass().getPackage().getName(), startsWith("ch.qos.logback.core.joran.action"));
        }
    }
}
