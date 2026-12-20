package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#prefixMatch(ElementPath)}.
 */
public class SimpleRuleStore_prefixMatch_8_STest {

    @Test
    public void testPrefixMatch() {
        // Arrange: create a rule store and register a rule for a specific element path
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // mock Action that will be returned by the supplier
        Action mockAction = Mockito.mock(Action.class);

        // the path we register a rule for: <configuration><appender>
        ElementPath registeredPath = new ElementPath("configuration", "appender");
        ruleStore.addRule(registeredPath, mockAction);

        // Act & Assert: exact match should return a non‑null supplier that yields the same Action
        ElementPath exactMatchPath = new ElementPath("configuration", "appender");
        Supplier<Action> exactSupplier = ruleStore.prefixMatch(exactMatchPath);
        assertNotNull("Exact match should produce a supplier", exactSupplier);
        assertSame("Supplier should return the registered Action", mockAction, exactSupplier.get());

        // Act & Assert: a longer path that has the registered path as a prefix should also match
        ElementPath longerPath = new ElementPath("configuration", "appender", "file");
        Supplier<Action> longerSupplier = ruleStore.prefixMatch(longerPath);
        assertNotNull("Longer path with matching prefix should produce a supplier", longerSupplier);
        assertSame("Supplier for longer path should return the same registered Action", mockAction, longerSupplier.get());

        // Act & Assert: a completely unrelated path must not match and should return null
        ElementPath unrelatedPath = new ElementPath("configuration", "logger");
        Supplier<Action> nullSupplier = ruleStore.prefixMatch(unrelatedPath);
        assertNull("Unrelated path should not match any rule", nullSupplier);
    }
}
