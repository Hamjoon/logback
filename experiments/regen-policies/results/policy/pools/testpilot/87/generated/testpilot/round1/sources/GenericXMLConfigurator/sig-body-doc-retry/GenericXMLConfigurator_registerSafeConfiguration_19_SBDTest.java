package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SBDTest {

    // The key used by GenericXMLConfigurator to store the safe configuration.
    // It is defined as a protected static constant in the class, so we use the
    // literal value here to avoid visibility issues.
    private static final String SAFE_JORAN_CONFIGURATION_KEY = "SAFE_JORAN_CONFIGURATION";

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a configurator with a real Context implementation.
        // JoranConfigurator is a concrete subclass of GenericXMLConfigurator.
        Context context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // First model registration
        Model firstModel = Mockito.mock(Model.class);
        configurator.registerSafeConfiguration(firstModel);

        // Verify that the model is stored under the safe‑configuration key
        Object storedFirst = context.getObject(SAFE_JORAN_CONFIGURATION_KEY);
        assertThat("First model should be stored as safe configuration",
                storedFirst, Matchers.sameInstance(firstModel));

        // Second model registration (should replace the previous one)
        Model secondModel = Mockito.mock(Model.class);
        configurator.registerSafeConfiguration(secondModel);

        // Verify that the new model replaced the old one
        Object storedSecond = context.getObject(SAFE_JORAN_CONFIGURATION_KEY);
        assertThat("Second model should replace the previous safe configuration",
                storedSecond, Matchers.sameInstance(secondModel));
        assertNotSame("Stored object should not be the first model after replacement",
                firstModel, storedSecond);
    }
}
