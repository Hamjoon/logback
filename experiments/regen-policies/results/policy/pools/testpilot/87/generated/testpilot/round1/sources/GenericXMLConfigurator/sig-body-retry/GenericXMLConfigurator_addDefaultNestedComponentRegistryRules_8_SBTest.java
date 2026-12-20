package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() throws Exception {
        // Subclass to expose the protected method and satisfy the abstract contract
        class TestConfigurator extends GenericXMLConfigurator {
            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // No‑op – not needed for this test
            }

            void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
                addDefaultNestedComponentRegistryRules(registry);
            }
        }

        TestConfigurator configurator = new TestConfigurator();

        // Prepare a registry with an empty SimpleRuleStore
        ContextBase context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry(ruleStore);

        // Verify the rule store is initially empty (use reflection to stay compatible with API changes)
        Method getAllRulesMethod = ruleStore.getClass().getMethod("getAllRules");
        @SuppressWarnings("unchecked")
        Map<String, ?> before = (Map<String, ?>) getAllRulesMethod.invoke(ruleStore);
        assertTrue("Pre‑condition: rule store should be empty", before.isEmpty());

        // Call the method under test
        configurator.invokeAddDefaultNestedComponentRegistryRules(registry);

        // Verify that the rule store is still empty after invocation
        @SuppressWarnings("unchecked")
        Map<String, ?> after = (Map<String, ?>) getAllRulesMethod.invoke(ruleStore);
        assertTrue("Post‑condition: rule store should remain empty after invocation", after.isEmpty());
    }
}
