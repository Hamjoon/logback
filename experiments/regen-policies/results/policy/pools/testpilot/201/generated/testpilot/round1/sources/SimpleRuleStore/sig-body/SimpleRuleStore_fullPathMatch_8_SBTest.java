package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNull;

/**
 * Tests for {@link SimpleRuleStore#fullPathMatch(ElementPath)}.
 */
public class SimpleRuleStore_fullPathMatch_8_SBTest {

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store and register a selector → supplier mapping
        SimpleRuleStore store = new SimpleRuleStore();

        // selector that matches the full path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");
        Supplier<Action> supplier = () -> Mockito.mock(Action.class);
        store.addRule(selector, supplier);

        // Act – query with a matching ElementPath
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");
        Supplier<Action> matchedSupplier = store.fullPathMatch(matchingPath);

        // Assert – the supplier returned must be the one we registered
        assertThat(matchedSupplier, sameInstance(supplier));

        // Act – query with a non‑matching ElementPath
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");
        Supplier<Action> nonMatchedSupplier = store.fullPathMatch(nonMatchingPath);

        // Assert – no rule should be found, thus null is returned
        assertNull(nonMatchedSupplier);
    }
}
