package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_SBTest {

    @Test
    public void testSuffixMatch() {
        // Create the rule store
        SimpleRuleStore store = new SimpleRuleStore();

        // Two suppliers that will be returned for matching selectors
        Supplier<Action> shortSupplier = () -> null;   // for "*/appender"
        Supplier<Action> longSupplier  = () -> null;   // for "*/*/appender"

        // Register a short suffix selector
        store.addRule(new ElementSelector("*/appender"), shortSupplier);
        // Register a longer suffix selector – it should win because it matches more elements
        store.addRule(new ElementSelector("*/*/appender"), longSupplier);

        // Build an ElementPath that represents <configuration><appender>…
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");

        // Invoke the method under test
        Supplier<Action> result = store.suffixMatch(path);

        // The longer (more specific) suffix selector must be chosen
        assertSame("The longest matching suffix selector should be returned",
                longSupplier, result);
    }
}
