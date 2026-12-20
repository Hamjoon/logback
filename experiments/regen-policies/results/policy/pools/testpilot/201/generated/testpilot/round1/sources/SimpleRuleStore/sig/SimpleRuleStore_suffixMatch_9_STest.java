package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store and two mock actions
        SimpleRuleStore store = new SimpleRuleStore();

        Action actionShort = Mockito.mock(Action.class);
        Action actionLong  = Mockito.mock(Action.class);

        // Add a short suffix rule ("b","c") and a longer suffix rule ("a","b","c")
        store.addRule(new ElementPath("b", "c"), () -> actionShort);
        store.addRule(new ElementPath("a", "b", "c"), () -> actionLong);

        // Act & Assert: longest matching suffix should be returned
        Supplier<Action> longMatch = store.suffixMatch(new ElementPath("x", "a", "b", "c"));
        assertNotNull("Expected a matching supplier for the longest suffix", longMatch);
        assertSame("Expected the supplier for the longer suffix to be returned", actionLong, longMatch.get());

        // Act & Assert: when only the short suffix matches, it should be returned
        Supplier<Action> shortMatch = store.suffixMatch(new ElementPath("y", "b", "c"));
        assertNotNull("Expected a matching supplier for the short suffix", shortMatch);
        assertSame("Expected the supplier for the short suffix to be returned", actionShort, shortMatch.get());

        // Act & Assert: no matching suffix should yield null
        Supplier<Action> noMatch = store.suffixMatch(new ElementPath("z", "d"));
        assertNull("Expected null when no suffix matches", noMatch);
    }
}
