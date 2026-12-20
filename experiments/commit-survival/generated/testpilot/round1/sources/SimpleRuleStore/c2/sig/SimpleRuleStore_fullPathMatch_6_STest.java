package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_STest {

    @Test
    public void testFullPathMatch() {
        // create the rule store and add two rules
        SimpleRuleStore store = new SimpleRuleStore();

        Action matchedAction = Mockito.mock(Action.class);
        Supplier<Action> matchedSupplier = () -> matchedAction;
        store.addRule("a/b", matchedSupplier);

        Action otherAction = Mockito.mock(Action.class);
        Supplier<Action> otherSupplier = () -> otherAction;
        store.addRule("c/d", otherSupplier);

        // mock an ElementPath that matches only the first pattern
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Mockito.when(elementPath.matches(Mockito.anyString()))
                .thenAnswer(invocation -> {
                    String pattern = invocation.getArgument(0);
                    return "a/b".equals(pattern);
                });

        // the store should return the supplier associated with "a/b"
        Supplier<Action> result = store.fullPathMatch(elementPath);
        assertNotNull("A matching supplier should be returned", result);
        assertSame("The returned supplier must be the one registered for the matching pattern",
                matchedSupplier, result);

        // now make the mock report no matches at all
        Mockito.when(elementPath.matches(Mockito.anyString())).thenReturn(false);

        // the store should now return null
        Supplier<Action> noMatchResult = store.fullPathMatch(elementPath);
        assertNull("When no pattern matches, fullPathMatch must return null", noMatchResult);
    }
}
