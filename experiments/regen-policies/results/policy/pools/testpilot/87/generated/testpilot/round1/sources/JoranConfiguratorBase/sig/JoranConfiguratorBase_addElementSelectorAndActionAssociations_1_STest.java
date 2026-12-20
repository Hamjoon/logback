package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected method
 * {@link JoranConfiguratorBase#addElementSelectorAndActionAssociations(RuleStore)}.
 */
public class JoranConfiguratorBase_addElementSelectorAndActionAssociations_1_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void exposeAddElementSelectorAndActionAssociations(RuleStore rs) {
            addElementSelectorAndActionAssociations(rs);
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        // Arrange: a mock RuleStore to capture the registrations performed by the method.
        RuleStore mockStore = Mockito.mock(RuleStore.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the method under test.
        configurator.exposeAddElementSelectorAndActionAssociations(mockStore);

        // Assert: verify that at least one expected selector/action pair was added.
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Object> actionCaptor = ArgumentCaptor.forClass(Object.class);

        // The configurator registers many rules; we only need to be sure that a known one is present.
        Mockito.verify(mockStore, Mockito.atLeastOnce())
               .addRule(selectorCaptor.capture(), actionCaptor.capture());

        boolean foundPropertyRule = false;
        for (int i = 0; i < selectorCaptor.getAllValues().size(); i++) {
            ElementSelector selector = selectorCaptor.getAllValues().get(i);
            Object action = actionCaptor.getAllValues().get(i);

            // The selector for a property element is "configuration/property".
            if ("configuration/property".equals(selector.getElementPath())) {
                // The associated action must be an instance of PropertyAction.
                assertThat(action, instanceOf(PropertyAction.class));
                foundPropertyRule = true;
                break;
            }
        }

        assertTrue("Expected selector 'configuration/property' with a PropertyAction to be registered",
                foundPropertyRule);
    }
}
