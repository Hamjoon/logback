package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_prefixMatch_10_SBTest {

    @Test
    public void testPrefixMatch() {
        // ------------------------------------------------------------
        // Setup a SimpleRuleStore with two selectors that end with '*'
        // ------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        // selector "a/*"
        ElementSelector selectorAStar = new ElementSelector("a/*");
        Supplier<Action> supplierAStar = () -> Mockito.mock(Action.class);
        store.addRule(selectorAStar, supplierAStar);

        // selector "a/b/*"
        ElementSelector selectorABStar = new ElementSelector("a/b/*");
        Supplier<Action> supplierABStar = () -> Mockito.mock(Action.class);
        store.addRule(selectorABStar, supplierABStar);

        // ------------------------------------------------------------
        // 1) Path that matches the longer selector "a/b/*"
        // ------------------------------------------------------------
        ElementPath pathABC = new ElementPath();
        pathABC.add("a");
        pathABC.add("b");
        pathABC.add("c"); // matches "a/b/*"

        Supplier<Action> result1 = store.prefixMatch(pathABC);
        assertNotNull("Expected a matching supplier for path a/b/c", result1);
        assertSame("Longest matching selector (a/b/*) should be chosen", supplierABStar, result1);

        // ------------------------------------------------------------
        // 2) Path that matches only the shorter selector "a/*"
        // ------------------------------------------------------------
        ElementPath pathAD = new ElementPath();
        pathAD.add("a");
        pathAD.add("d"); // matches "a/*" but not "a/b/*"

        Supplier<Action> result2 = store.prefixMatch(pathAD);
        assertNotNull("Expected a matching supplier for path a/d", result2);
        assertSame("Shorter matching selector (a/*) should be returned", supplierAStar, result2);

        // ------------------------------------------------------------
        // 3) Path that matches none of the selectors
        // ------------------------------------------------------------
        ElementPath pathXY = new ElementPath();
        pathXY.add("x");
        pathXY.add("y");

        Supplier<Action> result3 = store.prefixMatch(pathXY);
        assertNull("No selector should match path x/y", result3);
    }
}
