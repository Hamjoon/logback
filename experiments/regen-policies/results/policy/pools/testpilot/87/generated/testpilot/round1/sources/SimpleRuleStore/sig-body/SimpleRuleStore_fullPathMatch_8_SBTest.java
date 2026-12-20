package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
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

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store and a mock supplier
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        @SuppressWarnings("unchecked")
        Supplier<Action> mockSupplier = (Supplier<Action>) Mockito.mock(Supplier.class);
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, mockSupplier);

        // Matching element path: a/b
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a");
        matchingPath.addElement("b");

        // Act – look up the supplier for the matching path
        Supplier<Action> resultMatching = ruleStore.fullPathMatch(matchingPath);

        // Assert – the supplier returned must be the one we registered
        assertThat(resultMatching, Matchers.sameInstance(mockSupplier));

        // Non‑matching element path: a/c
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("a");
        nonMatchingPath.addElement("c");

        // Act – look up the supplier for a non‑matching path
        Supplier<Action> resultNonMatching = ruleStore.fullPathMatch(nonMatchingPath);

        // Assert – no rule should be found, i.e. null is returned
        assertNull(resultNonMatching);
    }
}
