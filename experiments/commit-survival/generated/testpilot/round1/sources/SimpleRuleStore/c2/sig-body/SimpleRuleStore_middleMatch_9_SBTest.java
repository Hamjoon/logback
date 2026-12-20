package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_9_SBTest {

    @Test
    public void testMiddleMatch() {
        // -----------------------------------------------------------------
        // Set up a SimpleRuleStore with a dummy Context (required by the
        // implementation of ContextAwareBase).
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();
        store.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // Create two selectors that both start and end with a Kleene star.
        // The second selector has a longer middle part and therefore should
        // win when the path contains that middle part.
        // -----------------------------------------------------------------
        List<String> partsShort = Arrays.asList("*", "logger", "*");
        List<String> partsLong  = Arrays.asList("*", "logger", "appender", "*");

        ElementSelector selectorShort = new ElementSelector(partsShort);
        ElementSelector selectorLong  = new ElementSelector(partsLong);

        // -----------------------------------------------------------------
        // Mock actions and wrap them in Suppliers.
        // -----------------------------------------------------------------
        Action mockActionShort = Mockito.mock(Action.class);
        Action mockActionLong  = Mockito.mock(Action.class);

        Supplier<Action> supplierShort = () -> mockActionShort;
        Supplier<Action> supplierLong  = () -> mockActionLong;

        // -----------------------------------------------------------------
        // Register the rules.
        // -----------------------------------------------------------------
        store.addRule(selectorShort, supplierShort);
        store.addRule(selectorLong,  supplierLong);

        // -----------------------------------------------------------------
        // Build an ElementPath that contains the long middle part.
        // -----------------------------------------------------------------
        List<String> pathElements = Arrays.asList("configuration", "logger", "appender", "file");
        ElementPath path = new ElementPath(pathElements);

        // -----------------------------------------------------------------
        // Invoke middleMatch – the longest matching selector should be
        // selectorLong, therefore the returned Supplier must be supplierLong.
        // -----------------------------------------------------------------
        Supplier<Action> result = store.middleMatch(path);
        assertNotNull("middleMatch should return a non‑null Supplier when a rule matches", result);
        assertSame("The Supplier returned should correspond to the longest matching selector",
                supplierLong, result);

        // -----------------------------------------------------------------
        // Verify that a path that does NOT contain the long middle part falls
        // back to the shorter selector.
        // -----------------------------------------------------------------
        ElementPath shortPath = new ElementPath(Arrays.asList("configuration", "logger", "something"));
        Supplier<Action> resultShort = store.middleMatch(shortPath);
        assertNotNull("middleMatch should still return a Supplier for the short selector", resultShort);
        assertSame("When the long selector does not match, the short selector must be used",
                supplierShort, resultShort);

        // -----------------------------------------------------------------
        // Finally, a path that matches none of the selectors must yield null.
        // -----------------------------------------------------------------
        ElementPath noMatchPath = new ElementPath(Arrays.asList("root", "no", "match"));
        assertNull("middleMatch must return null when no selector matches",
                store.middleMatch(noMatchPath));
    }
}
