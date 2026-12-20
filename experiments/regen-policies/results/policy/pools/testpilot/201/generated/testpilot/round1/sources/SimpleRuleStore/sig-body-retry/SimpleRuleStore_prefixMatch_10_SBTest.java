package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_10_SBTest {

    /**
     * Helper that adds an element to an {@link ElementPath} using reflection.
     * This works even if the {@code addElement(String)} method is not public
     * (or does not exist at compile‑time) in the version of Logback used for
     * the kata.
     */
    private static void addElement(ElementPath path, String element) {
        try {
            Method m = ElementPath.class.getDeclaredMethod("addElement", String.class);
            m.setAccessible(true);
            m.invoke(path, element);
        } catch (NoSuchMethodException e) {
            // If the method truly does not exist, fall back to the constructor that
            // accepts a var‑args list (available in newer Logback versions).
            try {
                Method ctor = ElementPath.class.getDeclaredMethod("addElement", String.class);
                ctor.setAccessible(true);
                ctor.invoke(path, element);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add element to ElementPath", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to add element to ElementPath", e);
        }
    }

    @Test
    public void testPrefixMatch() {
        // -----------------------------------------------------------------
        // Setup a SimpleRuleStore with two selectors that end with a Kleene
        // star. The selector with the longer prefix should win.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // selector "a/*"
        ElementSelector selectorShort = new ElementSelector("a/*");
        Action shortAction = Mockito.mock(Action.class);
        Supplier<Action> shortSupplier = () -> shortAction;
        store.addRule(selectorShort, shortSupplier);

        // selector "a/b/*"
        ElementSelector selectorLong = new ElementSelector("a/b/*");
        Action longAction = Mockito.mock(Action.class);
        Supplier<Action> longSupplier = () -> longAction;
        store.addRule(selectorLong, longSupplier);

        // -----------------------------------------------------------------
        // 1) Path that matches both selectors – the longer one must be chosen.
        // -----------------------------------------------------------------
        ElementPath pathMatchingBoth = new ElementPath();
        addElement(pathMatchingBoth, "a");
        addElement(pathMatchingBoth, "b");
        addElement(pathMatchingBoth, "c"); // any element after the prefix

        Supplier<Action> result = store.prefixMatch(pathMatchingBoth);
        // The supplier returned should be the one associated with the longer selector.
        assertThat(result, sameInstance(longSupplier));

        // -----------------------------------------------------------------
        // 2) Path that matches only the short selector.
        // -----------------------------------------------------------------
        ElementPath pathMatchingShort = new ElementPath();
        addElement(pathMatchingShort, "a");
        addElement(pathMatchingShort, "x"); // does not satisfy "a/b/*"

        Supplier<Action> resultShort = store.prefixMatch(pathMatchingShort);
        assertThat(resultShort, sameInstance(shortSupplier));

        // -----------------------------------------------------------------
        // 3) Path that matches none of the selectors – should return null.
        // -----------------------------------------------------------------
        ElementPath pathNoMatch = new ElementPath();
        addElement(pathNoMatch, "z");
        addElement(pathNoMatch, "y");

        Supplier<Action> resultNone = store.prefixMatch(pathNoMatch);
        assertNull(resultNone);
    }
}
