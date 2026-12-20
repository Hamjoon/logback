package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed version of {@code SimpleRuleStore_prefixMatch_8_SBTest}.
 *
 * <p>The original test failed because:
 *
 * <ul>
 *   <li>{@link SimpleRuleStore} requires a {@link Context} argument in its constructor.</li>
 *   <li>{@link ElementPath} does not expose a public {@code addElement(String)} method in the
 *       version of Logback used for the kata, so the test had to build the path via reflection.</li>
 * </ul>
 *
 * <p>This version supplies a mocked {@code Context} and creates {@code ElementPath}
 * instances by directly populating the internal {@code elementPath} list via reflection.
 */
public class SimpleRuleStore_prefixMatch_8_SBTest {

    /** Helper that creates an {@link ElementPath} containing the supplied element names. */
    private static ElementPath createPath(String... elements) {
        try {
            ElementPath path = new ElementPath();                     // uses the no‑arg ctor
            // The internal list is named "elementPath" in the Logback source.
            Field f = ElementPath.class.getDeclaredField("elementPath");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> internal = (List<String>) f.get(path);
            if (internal == null) {
                internal = new ArrayList<>();
                f.set(path, internal);
            }
            for (String e : elements) {
                internal.add(e);
            }
            return path;
        } catch (Exception e) {
            throw new RuntimeException("Failed to build ElementPath via reflection", e);
        }
    }

    @Test
    public void testPrefixMatch() {
        // -----------------------------------------------------------------
        // 1) Set‑up the rule store (it needs a Context)
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Mock actions and wrap them in suppliers
        Action action1 = Mockito.mock(Action.class);
        Action action2 = Mockito.mock(Action.class);
        Supplier<Action> supplier1 = () -> action1;
        Supplier<Action> supplier2 = () -> action2;

        // Register two selectors that end with a Kleene star
        store.addRule(new ElementSelector("a/*"), supplier1);
        store.addRule(new ElementSelector("a/b/*"), supplier2);

        // -----------------------------------------------------------------
        // 1) Path that matches both selectors – the longest prefix should win
        // -----------------------------------------------------------------
        ElementPath path1 = createPath("a", "b", "c");
        Supplier<Action> result1 = store.prefixMatch(path1);
        assertNotNull("A matching supplier should be returned for path a/b/c", result1);
        assertSame("The longest matching selector (a/b/*) must be selected", supplier2, result1);

        // -----------------------------------------------------------------
        // 2) Path that matches only the shorter selector
        // -----------------------------------------------------------------
        ElementPath path2 = createPath("a", "x");
        Supplier<Action> result2 = store.prefixMatch(path2);
        assertNotNull("A matching supplier should be returned for path a/x", result2);
        assertSame("The selector a/* must be selected", supplier1, result2);

        // -----------------------------------------------------------------
        // 3) Path that matches no selector – should return null
        // -----------------------------------------------------------------
        ElementPath path3 = createPath("z");
        Supplier<Action> result3 = store.prefixMatch(path3);
        assertNull("No selector matches the path z, so null must be returned", result3);
    }
}
