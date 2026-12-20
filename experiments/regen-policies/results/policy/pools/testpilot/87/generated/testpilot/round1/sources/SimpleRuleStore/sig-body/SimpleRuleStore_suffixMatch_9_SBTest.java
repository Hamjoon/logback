package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_SBTest {

    @Test
    public void testSuffixMatch() {
        // -----------------------------------------------------------------
        // Arrange – create a SimpleRuleStore and populate it with three rules:
        //   1) a suffix pattern that matches only the last element
        //   2) a non‑suffix (exact) pattern – should never be considered
        //   3) a longer suffix pattern that matches the last two elements
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        // mock actions for each rule
        Action action1 = Mockito.mock(Action.class);
        Action action2 = Mockito.mock(Action.class);
        Action action3 = Mockito.mock(Action.class);

        // selectors
        ElementSelector selector1 = new ElementSelector("*/appender");                     // matches ".../appender"
        ElementSelector selector2 = new ElementSelector("configuration/appender");        // exact match – not a suffix pattern
        ElementSelector selector3 = new ElementSelector("*/configuration/appender");      // matches ".../configuration/appender"

        // add rules to the store
        store.addRule(selector1, () -> action1);
        store.addRule(selector2, () -> action2);
        store.addRule(selector3, () -> action3);

        // -----------------------------------------------------------------
        // Act – build an ElementPath that represents the XML path
        //        <configuration><appender>...</appender></configuration>
        // -----------------------------------------------------------------
        ElementPath elementPath = new ElementPath();
        elementPath.addElement("configuration");
        elementPath.addElement("appender");

        // -----------------------------------------------------------------
        // Assert – suffixMatch should return the supplier belonging to the
        //          longest matching suffix selector (selector3)
        // -----------------------------------------------------------------
        Supplier<Action> resultSupplier = store.suffixMatch(elementPath);
        assertNotNull("suffixMatch should have found a matching rule", resultSupplier);
        assertSame("The longest matching suffix rule should be returned", action3, resultSupplier.get());

        // -----------------------------------------------------------------
        // Additional check – a path that does not match any suffix pattern
        // -----------------------------------------------------------------
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("different");
        nonMatchingPath.addElement("node");

        assertNull("suffixMatch must return null when no suffix pattern matches",
                store.suffixMatch(nonMatchingPath));
    }
}
