package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;

/**
 * Tests for {@link ElementSelector#getPrefixMatchLength(ElementPath)}.
 * The test creates selector and path instances via reflection to
 * inject the internal list that stores the selector/path parts.
 * The field name differs between Logback versions (it may be called
 * {@code partList} or {@code parts}), so the helper tries both.
 */
public class ElementSelector_getPrefixMatchLength_4_SBDTest {

    /**
     * Sets the internal list that holds the selector/path parts.
     * Works for both possible field names used by Logback.
     */
    private static final BiConsumer<Object, List<String>> setPartList = (obj, list) -> {
        try {
            Field f;
            try {
                // First try the name used in newer Logback versions.
                f = obj.getClass().getDeclaredField("partList");
            } catch (NoSuchFieldException e) {
                // Fallback to the older name.
                f = obj.getClass().getDeclaredField("parts");
            }
            f.setAccessible(true);
            f.set(obj, list);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    };

    @Test
    public void testGetPrefixMatchLength() throws Exception {
        // ---- Scenario 1: normal matching ----
        ElementSelector selector = new ElementSelector();               // default ctor
        setPartList.accept(selector, Arrays.asList("configuration", "appender", "file"));
        ElementPath path = new ElementPath();                           // default ctor
        setPartList.accept(path, Arrays.asList("configuration", "appender", "console"));
        // Expected prefix match: "configuration" and "appender" → length 2
        assertEquals(2, selector.getPrefixMatchLength(path));

        // ---- Scenario 2: full match (identical lists) ----
        setPartList.accept(path, Arrays.asList("configuration", "appender", "file"));
        assertEquals(3, selector.getPrefixMatchLength(path));

        // ---- Scenario 3: no common prefix ----
        setPartList.accept(path, Arrays.asList("logger", "level"));
        assertEquals(0, selector.getPrefixMatchLength(path));

        // ---- Scenario 4: selector longer than path ----
        setPartList.accept(path, Arrays.asList("configuration"));
        assertEquals(1, selector.getPrefixMatchLength(path));

        // ---- Scenario 5: either side empty ----
        setPartList.accept(selector, Arrays.asList());                  // empty selector
        setPartList.accept(path, Arrays.asList("anything"));
        assertEquals(0, selector.getPrefixMatchLength(path));

        setPartList.accept(selector, Arrays.asList("a", "b"));
        setPartList.accept(path, Arrays.asList());                     // empty path
        assertEquals(0, selector.getPrefixMatchLength(path));

        // ---- Scenario 6: null argument ----
        setPartList.accept(selector, Arrays.asList("a"));
        assertEquals(0, selector.getPrefixMatchLength(null));
    }
}
