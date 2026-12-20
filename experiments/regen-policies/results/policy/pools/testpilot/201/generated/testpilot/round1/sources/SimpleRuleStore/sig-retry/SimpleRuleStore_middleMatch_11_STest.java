package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_11_STest {

    @Test
    public void testMiddleMatch() {
        // -----------------------------------------------------------------
        // 0️⃣  Prepare a Context mock required by SimpleRuleStore's ctor.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 1️⃣  Create the rule store under test.
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore(context);

        // -----------------------------------------------------------------
        // 2️⃣  Register a rule that should be found by a *middle* match.
        //     The rule is associated with the path "appender".
        // -----------------------------------------------------------------
        ElementPath rulePath = ElementPath.create("appender");
        Action action = Mockito.mock(Action.class);
        store.addInstanceRule(rulePath, action);

        // -----------------------------------------------------------------
        // 3️⃣  A path that ends with the rule's element should be matched.
        // -----------------------------------------------------------------
        ElementPath matchingPath = ElementPath.create("configuration", "appender");
        Action matchedAction = store.middleMatch(matchingPath);
        assertNotNull("middleMatch should return an Action for a matching path", matchedAction);
        // The store returns the exact Action we registered.
        assertSame("Returned Action must be the one that was registered", action, matchedAction);

        // -----------------------------------------------------------------
        // 4️⃣  A path that does NOT contain the rule's element must not match.
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = ElementPath.create("configuration", "logger");
        Action notMatched = store.middleMatch(nonMatchingPath);
        assertNull("middleMatch must return null for a non‑matching path", notMatched);
    }
}
