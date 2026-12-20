package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyWrapperForScripts#isDefined(String)}.
 */
public class PropertyWrapperForScripts_isDefined_3_SBTest {

    /**
     * Verifies that {@code isDefined} returns {@code true} when the key is present in the
     * local {@link PropertyContainer} and {@code false} when the key is absent from both
     * local and context containers.
     */
    @Test
    public void testIsDefined() throws Exception {
        // --- arrange ---------------------------------------------------------

        // stub PropertyContainer that simply returns values from a map
        class StubPropertyContainer implements PropertyContainer {
            private final Map<String, String> map;

            StubPropertyContainer(Map<String, String> map) {
                this.map = map;
            }

            @Override
            public String getProperty(String key) {
                return map.get(key);
            }

            @Override
            public void addProperty(String key, String value) {
                // no‑op for this test
            }

            @Override
            public void addProperty(String key, String value, boolean overwrite) {
                // no‑op for this test
            }

            @Override
            public Map<String, String> getCopyOfPropertyMap() {
                return new HashMap<>(map);
            }

            @Override
            public Set<String> getPropertyKeys() {
                return map.keySet();
            }
        }

        // local container contains the key "presentKey"
        Map<String, String> localMap = new HashMap<>();
        localMap.put("presentKey", "someValue");
        PropertyContainer local = new StubPropertyContainer(localMap);

        // context container is empty
        PropertyContainer context = new StubPropertyContainer(new HashMap<>());

        // create the wrapper instance (uses the default constructor)
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

        // inject the stub containers via reflection (fields are named "local" and "context")
        Field localField = PropertyWrapperForScripts.class.getDeclaredField("local");
        localField.setAccessible(true);
        localField.set(wrapper, local);

        Field contextField = PropertyWrapperForScripts.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(wrapper, context);

        // --- act & assert -----------------------------------------------------

        // key defined in the local container → should be true
        assertTrue("Key present in local container must be reported as defined",
                wrapper.isDefined("presentKey"));

        // key not defined anywhere → should be false
        assertFalse("Undefined key must be reported as not defined",
                wrapper.isDefined("absentKey"));
    }
}
