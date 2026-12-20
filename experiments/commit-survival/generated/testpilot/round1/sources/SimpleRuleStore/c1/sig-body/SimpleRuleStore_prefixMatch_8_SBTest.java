package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SimpleRuleStore_prefixMatch_8_SBTest {

    @Test
    public void testPrefixMatch() {
        // Create the rule store
        SimpleRuleStore store = new SimpleRuleStore();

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
        ElementPath path1 = new ElementPath();
        path1.addElement("a");
        path1.addElement("b");
        path1.addElement("c");

        Supplier<Action> result1 = store.prefixMatch(path1);
        assertNotNull("A matching supplier should be returned for path a/b/c", result1);
        assertSame("The longest matching selector (a/b/*) must be selected", supplier2, result1);

        // -----------------------------------------------------------------
        // 2) Path that matches only the shorter selector
        // -----------------------------------------------------------------
        ElementPath path2 = new ElementPath();
        path2.addElement("a");
        path2.addElement("x");

        Supplier<Action> result2 = store.prefixMatch(path2);
        assertNotNull("A matching supplier should be returned for path a/x", result2);
        assertSame("The selector a/* must be selected", supplier1, result2);

        // -----------------------------------------------------------------
        // 3) Path that matches no selector – should return null
        // -----------------------------------------------------------------
        ElementPath path3 = new ElementPath();
        path3.addElement("z");

        Supplier<Action> result3 = store.prefixMatch(path3);
        assertNull("No selector matches the path z, so null must be returned", result3);
    }
}
