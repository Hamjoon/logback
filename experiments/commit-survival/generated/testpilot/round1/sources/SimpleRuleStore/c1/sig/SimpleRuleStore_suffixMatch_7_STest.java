package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store and register a rule for a specific suffix path
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // The rule we want to match: /a/b/c
        ElementPath rulePath = new ElementPath("a", "b", "c");
        Action mockAction = Mockito.mock(Action.class);
        ruleStore.addRule(rulePath, mockAction);

        // A longer path that ends with the same suffix: /x/a/b/c
        ElementPath testPath = new ElementPath("x", "a", "b", "c");

        // Act: ask the store for a supplier that matches the test path by suffix
        Supplier<Action> supplier = ruleStore.suffixMatch(testPath);

        // Assert: a supplier should be returned and it should supply the registered action
        assertNotNull("suffixMatch should return a non‑null Supplier for a matching suffix", supplier);
        Action suppliedAction = supplier.get();
        assertThat("The supplied Action must be the one registered for the matching suffix",
                suppliedAction, sameInstance(mockAction));
    }
}
