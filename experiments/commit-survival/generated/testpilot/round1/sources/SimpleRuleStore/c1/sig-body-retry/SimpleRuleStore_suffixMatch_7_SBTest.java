package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_SBTest {

    @Test
    public void testSuffixMatch() {
        // ------------------------------------------------------------
        // Setup a SimpleRuleStore with two suffix pattern rules.
        // ------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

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
        ElementPath matchingPath = Mockito.mock(ElementPath.class);
        when(matchingPath.getElementPath()).thenReturn(Arrays.asList("a", "b", "c"));

        // The longest matching suffix selector is "**/b/c", therefore
        // suffixMatch must return the supplier associated with selector2.
        Supplier<Action> result = store.suffixMatch(matchingPath);
        assertSame("Expected the longest suffix selector to be chosen", supplier2, result);

        // ------------------------------------------------------------
        // Verify that a path with no matching suffix returns null.
        // ------------------------------------------------------------
        ElementPath nonMatchingPath = Mockito.mock(ElementPath.class);
        when(nonMatchingPath.getElementPath()).thenReturn(Arrays.asList("x", "y"));
        Supplier<Action> nullResult = store.suffixMatch(nonMatchingPath);
        assertNull("Expected null when no suffix pattern matches", nullResult);
    }
}
