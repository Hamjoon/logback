package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_10_STest {

    @Test
    public void testPrefixMatch() {
        // Arrange: create a rule store (it needs a Context) and register two rules with different prefixes
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);

        Supplier<Action> supplierA = () -> Mockito.mock(Action.class);
        Supplier<Action> supplierAB = () -> Mockito.mock(Action.class);

        // "a" is a shorter prefix, "a/b" is a longer (more specific) prefix
        ruleStore.addRule(new ElementSelector("a"), supplierA);
        ruleStore.addRule(new ElementSelector("a/b"), supplierAB);

        // Build an ElementPath that should match the longer prefix "a/b"
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a");
        matchingPath.addElement("b");
        matchingPath.addElement("c"); // extra element, still a prefix match on "a/b"

        // Act: ask the store for the best‑matching rule
        Supplier<Action> result = ruleStore.prefixMatch(matchingPath);

        // Assert: the longest matching prefix ("a/b") is returned
        assertThat(result, sameInstance(supplierAB));

        // -----------------------------------------------------------------
        // Also verify the behaviour when there is *no* matching prefix
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("x");
        nonMatchingPath.addElement("y");

        Supplier<Action> noMatchResult = ruleStore.prefixMatch(nonMatchingPath);
        assertNull(noMatchResult);
    }
}
