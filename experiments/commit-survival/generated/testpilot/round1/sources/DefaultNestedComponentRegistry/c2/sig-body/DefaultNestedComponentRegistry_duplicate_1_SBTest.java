package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 */
public class DefaultNestedComponentRegistry_duplicate_1_SBTest {

    @SuppressWarnings("unchecked")
    private Map<String, String> getDefaultComponentMap(DefaultNestedComponentRegistry registry) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField("defaultComponentMap");
        f.setAccessible(true);
        return (Map<String, String>) f.get(registry);
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> getTagToClassMap(DefaultNestedComponentRegistry registry) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
        f.setAccessible(true);
        return (Map<String, String>) f.get(registry);
    }

    @Test
    public void testDuplicate() throws Exception {
        // Arrange: create two registries and populate their internal maps via reflection
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        Map<String, String> reg1DefaultMap = getDefaultComponentMap(reg1);
        Map<String, String> reg1TagMap = getTagToClassMap(reg1);
        Map<String, String> reg2DefaultMap = getDefaultComponentMap(reg2);
        Map<String, String> reg2TagMap = getTagToClassMap(reg2);

        reg1DefaultMap.put("comp1", "class1");
        reg1TagMap.put("tag1", "classTag1");

        reg2DefaultMap.put("comp2", "class2");
        reg2TagMap.put("tag2", "classTag2");

        // Act: duplicate reg2 into reg1
        reg1.duplicate(reg2);

        // Assert: reg1 now contains entries from both registries
        assertThat(reg1DefaultMap, Matchers.hasEntry("comp1", "class1"));
        assertThat(reg1DefaultMap, Matchers.hasEntry("comp2", "class2"));
        assertThat(reg1TagMap, Matchers.hasEntry("tag1", "classTag1"));
        assertThat(reg1TagMap, Matchers.hasEntry("tag2", "classTag2"));

        // Assert: reg2 remains unchanged
        assertThat(reg2DefaultMap, Matchers.aMapWithSize(1));
        assertThat(reg2DefaultMap, Matchers.hasEntry("comp2", "class2"));
        assertThat(reg2TagMap, Matchers.aMapWithSize(1));
        assertThat(reg2TagMap, Matchers.hasEntry("tag2", "classTag2"));
    }
}
