package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Fixed test for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 *
 * <p>The original test failed because {@code GenericXMLConfigurator} is abstract
 * and {@code Model} does not expose a {@code getNestedComponentRegistry()} method
 * that can be stubbed with Mockito. The fix uses a Mockito spy that calls real
 * methods for the abstract configurator and a tiny concrete {@code Model}
 * implementation that returns a supplied {@code DefaultNestedComponentRegistry}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_STest {

    /**
     * Minimal concrete {@code Model} implementation that only supplies a
     * {@link DefaultNestedComponentRegistry}. All other methods are implemented
     * as no‑ops or return {@code null} because they are not used by the method
     * under test.
     */
    private static class TestModel extends Model {
        private final DefaultNestedComponentRegistry registry;

        TestModel(DefaultNestedComponentRegistry registry) {
            this.registry = registry;
        }

        @Override
        public DefaultNestedComponentRegistry getNestedComponentRegistry() {
            return registry;
        }

        // -----------------------------------------------------------------
        // The following methods are required to satisfy the abstract contract
        // of {@code Model}. They are not relevant for this test, so they are
        // implemented with the simplest possible behaviour.
        // -----------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a configurator that calls real methods (the class
        // is abstract, so we let Mockito create a concrete subclass on the
        // fly).
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator =
                Mockito.mock(GenericXMLConfigurator.class, Mockito.CALLS_REAL_METHODS);
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // -----------------------------------------------------------------
        // Arrange – create a test model that returns a concrete registry.
        // -----------------------------------------------------------------
        DefaultNestedComponentRegistry expectedRegistry = new DefaultNestedComponentRegistry();
        Model testModel = new TestModel(expectedRegistry);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        configurator.registerSafeConfiguration(testModel);

        // -----------------------------------------------------------------
        // Assert – the configurator must have stored the supplied model.
        // -----------------------------------------------------------------
        Field modelField = GenericXMLConfigurator.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object actualModel = modelField.get(configurator);
        assertSame("The model should be stored inside the configurator", testModel, actualModel);

        // -----------------------------------------------------------------
        // Assert – the configurator must have stored the nested component
        // registry obtained from the model.
        // -----------------------------------------------------------------
        Field registryField = GenericXMLConfigurator.class.getDeclaredField("nestedComponentRegistry");
        registryField.setAccessible(true);
        Object actualRegistry = registryField.get(configurator);
        assertSame(
                "The nested component registry should be stored inside the configurator",
                expectedRegistry,
                actualRegistry);
    }
}
