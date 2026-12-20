package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store with a dummy Context
        Context context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);

        // The rule we want to match: /a/b/c
        List<String> ruleElements = Arrays.asList("a", "b", "c");
        ElementPath rulePath = new ElementPath(ruleElements);
        ElementSelector selector = new ElementSelector("a/b/c");

        Action mockAction = mock(Action.class);
        // SimpleRuleStore expects a Supplier<Action> for the rule
        Supplier<Action> actionSupplier = () -> mockAction;
        ruleStore.addRule(selector, actionSupplier);

        // A longer path that ends with the same suffix: /x/a/b/c
        List<String> testElements = Arrays.asList("x", "a", "b", "c");
        ElementPath testPath = new ElementPath(testElements);

        // Act: ask the store for a supplier that matches the test path by suffix
        Supplier<Action> supplier = ruleStore.suffixMatch(testPath);

        // Assert: a supplier should be returned and it should supply the registered action
        assertNotNull("suffixMatch should return a non‑null Supplier for a matching suffix", supplier);
        Action suppliedAction = supplier.get();
        assertThat("The supplied Action must be the one registered for the matching suffix",
                suppliedAction, sameInstance(mockAction));
    }
}
