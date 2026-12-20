package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class SimpleRuleStore_middleMatch_11_SBTest {

    @Test
    public void testMiddleMatch() {
        // Create a SimpleRuleStore instance
        SimpleRuleStore store = new SimpleRuleStore();

        // Mock actions for the two selectors
        Action shortAction = Mockito.mock(Action.class);
        Action longAction = Mockito.mock(Action.class);

        // Selector "* a *"  (middle part size = 1)
        List<String> shortSelParts = Arrays.asList("*", "a", "*");
        ElementSelector shortSelector = new ElementSelector(shortSelParts);
        store.addRule(shortSelector, () -> shortAction);

        // Selector "* a b *" (middle part size = 2) – should be preferred
        List<String> longSelParts = Arrays.asList("*", "a", "b", "*");
        ElementSelector longSelector = new ElementSelector(longSelParts);
        store.addRule(longSelector, () -> longAction);

        // Build an ElementPath that contains the middle sequence "a","b"
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("x");   // leading element (doesn't matter)
        matchingPath.addElement("a");
        matchingPath.addElement("b");
        matchingPath.addElement("y");   // trailing element (doesn't matter)

        // The longest matching selector should be returned
        Supplier<Action> resultSupplier = store.middleMatch(matchingPath);
        assertThat("A matching supplier must be returned", resultSupplier, notNullValue());
        // The supplier must produce the action associated with the longest selector
        assertSame("The longest matching selector's action should be returned",
                longAction, resultSupplier.get());

        // Now test a path that does NOT match any "* ... *" selector
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("x");
        nonMatchingPath.addElement("z"); // no "a" or "b" in the middle
        nonMatchingPath.addElement("y");

        Supplier<Action> noMatch = store.middleMatch(nonMatchingPath);
        assertNull("No selector matches, should return null", noMatch);
    }
}
