package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_8_SBTest {

    @Test
    public void testPrefixMatch() {
        // -----------------------------------------------------------------
        // Setup a SimpleRuleStore with two selectors that end with a Kleene
        // star. The selector with the longer prefix should win.
        // -----------------------------------------------------------------
        // SimpleRuleStore now requires a Context instance.
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // selector: configuration/appender/*
        ElementSelector selectorLong = new ElementSelector("configuration/appender/*");
        Action actionLong = Mockito.mock(Action.class);
        Supplier<Action> supplierLong = () -> actionLong;
        store.addRule(selectorLong, supplierLong);

        // selector: configuration/*
        ElementSelector selectorShort = new ElementSelector("configuration/*");
        Action actionShort = Mockito.mock(Action.class);
        Supplier<Action> supplierShort = () -> actionShort;
        store.addRule(selectorShort, supplierShort);

        // -----------------------------------------------------------------
        // Build an ElementPath that matches both selectors.
        // The longest matching selector is selectorLong.
        // -----------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        // In the current Logback version the public API to add elements
        // includes a line‑number argument.  Supplying 0 is sufficient for the test.
        matchingPath.addElement("configuration", 0);
        matchingPath.addElement("appender", 0);
        matchingPath.addElement("file", 0); // any element after the star

        Supplier<Action> result = store.prefixMatch(matchingPath);

        // The result must be the supplier associated with the longest selector.
        assertThat("A matching supplier should be returned", result, notNullValue());
        assertSame("The longest‑matching selector's supplier should be chosen",
                supplierLong, result.get());

        // -----------------------------------------------------------------
        // Build an ElementPath that does NOT match any selector ending with '*'.
        // The method should return null.
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("root", 0);
        nonMatchingPath.addElement("child", 0);

        Supplier<Action> nullResult = store.prefixMatch(nonMatchingPath);
        assertNull("No selector matches, so null should be returned", nullResult);
    }
}
