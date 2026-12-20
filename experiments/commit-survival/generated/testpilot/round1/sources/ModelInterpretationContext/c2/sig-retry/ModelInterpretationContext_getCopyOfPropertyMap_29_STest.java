package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ModelInterpretationContext#getCopyOfPropertyMap()}.
 */
public class ModelInterpretationContext_getCopyOfPropertyMap_29_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a context and a ModelInterpretationContext, then add a property.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // ModelInterpretationContext does not expose an addProperty method directly.
        // Properties are stored in the underlying Context, so we add them there.
        mic.getContext().putProperty("key1", "value1");
        mic.getContext().putProperty("key2", "value2");

        // Act: obtain a copy of the property map.
        Map<String, String> copy1 = mic.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries.
        assertThat(copy1, Matchers.hasEntry("key1", "value1"));
        assertThat(copy1, Matchers.hasEntry("key2", "value2"));
        // The returned map must be a different instance from the internal map.
        assertNotSame("Returned map should be a copy, not the original map", copy1, mic.getCopyOfPropertyMap());

        // Modify the returned map and verify that the internal state of ModelInterpretationContext is unchanged.
        copy1.put("newKey", "newValue");
        Map<String, String> copy2 = mic.getCopyOfPropertyMap();
        assertFalse("Internal map must not contain the newly added entry", copy2.containsKey("newKey"));
        // Also verify that the original entries are still present.
        assertThat(copy2, Matchers.hasEntry("key1", "value1"));
        assertThat(copy2, Matchers.hasEntry("key2", "value2"));
    }
}
