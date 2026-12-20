package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_SBTest {

    /**
     * Helper that uses reflection to add an element to an {@link ElementPath}.
     * This avoids compile‑time coupling to a specific version of the Logback API
     * where {@code addElement(String)} might be package‑private or absent.
     */
    private static void addElementReflectively(ElementPath path, String element) {
        try {
            Method m = ElementPath.class.getMethod("addElement", String.class);
            m.invoke(path, element);
        } catch (NoSuchMethodException e) {
            // If the method truly does not exist, fall back to the constructor that accepts a list.
            // This block is kept for completeness; in most Logback versions the method exists.
            throw new IllegalStateException(
                    "ElementPath does not have an addElement(String) method in this Logback version.", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store with a mocked Context and register a rule with a known selector
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        // mock Action to be returned by the supplier
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> actionSupplier = () -> mockAction;

        // selector that expects the full path "a/b"
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, actionSupplier);

        // Act – matching path
        ElementPath matchingPath = new ElementPath();
        addElementReflectively(matchingPath, "a");
        addElementReflectively(matchingPath, "b");

        Supplier<Action> matchedSupplier = ruleStore.fullPathMatch(matchingPath);

        // Assert – the supplier is found and returns the mock action
        assertNotNull("A matching supplier should be returned", matchedSupplier);
        assertSame("The returned supplier should be the one that was registered",
                actionSupplier, matchedSupplier);
        assertSame("The supplier should produce the mock Action",
                mockAction, matchedSupplier.get());

        // Act – non‑matching path
        ElementPath nonMatchingPath = new ElementPath();
        addElementReflectively(nonMatchingPath, "a");
        addElementReflectively(nonMatchingPath, "c");

        Supplier<Action> nonMatchedSupplier = ruleStore.fullPathMatch(nonMatchingPath);

        // Assert – no supplier should be found for a non‑matching path
        assertNull("No supplier should be returned for a non‑matching path", nonMatchedSupplier);
    }
}
