package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_11_SBTest {

    @Test
    public void testMiddleMatch() {
        // -----------------------------------------------------------------
        // Prepare a SimpleRuleStore and two selectors that both start and end
        // with a Kleene star ("*"). The first selector has a longer middle part
        // than the second one.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // selector "* foo bar *"
        ElementSelector selectorLong = new ElementSelector(Arrays.asList("*", "foo", "bar", "*"));
        // selector "* foo *"
        ElementSelector selectorShort = new ElementSelector(Arrays.asList("*", "foo", "*"));

        // mock actions (the actual Action implementation is irrelevant for this test)
        Action mockLongAction = Mockito.mock(Action.class);
        Action mockShortAction = Mockito.mock(Action.class);

        Supplier<Action> longSupplier = () -> mockLongAction;
        Supplier<Action> shortSupplier = () -> mockShortAction;

        // register the rules
        store.addRule(selectorLong, longSupplier);
        store.addRule(selectorShort, shortSupplier);

        // -----------------------------------------------------------------
        // Build an ElementPath that contains the middle parts "foo" and "bar"
        // in the correct order. According to the implementation, the selector
        // with the longest matching middle part (selectorLong) should be chosen.
        // -----------------------------------------------------------------
        ElementPath path = new ElementPath(Arrays.asList("root", "foo", "bar", "leaf"));

        Supplier<Action> result = store.middleMatch(path);

        // The returned supplier must be the one associated with selectorLong
        assertNotNull("middleMatch should have found a matching rule", result);
        assertSame("The longest matching selector should be selected", longSupplier, result);

        // -----------------------------------------------------------------
        // Now test the negative case: a path that does NOT contain "bar".
        // Only selectorShort can match, but its middle part ("foo") is also
        // surrounded by Kleene stars, so it should be returned.
        // -----------------------------------------------------------------
        ElementPath pathWithoutBar = new ElementPath(Arrays.asList("root", "foo", "leaf"));
        Supplier<Action> result2 = store.middleMatch(pathWithoutBar);
        assertNotNull("middleMatch should have found the short selector", result2);
        assertSame("The short selector should be selected when the longer one does not match", shortSupplier, result2);

        // -----------------------------------------------------------------
        // Finally, a path that matches none of the selectors (e.g., no "foo").
        // The method must return null.
        // -----------------------------------------------------------------
        ElementPath unrelatedPath = new ElementPath(Arrays.asList("root", "unrelated", "leaf"));
        Supplier<Action> result3 = store.middleMatch(unrelatedPath);
        assertNull("middleMatch should return null when no selector matches", result3);
    }
}
