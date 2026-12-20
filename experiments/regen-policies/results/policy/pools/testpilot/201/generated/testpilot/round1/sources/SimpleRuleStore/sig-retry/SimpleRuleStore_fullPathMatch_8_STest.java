package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SimpleRuleStore#fullPathMatch(ElementPath)}.
 */
public class SimpleRuleStore_fullPathMatch_8_STest {

    @Test
    public void testFullPathMatch() {
        // -----------------------------------------------------------------
        // Arrange: create a rule store (it needs a Context) and register a rule
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        Action mockAction = Mockito.mock(Action.class);
        // the selector that matches the concrete path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");
        // register the rule – we use a Supplier that simply returns the mock action
        ruleStore.addRule(selector, () -> mockAction);

        // --------------------------------------------------------------
        // Build an ElementPath that exactly matches the registered pattern
        // --------------------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");

        // -----------------------------------------------------------------
        // Act: ask the store for a full‑path match supplier for the matching path
        // -----------------------------------------------------------------
        Supplier<Action> matchingSupplier = ruleStore.fullPathMatch(matchingPath);

        // --------------------------------------------------------------
        // Assert: a non‑null supplier is returned and it supplies the mock
        // --------------------------------------------------------------
        assertThat(matchingSupplier, is(notNullValue()));
        Action suppliedAction = matchingSupplier.get();
        assertSame("The supplied Action should be the one registered for the pattern",
                mockAction, suppliedAction);

        // --------------------------------------------------------------
        // Build an ElementPath that does NOT match any registered pattern
        // --------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");

        // -----------------------------------------------------------------
        // Act: ask the store for a full‑path match supplier for the non‑matching path
        // -----------------------------------------------------------------
        Supplier<Action> nonMatchingSupplier = ruleStore.fullPathMatch(nonMatchingPath);

        // --------------------------------------------------------------
        // Assert: the store should return null (no supplier) for a non‑matching path
        // --------------------------------------------------------------
        assertThat(nonMatchingSupplier, is(nullValue()));
    }
}
