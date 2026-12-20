package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_prefixMatch_10_SBTest {

    /**
     * Helper that adds the given element names to an {@link ElementPath} using reflection.
     * This works regardless of the visibility or exact name of the mutating method
     * (e.g. {@code add(String)} or a package‑private alternative).
     */
    private static void addElements(ElementPath path, String... elements) {
        for (String element : elements) {
            try {
                // try the public (or package‑private) add(String) method first
                Method addMethod = ElementPath.class.getMethod("add", String.class);
                addMethod.invoke(path, element);
            } catch (NoSuchMethodException e) {
                // fallback – some older Logback versions expose a method named addElement
                try {
                    Method addElementMethod = ElementPath.class.getMethod("addElement", String.class);
                    addElementMethod.invoke(path, element);
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to add element '" + element + "' to ElementPath", ex);
                }
            } catch (Exception e) {
                throw new RuntimeException("Unable to add element '" + element + "' to ElementPath", e);
            }
        }
    }

    @Test
    public void testPrefixMatch() {
        // ------------------------------------------------------------
        // Setup a SimpleRuleStore with two selectors that end with '*'
        // ------------------------------------------------------------
        Context context = new ContextBase();               // SimpleRuleStore needs a Context
        SimpleRuleStore store = new SimpleRuleStore(context);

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
        addElements(pathABC, "a", "b", "c"); // matches "a/b/*"

        Supplier<Action> result1 = store.prefixMatch(pathABC);
        assertNotNull("Expected a matching supplier for path a/b/c", result1);
        assertSame("Longest matching selector (a/b/*) should be chosen", supplierABStar, result1);

        // ------------------------------------------------------------
        // 2) Path that matches only the shorter selector "a/*"
        // ------------------------------------------------------------
        ElementPath pathAD = new ElementPath();
        addElements(pathAD, "a", "d"); // matches "a/*" but not "a/b/*"

        Supplier<Action> result2 = store.prefixMatch(pathAD);
        assertNotNull("Expected a matching supplier for path a/d", result2);
        assertSame("Shorter matching selector (a/*) should be returned", supplierAStar, result2);

        // ------------------------------------------------------------
        // 3) Path that matches none of the selectors
        // ------------------------------------------------------------
        ElementPath pathXY = new ElementPath();
        addElements(pathXY, "x", "y");

        Supplier<Action> result3 = store.prefixMatch(pathXY);
        assertNull("No selector should match path x/y", result3);
    }
}
