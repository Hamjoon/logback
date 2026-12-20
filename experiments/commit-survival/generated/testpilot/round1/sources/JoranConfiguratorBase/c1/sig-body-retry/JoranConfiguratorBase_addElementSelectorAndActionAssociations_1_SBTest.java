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
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.startsWith;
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

        // Assert – verify the number of rule registrations (Supplier‑based overload)
        verify(mockRuleStore, times(21))
                .addRule(any(ElementSelector.class), any(Supplier.class));

        // Assert – verify the number of transparent path part registrations
        verify(mockRuleStore, times(4)).addTransparentPathPart(anyString());

        // Specific selector → action checks (use Supplier matcher to avoid overload ambiguity)
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/variable")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/property")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/substitutionProperty")), any(Supplier.class));

        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/import")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/timestamp")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/shutdownHook")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/sequenceNumberGenerator")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/serializeModel")), any(Supplier.class));

        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/define")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/evaluator")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/contextProperty")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/conversionRule")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/statusListener")), any(Supplier.class));

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/appender")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/appender/appender-ref")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("configuration/newRule")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/param")), any(Supplier.class));

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if/then")), any(Supplier.class));
        verify(mockRuleStore).addRule(eq(new ElementSelector("*/if/else")), any(Supplier.class));

        verify(mockRuleStore).addRule(eq(new ElementSelector("*/appender/sift")), any(Supplier.class));

        // Transparent path parts
        verify(mockRuleStore).addTransparentPathPart("if");
        verify(mockRuleStore).addTransparentPathPart("then");
        verify(mockRuleStore).addTransparentPathPart("else");
        verify(mockRuleStore).addTransparentPathPart("sift");

        // Additional sanity: capture a few factories and ensure they create the expected action class
        ArgumentCaptor<Supplier> factoryCaptor = ArgumentCaptor.forClass(Supplier.class);
        verify(mockRuleStore, atLeastOnce()).addRule(any(ElementSelector.class), factoryCaptor.capture());

        // Example: the factory for "*/if" should produce an IfAction instance (or any action from the expected package)
        for (Supplier<?> factory : factoryCaptor.getAllValues()) {
            Object action = factory.get();
            assertNotNull("Factory produced null action", action);
            assertThat(action.getClass().getPackage().getName(), startsWith("ch.qos.logback.core.joran.action"));
        }
    }
}
