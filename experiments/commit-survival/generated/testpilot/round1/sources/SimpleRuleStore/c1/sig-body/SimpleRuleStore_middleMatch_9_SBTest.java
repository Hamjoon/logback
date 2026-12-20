package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#middleMatch(ElementPath)}.
 */
public class SimpleRuleStore_middleMatch_9_SBTest {

    @Test
    public void testMiddleMatch() {
        // Create the rule store
        SimpleRuleStore store = new SimpleRuleStore();

        // Supplier for the shorter selector "* / foo / *"
        Supplier<Action> shortSupplier = () -> Mockito.mock(Action.class);
        ElementSelector shortSelector = new ElementSelector("*/foo/*");
        store.addRule(shortSelector, shortSupplier);

        // Supplier for the longer selector "* / foo / bar / *"
        Supplier<Action> longSupplier = () -> Mockito.mock(Action.class);
        ElementSelector longSelector = new ElementSelector("*/foo/bar/*");
        store.addRule(longSelector, longSupplier);

        // Build an ElementPath that should match both selectors:
        // a / foo / bar / b
        ElementPath path = new ElementPath();
        path.addElement("a");
        path.addElement("foo");
        path.addElement("bar");
        path.addElement("b");

        // The longest middle match (the one with "foo/bar") must be selected
        Supplier<Action> result = store.middleMatch(path);
        assertNotNull("middleMatch should return a non‑null supplier", result);
        assertSame("The longest matching selector should be chosen", longSupplier, result);

        // Verify that a path that only matches the short selector returns the short supplier
        ElementPath shortPath = new ElementPath();
        shortPath.addElement("x");
        shortPath.addElement("foo");
        shortPath.addElement("y");
        Supplier<Action> shortResult = store.middleMatch(shortPath);
        assertNotNull("middleMatch should return a supplier for the short match", shortResult);
        assertSame("The short selector should be returned when the long one does not match",
                shortSupplier, shortResult);

        // Verify that a completely unrelated path yields null
        ElementPath unrelatedPath = new ElementPath();
        unrelatedPath.addElement("unrelated");
        unrelatedPath.addElement("path");
        assertNull("middleMatch should return null when no selector matches",
                store.middleMatch(unrelatedPath));
    }
}
