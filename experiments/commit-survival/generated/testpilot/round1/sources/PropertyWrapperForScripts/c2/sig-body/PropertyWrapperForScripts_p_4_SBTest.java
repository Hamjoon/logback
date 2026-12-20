package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyWrapperForScripts_p_4_SBTest {

    @Test
    public void testP() {
        // Create an anonymous subclass that overrides the protected property method
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts() {
            @Override
            protected String property(String key) {
                // Simple deterministic behavior for testing
                return key == null ? null : "value-" + key;
            }
        };

        // Normal key
        String result = wrapper.p("myKey");
        assertEquals("value-myKey", result);

        // Null key should propagate null (as defined in the overridden method)
        assertNull(wrapper.p(null));
    }
}
