package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_addRule_4_SBTest {

    /**
     * Tests SimpleRuleStore#addRule(ElementSelector, String) for both a successful
     * instantiation of an {@link Action} and the error handling path when the class
     * cannot be instantiated.
     */
    @Test
    public void testAddRule() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Spy on SimpleRuleStore so we can verify that addError is (or is not) called.
        SimpleRuleStore store = Mockito.spy(new SimpleRuleStore());

        // Provide a concrete Context (ContextBase is a simple implementation).
        Context context = new ContextBase();
        store.setContext(context);

        // A simple Action implementation used for the successful case.
        // It only needs to implement the LifeCycle methods.
        class TestAction extends Action {
            @Override public void start() {}
            @Override public void stop() {}
        }

        // --------------------------------------------------------------------
        // Successful instantiation path
        // --------------------------------------------------------------------
        ElementSelector selectorSuccess = new ElementSelector("testSuccess");
        String validClassName = TestAction.class.getName();

        // Act
        store.addRule(selectorSuccess, validClassName);

        // Assert that the rule was added and the stored Action is of the expected type.
        Action retrieved = store.getAction(selectorSuccess);
        assertNotNull("Action should have been added for a valid class name", retrieved);
        assertThat(retrieved, instanceOf(TestAction.class));

        // Verify that no error was reported for the successful case.
        Mockito.verify(store, Mockito.never())
                .addError(Mockito.matches("Could not instantiate class \\[.*\\]"), Mockito.any(Throwable.class));

        // --------------------------------------------------------------------
        // Failure instantiation path
        // --------------------------------------------------------------------
        ElementSelector selectorFail = new ElementSelector("testFail");
        String invalidClassName = "non.existent.FakeAction";

        // Act
        store.addRule(selectorFail, invalidClassName);

        // The rule should not be added.
        assertNull("No Action should be stored for an invalid class name", store.getAction(selectorFail));

        // Verify that addError was invoked with a message containing the problematic class name.
        Mockito.verify(store, Mockito.atLeastOnce())
                .addError(Mockito.contains(invalidClassName), Mockito.any(Throwable.class));
    }
}
