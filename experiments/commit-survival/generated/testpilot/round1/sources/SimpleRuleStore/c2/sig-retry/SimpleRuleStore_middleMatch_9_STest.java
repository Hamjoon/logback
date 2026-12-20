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
public class SimpleRuleStore_middleMatch_9_STest {

    @Test
    public void testMiddleMatch() {
        // Arrange: create a rule store (requires a Context) and register a rule for a two‑element path
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);
        Action mockAction = Mockito.mock(Action.class);

        // Build the selector path "configuration/appender"
        ElementPath rulePath = new ElementPath();
        rulePath.addElement("configuration");
        rulePath.addElement("appender");
        ElementSelector selector = new ElementSelector(rulePath);

        // Register the rule using a Supplier that returns the mock Action
        store.addRule(selector, () -> mockAction);

        // Act 1: query with a longer path that contains the rule path as its prefix (middle match)
        ElementPath longerPath = new ElementPath();
        longerPath.addElement("configuration");
        longerPath.addElement("appender");
        longerPath.addElement("file");

        Supplier<Action> supplier = store.middleMatch(longerPath);

        // Assert 1: a supplier is returned and it supplies the registered action
        assertNotNull("Expected a non‑null Supplier for a matching middle path", supplier);
        assertSame("Supplier should return the Action that was registered for the rule path",
                mockAction, supplier.get());

        // Act 2: query with a path that does not contain the rule path
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");

        Supplier<Action> nullSupplier = store.middleMatch(nonMatchingPath);

        // Assert 2: no supplier should be returned for a non‑matching path
        assertNull("Expected null Supplier when there is no middle match", nullSupplier);
    }
}
