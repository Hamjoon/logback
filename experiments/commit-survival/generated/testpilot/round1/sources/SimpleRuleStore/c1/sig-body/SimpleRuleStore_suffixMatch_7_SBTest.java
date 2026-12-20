package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_SBTest {

    @Test
    public void testSuffixMatch() {
        // ------------------------------------------------------------
        // Setup a SimpleRuleStore with two suffix pattern rules.
        // ------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        // "**/c"  – matches any path that ends with element "c"
        ElementSelector selector1 = new ElementSelector("**/c");
        Supplier<Action> supplier1 = () -> Mockito.mock(Action.class);
        store.addRule(selector1, supplier1);

        // "**/b/c" – longer suffix, should win over "**/c"
        ElementSelector selector2 = new ElementSelector("**/b/c");
        Supplier<Action> supplier2 = () -> Mockito.mock(Action.class);
        store.addRule(selector2, supplier2);

        // ------------------------------------------------------------
        // Build an ElementPath that matches both selectors.
        // ------------------------------------------------------------
        ElementPath path = new ElementPath();
        path.addElement("a");
        path.addElement("b");
        path.addElement("c");

        // The longest matching suffix selector is "**/b/c", therefore
        // suffixMatch must return the supplier associated with selector2.
        Supplier<Action> result = store.suffixMatch(path);
        assertSame("Expected the longest suffix selector to be chosen", supplier2, result);

        // ------------------------------------------------------------
        // Verify that a path with no matching suffix returns null.
        // ------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("x");
        nonMatchingPath.addElement("y");
        Supplier<Action> nullResult = store.suffixMatch(nonMatchingPath);
        assertNull("Expected null when no suffix pattern matches", nullResult);
    }
}
