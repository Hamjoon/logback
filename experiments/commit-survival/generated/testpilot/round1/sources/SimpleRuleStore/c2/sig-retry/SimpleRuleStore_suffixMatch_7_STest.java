package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange – create a rule store with a Context and register a rule that should match the suffix "b"
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);
        Action mockAction = Mockito.mock(Action.class);
        ElementSelector suffixSelector = new ElementSelector("b"); // rule pattern: just "b"
        // register the rule – the Supplier simply returns the mocked Action
        store.addRule(suffixSelector, () -> mockAction);

        // Act – ask the store for a supplier that matches a path ending with "b"
        ElementPath matchingPath = new ElementPath("a/b"); // full path: "a/b"
        Supplier<Action> supplier = store.suffixMatch(matchingPath);

        // Assert – a supplier must be returned and it must supply the registered action
        assertNotNull("suffixMatch should return a non‑null Supplier for a matching suffix", supplier);
        assertSame("The Supplier should return the Action that was registered for the suffix",
                mockAction, supplier.get());

        // Act – query with a path that does **not** end with the registered suffix
        ElementPath nonMatchingPath = new ElementPath("a/c"); // full path: "a/c"
        Supplier<Action> noSupplier = store.suffixMatch(nonMatchingPath);

        // Assert – no supplier should be found for a non‑matching path
        assertNull("suffixMatch should return null when the suffix does not match", noSupplier);
    }
}
