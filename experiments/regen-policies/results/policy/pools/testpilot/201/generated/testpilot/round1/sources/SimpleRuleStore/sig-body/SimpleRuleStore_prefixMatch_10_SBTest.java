package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_10_SBTest {

    @Test
    public void testPrefixMatch() {
        // -----------------------------------------------------------------
        // Setup a SimpleRuleStore with two selectors that end with a Kleene
        // star. The selector with the longer prefix should win.
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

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
        pathMatchingBoth.addElement("a");
        pathMatchingBoth.addElement("b");
        pathMatchingBoth.addElement("c"); // any element after the prefix

        Supplier<Action> result = store.prefixMatch(pathMatchingBoth);
        // The supplier returned should be the one associated with the longer selector.
        assertThat(result, sameInstance(longSupplier));

        // -----------------------------------------------------------------
        // 2) Path that matches only the short selector.
        // -----------------------------------------------------------------
        ElementPath pathMatchingShort = new ElementPath();
        pathMatchingShort.addElement("a");
        pathMatchingShort.addElement("x"); // does not satisfy "a/b/*"

        Supplier<Action> resultShort = store.prefixMatch(pathMatchingShort);
        assertThat(resultShort, sameInstance(shortSupplier));

        // -----------------------------------------------------------------
        // 3) Path that matches none of the selectors – should return null.
        // -----------------------------------------------------------------
        ElementPath pathNoMatch = new ElementPath();
        pathNoMatch.addElement("z");
        pathNoMatch.addElement("y");

        Supplier<Action> resultNone = store.prefixMatch(pathNoMatch);
        assertNull(resultNone);
    }
}
