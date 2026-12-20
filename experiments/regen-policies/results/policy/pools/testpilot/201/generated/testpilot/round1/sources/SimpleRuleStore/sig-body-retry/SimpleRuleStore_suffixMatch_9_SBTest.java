package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_SBTest {

    @Test
    public void testSuffixMatch() {
        // Create a minimal Context required by SimpleRuleStore
        Context context = new ContextBase();

        // Create the rule store with the context
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Two suppliers that will be returned for matching selectors
        Supplier<Action> shortSupplier = () -> null;   // for "*/appender"
        Supplier<Action> longSupplier  = () -> null;   // for "*/*/appender"

        // Register a short suffix selector
        store.addRule(new ElementSelector("*/appender"), shortSupplier);
        // Register a longer suffix selector – it should win because it matches more elements
        store.addRule(new ElementSelector("*/*/appender"), longSupplier);

        // Build an ElementPath that represents <configuration><appender>…
        ElementPath path = new ElementPath();
        // ElementPath in recent Logback versions behaves like a List<String>,
        // so we add elements using the standard List API.
        path.add("configuration");
        path.add("appender");

        // Invoke the method under test
        Supplier<Action> result = store.suffixMatch(path);

        // The longer (more specific) suffix selector must be chosen
        assertSame(
                "The longest matching suffix selector should be returned",
                longSupplier,
                result
        );
    }
}
