package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_19_STest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange – create configurator and inject a fresh SimpleRuleStore
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Replace the internal ruleStore with a known SimpleRuleStore instance
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        ruleStoreField.set(configurator, ruleStore);

        // Use a mock Model – the actual content is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // Act – invoke the method under test
        configurator.registerSafeConfiguration(mockModel);

        // Assert – the SimpleRuleStore must now contain at least one rule.
        // SimpleRuleStore keeps its rules in a private Map<ElementPath,Rule> called "rules".
        Field rulesMapField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementPath, ?> rulesMap = (Map<ElementPath, ?>) rulesMapField.get(ruleStore);

        assertNotNull("Internal rules map should not be null", rulesMap);
        assertTrue("registerSafeConfiguration should have added at least one rule",
                rulesMap.size() > 0);

        // Additionally verify that a rule exists for the empty (root) element path.
        RuleStore rs = (RuleStore) ruleStoreField.get(configurator);
        assertNotNull("RuleStore should still be present", rs);
        assertNotNull("A rule for the empty element path should be registered",
                rs.getRule(new ElementPath()));
    }
}
