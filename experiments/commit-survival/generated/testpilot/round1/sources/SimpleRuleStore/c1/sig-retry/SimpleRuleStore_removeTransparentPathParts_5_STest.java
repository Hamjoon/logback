package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SimpleRuleStore#removeTransparentPathParts(ElementPath)}.
 *
 * The original test used constructors and methods that are not part of the
 * public API of the Logback version used in the kata.  This fixed version
 * creates the required objects via the public {@link ContextBase} constructor
 * and accesses the package‑private {@code ElementPath} API through reflection.
 */
public class SimpleRuleStore_removeTransparentPathParts_5_STest {

    /**
     * Helper that adds an element to an {@link ElementPath} using reflection.
     * The {@code ElementPath} class in the exercised Logback version provides
     * either {@code addElement(String)} or {@code addElement(String, int)}.
     */
    private void addElement(ElementPath path, String element) throws Exception {
        // try the simple one‑argument version first
        try {
            Method m = ElementPath.class.getDeclaredMethod("addElement", String.class);
            m.setAccessible(true);
            m.invoke(path, element);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall‑back to the two‑argument version (the second argument is the line number)
        }
        Method m = ElementPath.class.getDeclaredMethod("addElement", String.class, int.class);
        m.setAccessible(true);
        m.invoke(path, element, 0);
    }

    /**
     * Retrieves the internal {@code List<String>} that represents the element
     * path.  The field is called {@code elementPath} in the Logback source.
     */
    @SuppressWarnings("unchecked")
    private List<String> getPathList(ElementPath path) throws Exception {
        Field f = ElementPath.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        return (List<String>) f.get(path);
    }

    @Test
    public void testRemoveTransparentPathParts() throws Exception {
        // Arrange: create a rule store with a dummy Context and declare transparent parts
        SimpleRuleStore ruleStore = new SimpleRuleStore(new ContextBase());
        ruleStore.addTransparentPathPart("transparent");
        ruleStore.addTransparentPathPart("skip");

        // Build an ElementPath that contains both transparent and non‑transparent parts
        ElementPath original = new ElementPath();
        addElement(original, "root");
        addElement(original, "transparent");
        addElement(original, "child");
        addElement(original, "skip");
        addElement(original, "leaf");

        // Act: invoke the method under test
        ElementPath filtered = ruleStore.removeTransparentPathParts(original);

        // Assert: the returned path should have the transparent parts removed
        List<String> expected = Arrays.asList("root", "child", "leaf");
        assertThat(getPathList(filtered), is(expected));

        // Additionally, ensure the original path is left untouched
        List<String> originalExpected = Arrays.asList("root", "transparent", "child", "skip", "leaf");
        assertThat(getPathList(original), is(originalExpected));
    }
}
