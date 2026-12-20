package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SBDTest {

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * required because the class is abstract in the version under test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No rules needed for this test.
        }
    }

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // Create a mock Model instance to register
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Retrieve the key used by GenericXMLConfigurator via reflection
        Field keyField = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        keyField.setAccessible(true);
        String safeConfigKey = (String) keyField.get(null);

        // Assert: the model is stored in the context under the expected key
        Object stored = context.getObject(safeConfigKey);
        assertSame("The stored model should be the same instance that was registered",
                mockModel, stored);
    }
}
