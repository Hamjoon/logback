package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_19_STest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for the test – the only abstract method is {@code buildModel},
     * which we simply stub out with a Mockito mock.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected Model buildModel(InputStream inputStream) throws Exception {
            // The actual model content is irrelevant for this test.
            return Mockito.mock(Model.class);
        }
    }

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create configurator and inject a fresh SimpleRuleStore
        // -----------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // Mock Context – required by both the configurator and SimpleRuleStore
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Replace the internal ruleStore with a known SimpleRuleStore instance
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);
        Field ruleStoreField = GenericXMLConfigurator.class.getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        ruleStoreField.set(configurator, ruleStore);

        // Use a mock Model – the actual content is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        configurator.registerSafeConfiguration(mockModel);

        // -----------------------------------------------------------------
        // Assert – the SimpleRuleStore must now contain at least one rule.
        // -----------------------------------------------------------------
        Field rulesMapField = SimpleRuleStore.class.getDeclaredField("rules");
        rulesMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementPath, ?> rulesMap = (Map<ElementPath, ?>) rulesMapField.get(ruleStore);

        assertNotNull("Internal rules map should not be null", rulesMap);
        assertTrue("registerSafeConfiguration should have added at least one rule",
                rulesMap.size() > 0);

        // Additionally verify that a rule exists for the empty (root) element path.
        assertNotNull("A rule for the empty element path should be registered",
                ruleStore.getRule(new ElementPath()));
    }
}
