package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SimpleRuleStore#fullPathMatch(ElementPath)}.
 */
public class SimpleRuleStore_fullPathMatch_8_SBTest {

    /**
     * Helper that adds an element to an {@link ElementPath} via reflection.
     * This works regardless of the visibility or exact signature of the
     * {@code addElement} method in the version of Logback that is under test.
     */
    private static void addElement(ElementPath path, String element) {
        try {
            // Most Logback versions expose a method named "addElement" that takes a String.
            // If the method signature changes, this reflective call will surface the problem
            // as a test failure rather than a compilation error.
            Method m = ElementPath.class.getMethod("addElement", String.class);
            m.invoke(path, element);
        } catch (Exception e) {
            throw new RuntimeException("Unable to add element to ElementPath via reflection", e);
        }
    }

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store (requires a Context) and register a selector → supplier mapping
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // selector that matches the full path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");
        Supplier<Action> supplier = () -> Mockito.mock(Action.class);
        store.addRule(selector, supplier);

        // Act – query with a matching ElementPath
        ElementPath matchingPath = new ElementPath();
        addElement(matchingPath, "configuration");
        addElement(matchingPath, "appender");
        Supplier<Action> matchedSupplier = store.fullPathMatch(matchingPath);

        // Assert – the supplier returned must be the one we registered
        assertThat(matchedSupplier, sameInstance(supplier));

        // Act – query with a non‑matching ElementPath
        ElementPath nonMatchingPath = new ElementPath();
        addElement(nonMatchingPath, "configuration");
        addElement(nonMatchingPath, "logger");
        Supplier<Action> nonMatchedSupplier = store.fullPathMatch(nonMatchingPath);

        // Assert – no rule should be found, thus null is returned
        assertNull(nonMatchedSupplier);
    }
}
