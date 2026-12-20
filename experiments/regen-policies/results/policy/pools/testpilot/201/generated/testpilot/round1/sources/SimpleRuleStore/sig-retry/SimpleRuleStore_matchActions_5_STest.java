package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_5_STest {

    @Test
    public void testMatchActions() {
        // -----------------------------------------------------------------
        // 1. Create a (mocked) Context – SimpleRuleStore needs it in its ctor.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        // --------------------------------------------------------------
        // 2. Build the selector that will be used for the rule.
        //    In the current Logback API a selector can be created from a
        //    simple pattern string (elements separated by '/').
        // --------------------------------------------------------------
        ElementSelector selector = new ElementSelector("configuration/appender");

        // --------------------------------------------------------------
        // 3. Mock an Action that will be associated with the rule.
        // --------------------------------------------------------------
        Action mockAction = Mockito.mock(Action.class);

        // --------------------------------------------------------------
        // 4. Register the rule in the store.  The overload that accepts a
        //    Supplier<Action> is used – we simply return the mock.
        // --------------------------------------------------------------
        store.addRule(selector, () -> mockAction);

        // --------------------------------------------------------------
        // 5. Build an ElementPath that matches the selector.
        //    ElementPath has a public var‑args constructor in the version
        //    used for this kata.
        // --------------------------------------------------------------
        ElementPath matchingPath = new ElementPath("configuration", "appender");

        // --------------------------------------------------------------
        // 6. Build an ElementPath that does NOT match the selector.
        // --------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath("configuration", "logger");

        // ------------------- Matching case ----------
        Supplier<Action> matchingSupplier = store.matchActions(matchingPath);
        assertNotNull("Supplier should be returned for a matching path", matchingSupplier);
        Action suppliedAction = matchingSupplier.get();
        assertSame("The supplied Action must be the one registered with the rule",
                mockAction, suppliedAction);

        // ------------------- Non‑matching case ----------
        Supplier<Action> nonMatchingSupplier = store.matchActions(nonMatchingPath);
        assertNull("No Supplier should be returned for a non‑matching path", nonMatchingSupplier);
    }
}
