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
 * Tests for {@link SimpleRuleStore#matchActions(ElementPath)}.
 *
 * The original test tried to stub private methods and used a constructor that
 * does not exist in the current Logback version. This fixed version uses only
 * the public API of {@link SimpleRuleStore} and manipulates {@link ElementPath}
 * via reflection to build the required paths.
 */
public class SimpleRuleStore_matchActions_4_SBTest {

    /**
     * Helper that creates an {@link ElementPath} whose internal element list
     * contains the supplied strings. The {@code ElementPath} class does not
     * expose a public mutator for the path in the current Logback version, so
     * we set the private {@code elementPath} field via reflection.
     */
    private static ElementPath createPath(String... elements) throws Exception {
        ElementPath path = new ElementPath();                     // uses the no‑arg constructor
        // The field name in Logback's ElementPath implementation is "elementPath"
        Field f = ElementPath.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        List<String> list = new ArrayList<>();
        for (String e : elements) {
            list.add(e);
        }
        f.set(path, list);
        return path;
    }

    @Test
    public void testMatchActions() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1 – the first lookup succeeds.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // build the path "first"
        ElementPath path1 = createPath("first");

        // a dummy action that will be returned by the rule store
        Action action1 = Mockito.mock(Action.class);
        Supplier<Action> supplier1 = () -> action1;

        // register the rule for the exact path
        store.addRule(path1, supplier1);

        // invoke the method under test
        Supplier<Action> result1 = store.matchActions(path1);
        assertNotNull("A supplier must be returned when the rule matches", result1);
        assertSame("The supplier returned must be the one that was registered",
                supplier1, result1);
        assertSame("The supplier must produce the registered action",
                action1, result1.get());

        // --------------------------------------------------------------------
        // Scenario 2 – the first lookup fails, the cleaned path matches.
        // --------------------------------------------------------------------
        // "transparent" is a transparent part that should be stripped
        store.addTransparentPathPart("transparent");

        // original path: transparent -> child
        ElementPath original = createPath("transparent", "child");
        // cleaned path after removing transparent parts: child
        ElementPath cleaned = createPath("child");

        Action action2 = Mockito.mock(Action.class);
        Supplier<Action> supplier2 = () -> action2;

        // register a rule only for the cleaned path
        store.addRule(cleaned, supplier2);

        // invoke the method under test with the original (unclean) path
        Supplier<Action> result2 = store.matchActions(original);
        assertNotNull("A supplier must be returned after cleaning the path", result2);
        assertSame("The supplier returned must be the one registered for the cleaned path",
                supplier2, result2);
        assertSame("The supplier must produce the registered action for the cleaned path",
                action2, result2.get());
    }
}
