package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#toString()}.
 */
public class SimpleRuleStore_toString_12_SBTest {

    @Test
    public void testToString() {
        // 1. Empty store – should show an empty map
        SimpleRuleStore emptyStore = new SimpleRuleStore();
        String emptyString = emptyStore.toString();

        assertThat(emptyString, startsWith("SimpleRuleStore ( "));
        assertThat(emptyString, containsString("rules = {}"));
        assertThat(emptyString, endsWith("  )"));

        // 2. Store with a single rule – the map representation must contain the key
        SimpleRuleStore store = new SimpleRuleStore();

        // create a mock Action (Action is abstract, Mockito can mock it)
        Action mockAction = Mockito.mock(Action.class);
        // add a rule with a known element path
        String elementPath = "myElement";
        store.addRule(elementPath, mockAction);

        String withRuleString = store.toString();

        // The string must still start and end with the same delimiters
        assertThat(withRuleString, startsWith("SimpleRuleStore ( "));
        assertThat(withRuleString, endsWith("  )"));

        // The map part must contain the element path as a key
        assertThat(withRuleString, containsString("rules = {"));
        assertThat(withRuleString, containsString(elementPath + "="));

        // The map's toString will include the mock's class name (a proxy class);
        // we only need to be sure the key appears and the map is not empty.
        assertThat(withRuleString, not(containsString("rules = {}")));
    }
}
