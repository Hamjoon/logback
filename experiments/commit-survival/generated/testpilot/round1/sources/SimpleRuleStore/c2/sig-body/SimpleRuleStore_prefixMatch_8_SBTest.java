package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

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
        SimpleRuleStore store = new SimpleRuleStore();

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
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");
        matchingPath.addElement("file"); // any element after the star

        Supplier<Action> result = store.prefixMatch(matchingPath);

        // The result must be the supplier associated with the longest selector.
        assertThat("A matching supplier should be returned", result, notNullValue());
        assertSame("The longest‑matching selector's supplier should be chosen", supplierLong, result.get());

        // -----------------------------------------------------------------
        // Build an ElementPath that does NOT match any selector ending with '*'.
        // The method should return null.
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("root");
        nonMatchingPath.addElement("child");

        Supplier<Action> nullResult = store.prefixMatch(nonMatchingPath);
        assertNull("No selector matches, so null should be returned", nullResult);
    }
}
