package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_prefixMatch_10_STest {

    @Test
    public void testPrefixMatch() {
        // Create the rule store
        SimpleRuleStore store = new SimpleRuleStore();

        // Mock actions that will be returned by the suppliers
        Action actionRoot = Mockito.mock(Action.class);
        Action actionAppender = Mockito.mock(Action.class);
        Action actionFile = Mockito.mock(Action.class);

        // Define element paths
        ElementPath pathRoot = new ElementPath("configuration");
        ElementPath pathAppender = new ElementPath("configuration", "appender");
        ElementPath pathFile = new ElementPath("configuration", "appender", "file");

        // Register rules – each rule is a Supplier that returns the corresponding mock Action
        store.addRule(pathRoot, () -> actionRoot);
        store.addRule(pathAppender, () -> actionAppender);
        store.addRule(pathFile, () -> actionFile);

        // 1. Exact match – the supplier for the exact path should be returned
        Supplier<Action> exactSupplier = store.prefixMatch(pathFile);
        assertNotNull("Exact match should not be null", exactSupplier);
        assertSame("Exact match must return the registered action", actionFile, exactSupplier.get());

        // 2. Longer path – the longest registered prefix (pathFile) should be matched
        ElementPath longerPath = new ElementPath("configuration", "appender", "file", "encoder");
        Supplier<Action> longerSupplier = store.prefixMatch(longerPath);
        assertNotNull("Longer path should match the longest prefix", longerSupplier);
        assertSame("Longest prefix must return the action for pathFile", actionFile, longerSupplier.get());

        // 3. Intermediate path – matches the 'appender' rule (pathAppender)
        ElementPath intermediatePath = new ElementPath("configuration", "appender", "layout");
        Supplier<Action> intermediateSupplier = store.prefixMatch(intermediatePath);
        assertNotNull("Intermediate path should match the 'appender' prefix", intermediateSupplier);
        assertSame("Intermediate prefix must return the action for pathAppender", actionAppender, intermediateSupplier.get());

        // 4. No matching prefix – should return null
        ElementPath noMatchPath = new ElementPath("configuration", "root");
        assertNull("Path with no registered prefix must return null", store.prefixMatch(noMatchPath));
    }
}
