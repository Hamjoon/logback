package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#fullPathMatch(ElementPath)}.
 */
public class SimpleRuleStore_fullPathMatch_8_SBTest {

    /**
     * Utility that adds an element name to an {@link ElementPath} via reflection.
     * This works even if the {@code addElement(String)} method is not public
     * in the version of Logback used for the test.
     */
    private static void addElement(ElementPath path, String element) {
        try {
            Method m = ElementPath.class.getDeclaredMethod("addElement", String.class);
            m.setAccessible(true);
            m.invoke(path, element);
        } catch (Exception e) {
            throw new RuntimeException("Unable to add element to ElementPath", e);
        }
    }

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store with a mock Context and a mock supplier
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        @SuppressWarnings("unchecked")
        Supplier<Action> mockSupplier = (Supplier<Action>) Mockito.mock(Supplier.class);
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, mockSupplier);

        // Matching element path: a/b
        ElementPath matchingPath = new ElementPath();
        addElement(matchingPath, "a");
        addElement(matchingPath, "b");

        // Act – look up the supplier for the matching path
        Supplier<Action> resultMatching = ruleStore.fullPathMatch(matchingPath);

        // Assert – the supplier returned must be the one we registered
        assertThat(resultMatching, Matchers.sameInstance(mockSupplier));

        // Non‑matching element path: a/c
        ElementPath nonMatchingPath = new ElementPath();
        addElement(nonMatchingPath, "a");
        addElement(nonMatchingPath, "c");

        // Act – look up the supplier for a non‑matching path
        Supplier<Action> resultNonMatching = ruleStore.fullPathMatch(nonMatchingPath);

        // Assert – no rule should be found, i.e. null is returned
        assertNull(resultNonMatching);
    }
}
