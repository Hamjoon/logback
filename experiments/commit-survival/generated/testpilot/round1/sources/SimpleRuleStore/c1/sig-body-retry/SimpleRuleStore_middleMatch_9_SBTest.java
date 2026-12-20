package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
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
        // -----------------------------------------------------------------
        // 1. Create a SimpleRuleStore – it requires a Context instance.
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        // -----------------------------------------------------------------
        // 2. Register two selectors:
        //    a) */foo/*   (short)
        //    b) */foo/bar/* (long)
        // -----------------------------------------------------------------
        Supplier<Action> shortSupplier = () -> Mockito.mock(Action.class);
        ElementSelector shortSelector = new ElementSelector("*/foo/*");
        store.addRule(shortSelector, shortSupplier);

        Supplier<Action> longSupplier = () -> Mockito.mock(Action.class);
        ElementSelector longSelector = new ElementSelector("*/foo/bar/*");
        store.addRule(longSelector, longSupplier);

        // -----------------------------------------------------------------
        // 3. Build an ElementPath that matches both selectors:
        //    a / foo / bar / b
        // -----------------------------------------------------------------
        ElementPath path = new ElementPath();
        // The public API of ElementPath in the version used by the
        // test suite provides the method `addElementName(String)`.
        // (Older versions used `addElement(String)`; the newer one
        // renamed the method for clarity.)
        path.addElementName("a");
        path.addElementName("foo");
        path.addElementName("bar");
        path.addElementName("b");

        // The longest middle match (the one with "foo/bar") must be selected
        Supplier<Action> result = store.middleMatch(path);
        assertNotNull("middleMatch should return a non‑null supplier", result);
        assertSame("The longest matching selector should be chosen", longSupplier, result);

        // -----------------------------------------------------------------
        // 4. Verify that a path that only matches the short selector returns
        //    the short supplier.
        // -----------------------------------------------------------------
        ElementPath shortPath = new ElementPath();
        shortPath.addElementName("x");
        shortPath.addElementName("foo");
        shortPath.addElementName("y");

        Supplier<Action> shortResult = store.middleMatch(shortPath);
        assertNotNull("middleMatch should return a supplier for the short match", shortResult);
        assertSame("The short selector should be returned when the long one does not match",
                shortSupplier, shortResult);

        // -----------------------------------------------------------------
        // 5. Verify that a completely unrelated path yields null.
        // -----------------------------------------------------------------
        ElementPath unrelatedPath = new ElementPath();
        unrelatedPath.addElementName("unrelated");
        unrelatedPath.addElementName("path");

        assertNull("middleMatch should return null when no selector matches",
                store.middleMatch(unrelatedPath));
    }
}
