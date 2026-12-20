package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PropertyWrapperForScripts_isDefined_3_SBTest {

    /**
     * A minimal {@link PropertyContainer} implementation that simply delegates to
     * {@link System#getProperty(String)}.  This is sufficient for the
     * {@link PropertyWrapperForScripts#isDefined(String)} test because the
     * wrapper ultimately falls back to {@link OptionHelper#propertyLookup(PropertyContainer, PropertyContainer, String)}.
     */
    private static final PropertyContainer SYSTEM_PROPERTY_CONTAINER = new PropertyContainer() {
        @Override
        public String getProperty(String key) {
            return System.getProperty(key);
        }

        @Override
        public void addProperty(String key, String value) {
            // no‑op – not needed for this test
        }

        @Override
        public void addProperty(String key, String value, boolean overwrite) {
            // no‑op – not needed for this test
        }

        @Override
        public void addProperties(Map<String, String> properties) {
            // no‑op – not needed for this test
        }

        @Override
        public void addProperties(Map<String, String> properties, boolean overwrite) {
            // no‑op – not needed for this test
        }

        @Override
        public void clear() {
            // no‑op – not needed for this test
        }

        @Override
        public boolean containsProperty(String key) {
            return System.getProperty(key) != null;
        }

        @Override
        public Set<String> getPropertyKeySet() {
            return System.getProperties().stringPropertyNames();
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            // Return an immutable copy of the current system properties
            return Collections.unmodifiableMap((Map) System.getProperties());
        }
    };

    @Test
    public void testIsDefined() {
        // Arrange: set a system property that the OptionHelper will be able to find
        final String definedKey = "propertywrapperforscripts.test.defined";
        final String definedValue = "someValue";
        System.setProperty(definedKey, definedValue);

        // PropertyWrapperForScripts expects a non‑null PropertyContainer.
        // We pass the minimal container defined above; the second container can stay null.
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts(SYSTEM_PROPERTY_CONTAINER, null);

        try {
            // Act & Assert: the key we set should be reported as defined
            assertTrue("Expected key to be defined", wrapper.isDefined(definedKey));

            // Act & Assert: a key that has not been set should be reported as not defined
            String undefinedKey = "propertywrapperforscripts.test.undefined";
            assertFalse("Expected key to be undefined", wrapper.isDefined(undefinedKey));
        } finally {
            // Cleanup: remove the system property to avoid side‑effects on other tests
            System.clearProperty(definedKey);
        }
    }
}
