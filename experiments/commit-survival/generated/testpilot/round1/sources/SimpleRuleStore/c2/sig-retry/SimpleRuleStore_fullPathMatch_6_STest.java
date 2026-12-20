package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_STest {

    @Test
    public void testFullPathMatch() {
        // create a mock Context required by SimpleRuleStore's constructor
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);

        // create two actions and their suppliers
        Action matchedAction = Mockito.mock(Action.class);
        Supplier<Action> matchedSupplier = () -> matchedAction;

        Action otherAction = Mockito.mock(Action.class);
        Supplier<Action> otherSupplier = () -> otherAction;

        // create ElementSelectors that correspond to the patterns used in the test
        ElementSelector selectorA = new ElementSelector("a/b");
        ElementSelector selectorC = new ElementSelector("c/d");

        // register the rules using the selectors
        store.addRule(selectorA, matchedSupplier);
        store.addRule(selectorC, otherSupplier);

        // mock an ElementPath that reports a match only for selectorA
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        Mockito.when(elementPath.matches(Mockito.any(ElementSelector.class)))
                .thenAnswer(invocation -> {
                    ElementSelector sel = invocation.getArgument(0);
                    return selectorA.equals(sel);   // true only for "a/b"
                });

        // the store should return the supplier associated with "a/b"
        Supplier<Action> result = store.fullPathMatch(elementPath);
        assertNotNull("A matching supplier should be returned", result);
        assertSame("The returned supplier must be the one registered for the matching pattern",
                matchedSupplier, result);

        // now make the mock report no matches at all
        Mockito.when(elementPath.matches(Mockito.any(ElementSelector.class))).thenReturn(false);

        // the store should now return null
        Supplier<Action> noMatchResult = store.fullPathMatch(elementPath);
        assertNull("When no pattern matches, fullPathMatch must return null", noMatchResult);
    }
}
