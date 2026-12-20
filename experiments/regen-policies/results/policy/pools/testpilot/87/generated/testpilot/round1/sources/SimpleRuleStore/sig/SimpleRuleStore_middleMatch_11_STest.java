package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_11_STest {

    @Test
    public void testMiddleMatch() {
        // Arrange – create a SimpleRuleStore and register a rule that contains a wildcard in the middle
        SimpleRuleStore store = new SimpleRuleStore();

        ElementPath rulePath = new ElementPath();
        rulePath.addElement("configuration");
        rulePath.addElement("appender");
        rulePath.addElement("*");          // wildcard
        rulePath.addElement("encoder");

        Action mockAction = Mockito.mock(Action.class);
        store.addRule(rulePath, mockAction);

        // Act – ask the store for a middle‑match on a concrete path that should match the wildcard rule
        ElementPath concretePath = new ElementPath();
        concretePath.addElement("configuration");
        concretePath.addElement("appender");
        concretePath.addElement("FILE");   // concrete element that should match the "*"
        concretePath.addElement("encoder");

        Supplier<Action> supplier = store.middleMatch(concretePath);

        // Assert – a supplier must be returned and it must supply the same Action instance
        assertNotNull("middleMatch should return a non‑null Supplier for a matching path", supplier);
        assertSame("Supplier should return the Action that was registered for the rule", mockAction, supplier.get());

        // Also verify that a non‑matching path yields null
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("appender");
        nonMatchingPath.addElement("FILE");
        nonMatchingPath.addElement("layout"); // does not match the rule's last element

        assertNull("middleMatch should return null for a non‑matching path", store.middleMatch(nonMatchingPath));
    }
}
