package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Subclass to expose the protected method
        class TestConfigurator extends GenericXMLConfigurator {
            void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
                addDefaultNestedComponentRegistryRules(registry);
            }
        }

        TestConfigurator configurator = new TestConfigurator();

        // Prepare a registry with an empty SimpleRuleStore
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        registry.setRuleStore(ruleStore);

        // Verify the rule store is initially empty
        assertTrue("Pre‑condition: rule store should be empty", ruleStore.getAllRules().isEmpty());

        // Call the method under test
        configurator.invokeAddDefaultNestedComponentRegistryRules(registry);

        // Verify that the rule store is still empty (method does nothing by default)
        assertTrue("Post‑condition: rule store should remain empty after invocation", ruleStore.getAllRules().isEmpty());
    }
}
