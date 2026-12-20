package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store with a (mocked) Context and two mock actions
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        Action actionShort = Mockito.mock(Action.class);
        Action actionLong  = Mockito.mock(Action.class);

        // Helper to build an ElementPath from a var‑args list of element names
        java.util.function.Function<String[], ElementPath> pathOf = names -> {
            List<String> list = Arrays.asList(names);
            return new ElementPath(list);
        };

        // Add a short suffix rule ("b","c") and a longer suffix rule ("a","b","c")
        store.addRule(pathOf.apply(new String[]{"b", "c"}), () -> actionShort);
        store.addRule(pathOf.apply(new String[]{"a", "b", "c"}), () -> actionLong);

        // Act & Assert: longest matching suffix should be returned
        Supplier<Action> longMatch = store.suffixMatch(pathOf.apply(new String[]{"x", "a", "b", "c"}));
        assertNotNull("Expected a matching supplier for the longest suffix", longMatch);
        assertSame("Expected the supplier for the longer suffix to be returned", actionLong, longMatch.get());

        // Act & Assert: when only the short suffix matches, it should be returned
        Supplier<Action> shortMatch = store.suffixMatch(pathOf.apply(new String[]{"y", "b", "c"}));
        assertNotNull("Expected a matching supplier for the short suffix", shortMatch);
        assertSame("Expected the supplier for the short suffix to be returned", actionShort, shortMatch.get());

        // Act & Assert: no matching suffix should yield null
        Supplier<Action> noMatch = store.suffixMatch(pathOf.apply(new String[]{"z", "d"}));
        assertNull("Expected null when no suffix matches", noMatch);
    }
}
