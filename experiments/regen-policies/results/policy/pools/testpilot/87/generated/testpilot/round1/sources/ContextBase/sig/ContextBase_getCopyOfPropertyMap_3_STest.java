package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link ContextBase#getCopyOfPropertyMap()}.
 */
public class ContextBase_getCopyOfPropertyMap_3_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a ContextBase and add a couple of properties.
        ContextBase context = new ContextBase();
        context.putProperty("alpha", "A");
        context.putProperty("beta", "B");

        // Act: obtain a copy of the internal property map.
        Map<String, String> copy1 = context.getCopyOfPropertyMap();

        // Assert: the copy is not null and contains the properties we added.
        assertNotNull(copy1);
        assertThat(copy1, Matchers.hasEntry("alpha", "A"));
        assertThat(copy1, Matchers.hasEntry("beta", "B"));

        // The returned map must be a *copy*, not the internal map itself.
        // Changing the copy must not affect the context's property map.
        copy1.put("gamma", "C");
        assertNull("Modifying the copy must not affect the context",
                context.getProperty("gamma"));

        // A second call must return a new map instance (i.e., not the same object).
        Map<String, String> copy2 = context.getCopyOfPropertyMap();
        assertNotSame("Each call should return a fresh copy", copy1, copy2);
        // The second copy must not contain the entry we added only to the first copy.
        assertFalse("The second copy must not contain modifications made to the first copy",
                copy2.containsKey("gamma"));

        // Verify that the original properties are still present in the second copy.
        assertThat(copy2, Matchers.hasEntry("alpha", "A"));
        assertThat(copy2, Matchers.hasEntry("beta", "B"));
    }
}
