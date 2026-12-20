package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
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

/**
 * Fixed test for {@link SimpleRuleStore#middleMatch(ElementPath)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link SimpleRuleStore} now requires a {@link Context} in its constructor.</li>
 *   <li>{@link ElementPath} no longer provides an {@code addElement(String)} method; it inherits
 *       {@code add(String)} from {@link java.util.List}.</li>
 * </ul>
 * The test has been updated to use a mocked {@code Context} and the correct {@code add}
 * method while keeping the original intent unchanged.
 */
public class SimpleRuleStore_middleMatch_11_SBTest {

    @Test
    public void testMiddleMatch() {
        // -----------------------------------------------------------------
        // 1. Create a SimpleRuleStore instance (requires a Context)
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // -----------------------------------------------------------------
        // 2. Mock actions for the two selectors
        // -----------------------------------------------------------------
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

        // -----------------------------------------------------------------
        // 3. Build an ElementPath that contains the middle sequence "a","b"
        // -----------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.add("x");   // leading element (doesn't matter)
        matchingPath.add("a");
        matchingPath.add("b");
        matchingPath.add("y");   // trailing element (doesn't matter)

        // The longest matching selector should be returned
        Supplier<Action> resultSupplier = store.middleMatch(matchingPath);
        assertThat("A matching supplier must be returned", resultSupplier, notNullValue());
        // The supplier must produce the action associated with the longest selector
        assertSame("The longest matching selector's action should be returned",
                longAction, resultSupplier.get());

        // -----------------------------------------------------------------
        // 4. Path that does NOT match any "* ... *" selector
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.add("x");
        nonMatchingPath.add("z"); // no "a" or "b" in the middle
        nonMatchingPath.add("y");

        Supplier<Action> noMatch = store.middleMatch(nonMatchingPath);
        assertNull("No selector matches, should return null", noMatch);
    }
}
