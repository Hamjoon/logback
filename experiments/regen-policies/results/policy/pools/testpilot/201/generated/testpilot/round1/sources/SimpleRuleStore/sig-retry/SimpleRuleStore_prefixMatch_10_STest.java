package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_prefixMatch_10_STest {

    @Test
    public void testPrefixMatch() {
        // -----------------------------------------------------------------
        // 1. Set‑up the SimpleRuleStore (it needs a Context instance)
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        // -----------------------------------------------------------------
        // 2. Mock actions that will be returned by the suppliers
        // -----------------------------------------------------------------
        Action actionRoot = Mockito.mock(Action.class);
        Action actionAppender = Mockito.mock(Action.class);
        Action actionFile = Mockito.mock(Action.class);

        // -----------------------------------------------------------------
        // 3. Build ElementPath instances (the class only accepts a List<String>)
        // -----------------------------------------------------------------
        ElementPath pathRoot = new ElementPath(Arrays.asList("configuration"));
        ElementPath pathAppender = new ElementPath(Arrays.asList("configuration", "appender"));
        ElementPath pathFile = new ElementPath(Arrays.asList("configuration", "appender", "file"));

        // -----------------------------------------------------------------
        // 4. Register rules – each rule is a Supplier that returns the mock Action
        //    SimpleRuleStore works with ElementSelector, not ElementPath.
        // -----------------------------------------------------------------
        ElementSelector selectorRoot = new ElementSelector("configuration");
        ElementSelector selectorAppender = new ElementSelector("configuration/appender");
        ElementSelector selectorFile = new ElementSelector("configuration/appender/file");

        store.addRule(selectorRoot, () -> actionRoot);
        store.addRule(selectorAppender, () -> actionAppender);
        store.addRule(selectorFile, () -> actionFile);

        // -----------------------------------------------------------------
        // 5. Exact match – the supplier for the exact path should be returned
        // -----------------------------------------------------------------
        Supplier<Action> exactSupplier = store.prefixMatch(pathFile);
        assertNotNull("Exact match should not be null", exactSupplier);
        assertSame("Exact match must return the registered action", actionFile, exactSupplier.get());

        // -----------------------------------------------------------------
        // 6. Longer path – the longest registered prefix (pathFile) should be matched
        // -----------------------------------------------------------------
        ElementPath longerPath = new ElementPath(Arrays.asList("configuration", "appender", "file", "encoder"));
        Supplier<Action> longerSupplier = store.prefixMatch(longerPath);
        assertNotNull("Longer path should match the longest prefix", longerSupplier);
        assertSame("Longest prefix must return the action for pathFile", actionFile, longerSupplier.get());

        // -----------------------------------------------------------------
        // 7. Intermediate path – matches the 'appender' rule (pathAppender)
        // -----------------------------------------------------------------
        ElementPath intermediatePath = new ElementPath(Arrays.asList("configuration", "appender", "layout"));
        Supplier<Action> intermediateSupplier = store.prefixMatch(intermediatePath);
        assertNotNull("Intermediate path should match the 'appender' prefix", intermediateSupplier);
        assertSame("Intermediate prefix must return the action for pathAppender", actionAppender, intermediateSupplier.get());

        // -----------------------------------------------------------------
        // 8. No matching prefix – should return null
        // -----------------------------------------------------------------
        ElementPath noMatchPath = new ElementPath(Arrays.asList("configuration", "root"));
        assertNull("Path with no registered prefix must return null", store.prefixMatch(noMatchPath));
    }
}
