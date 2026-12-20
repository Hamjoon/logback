package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link MockInitialContextFactory#initialize()}.
 */
public class MockInitialContextFactory_initialize_1_STest {

    @Test
    public void testInitialize() {
        // Preserve the original value of the system property so we can restore it later.
        final String propertyName = javax.naming.Context.INITIAL_CONTEXT_FACTORY;
        final String originalValue = System.getProperty(propertyName);

        try {
            // Ensure the property is cleared before the test to avoid false positives.
            System.clearProperty(propertyName);

            // Call the method under test.
            MockInitialContextFactory.initialize();

            // Verify that the property has been set to the fully‑qualified name of the factory class.
            String expected = MockInitialContextFactory.class.getName();
            String actual = System.getProperty(propertyName);
            assertNotNull("System property should be set after initialize()", actual);
            assertEquals("System property should point to MockInitialContextFactory", expected, actual);
        } finally {
            // Restore the original system property value to avoid side‑effects on other tests.
            if (originalValue != null) {
                System.setProperty(propertyName, originalValue);
            } else {
                System.clearProperty(propertyName);
            }
        }
    }
}
