package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_prefixMatch_8_STest {

    @Test
    public void testPrefixMatch() {
        // Arrange: create a rule store with a (mocked) Context
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        // mock Action that will be returned by the supplier
        Action mockAction = Mockito.mock(Action.class);

        // Register a rule for the selector "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");
        Supplier<Action> actionSupplier = () -> mockAction;
        ruleStore.addRule(selector, actionSupplier);

        // ---- Exact match ----------------------------------------------------
        ElementPath exactMatchPath = new ElementPath(List.of("configuration", "appender"));
        Supplier<Action> exactSupplier = ruleStore.prefixMatch(exactMatchPath);
        assertNotNull("Exact match should produce a supplier", exactSupplier);
        assertSame("Supplier should return the registered Action", mockAction, exactSupplier.get());

        // ---- Longer path with matching prefix --------------------------------
        ElementPath longerPath = new ElementPath(List.of("configuration", "appender", "file"));
        Supplier<Action> longerSupplier = ruleStore.prefixMatch(longerPath);
        assertNotNull("Longer path with matching prefix should produce a supplier", longerSupplier);
        assertSame("Supplier for longer path should return the same registered Action",
                mockAction, longerSupplier.get());

        // ---- Unrelated path --------------------------------------------------
        ElementPath unrelatedPath = new ElementPath(List.of("configuration", "logger"));
        Supplier<Action> nullSupplier = ruleStore.prefixMatch(unrelatedPath);
        assertNull("Unrelated path should not match any rule", nullSupplier);
    }
}
