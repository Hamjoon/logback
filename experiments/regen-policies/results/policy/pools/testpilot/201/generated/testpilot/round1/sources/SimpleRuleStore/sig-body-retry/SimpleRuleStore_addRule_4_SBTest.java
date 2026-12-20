package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_addRule_4_SBTest {

    /**
     * Tests {@link SimpleRuleStore#addRule(ElementSelector, String)} for both a successful
     * instantiation of an {@link Action} and the error handling path when the class
     * cannot be instantiated.
     */
    @Test
    public void testAddRule() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Provide a concrete Context (ContextBase is a simple implementation).
        Context context = new ContextBase();

        // SimpleRuleStore requires a Context in its constructor.
        SimpleRuleStore store = Mockito.spy(new SimpleRuleStore(context));

        // A simple Action implementation used for the successful case.
        // It only needs to implement the abstract methods of Action.
        class TestAction extends Action {
            @Override public void begin(SaxEventInterpretationContext ctx, String name, Attributes attr) {}
            @Override public void end(SaxEventInterpretationContext ctx, String name) {}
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

        // Retrieve the internal rule map via reflection (SimpleRuleStore does not expose a public getAction method).
        Field ruleMapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Action> ruleMap = (Map<ElementSelector, Action>) ruleMapField.get(store);

        // Assert that the rule was added and the stored Action is of the expected type.
        Action retrieved = ruleMap.get(selectorSuccess);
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
        assertNull("No Action should be stored for an invalid class name", ruleMap.get(selectorFail));

        // Verify that addError was invoked with a message containing the problematic class name.
        Mockito.verify(store, Mockito.atLeastOnce())
                .addError(Mockito.contains(invalidClassName), Mockito.any(Throwable.class));
    }
}
