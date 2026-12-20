package ch.qos.logback.core.joran.spi;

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
        // Arrange: create a rule store and register a rule for a two‑element path
        SimpleRuleStore store = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);

        ElementPath rulePath = new ElementPath();
        rulePath.add("configuration");
        rulePath.add("appender");
        store.addRule(rulePath, mockAction);

        // Act 1: query with a longer path that contains the rule path as its prefix (middle match)
        ElementPath longerPath = new ElementPath();
        longerPath.add("configuration");
        longerPath.add("appender");
        longerPath.add("file");

        Supplier<Action> supplier = store.middleMatch(longerPath);

        // Assert 1: a supplier is returned and it supplies the registered action
        assertNotNull("Expected a non‑null Supplier for a matching middle path", supplier);
        assertSame("Supplier should return the Action that was registered for the rule path",
                mockAction, supplier.get());

        // Act 2: query with a path that does not contain the rule path
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.add("configuration");
        nonMatchingPath.add("logger");

        Supplier<Action> nullSupplier = store.middleMatch(nonMatchingPath);

        // Assert 2: no supplier should be returned for a non‑matching path
        assertNull("Expected null Supplier when there is no middle match", nullSupplier);
    }
}
