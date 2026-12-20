package ch.qos.logback.core.joran.spi;

// Logback core classes
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.Action;

// JUnit & Mockito
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#suffixMatch(ElementPath)}.
 */
public class SimpleRuleStore_suffixMatch_7_SBTest {

    @Test
    public void testSuffixMatch() {
        // SimpleRuleStore needs a Context – mock it.
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Two mock actions wrapped in Suppliers
        Supplier<Action> shortSupplier = () -> Mockito.mock(Action.class);
        Supplier<Action> longSupplier  = () -> Mockito.mock(Action.class);

        // Add suffix rules:
        //  *appender          – matches any path ending with "appender"
        //  *appender/file    – matches any path ending with "appender/file"
        store.addRule(new ElementSelector("*appender"), shortSupplier);
        store.addRule(new ElementSelector("*appender/file"), longSupplier);

        // Build an ElementPath that ends with "appender/file"
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        path.addElement("file");

        // The longest matching suffix rule should be returned
        Supplier<Action> result = store.suffixMatch(path);
        assertNotNull("suffixMatch should return a non‑null Supplier for a matching suffix", result);
        assertSame("The longest matching suffix rule (*appender/file) should be selected",
                longSupplier, result);

        // Verify that a path matching only the shorter suffix returns the short supplier
        ElementPath shortPath = new ElementPath();
        shortPath.addElement("configuration");
        shortPath.addElement("appender");
        Supplier<Action> shortResult = store.suffixMatch(shortPath);
        assertNotNull("suffixMatch should return a non‑null Supplier for the short suffix", shortResult);
        assertSame("The shorter suffix rule (*appender) should be selected when the longer one does not match",
                shortSupplier, shortResult);

        // Verify that a non‑matching path yields null
        ElementPath noMatchPath = new ElementPath();
        noMatchPath.addElement("configuration");
        noMatchPath.addElement("logger");
        assertNull("suffixMatch should return null when no suffix pattern matches",
                store.suffixMatch(noMatchPath));
    }
}
