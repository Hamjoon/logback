package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_addRule_3_STest {

    @Test
    public void testAddRule() {
        // Arrange: create the rule store and the selector we will use
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ElementSelector selector = new ElementSelector("test");

        // Create a mock Action and a mock Supplier that returns that Action
        Action mockAction = Mockito.mock(Action.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> mockSupplier = (Supplier<Action>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn(mockAction);

        // Act: add the rule to the store
        ruleStore.addRule(selector, mockSupplier);

        // Retrieve the action for a matching element path
        ElementPath matchingPath = ElementPath.createPath("test");
        Action retrievedAction = ruleStore.getAction(matchingPath);

        // Assert: the retrieved action should be the one supplied by the supplier
        assertThat(retrievedAction, is(sameInstance(mockAction)));

        // Verify that the supplier's get() method was invoked at least once
        Mockito.verify(mockSupplier, Mockito.atLeastOnce()).get();

        // Also verify that a non‑matching path yields null (negative case)
        ElementPath nonMatchingPath = ElementPath.createPath("other");
        assertNull(ruleStore.getAction(nonMatchingPath));
    }
}
