package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_11_STest {

    @Test
    public void testMiddleMatch() {
        // Create the rule store under test
        SimpleRuleStore store = new SimpleRuleStore();

        // -----------------------------------------------------------------
        // 1️⃣  Register a rule that should be found by a *middle* match.
        //    The rule is associated with the path "appender".
        // -----------------------------------------------------------------
        ElementPath rulePath = ElementPath.getInstance("appender");
        Supplier<Action> supplier = () -> Mockito.mock(Action.class);
        store.addInstanceRule(rulePath, supplier);

        // -----------------------------------------------------------------
        // 2️⃣  A path that ends with the rule's element should be matched.
        // -----------------------------------------------------------------
        ElementPath matchingPath = ElementPath.getInstance("configuration", "appender");
        Supplier<Action> matchedSupplier = store.middleMatch(matchingPath);
        assertNotNull("middleMatch should return a supplier for a matching path", matchedSupplier);
        // The store returns the exact supplier we registered.
        assertSame("Returned supplier must be the one that was registered", supplier, matchedSupplier);

        // -----------------------------------------------------------------
        // 3️⃣  A path that does NOT contain the rule's element must not match.
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = ElementPath.getInstance("configuration", "logger");
        Supplier<Action> notMatched = store.middleMatch(nonMatchingPath);
        assertNull("middleMatch must return null for a non‑matching path", notMatched);
    }
}
