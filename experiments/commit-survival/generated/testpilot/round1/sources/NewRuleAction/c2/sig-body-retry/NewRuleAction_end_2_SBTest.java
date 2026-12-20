package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.JoranInterpreter;          // correct import for the Joran interpreter
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NewRuleAction;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_SBTest {

    /**
     * Verify that {@link NewRuleAction#end(InterpretationContext, String)} correctly
     * pops the {@link ElementSelector} from the context stack, instantiates the supplied
     * action class and registers the rule with the {@link JoranInterpreter}.
     */
    @Test
    public void testEnd() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // Mock the interpretation context and its interpreter
        InterpretationContext ec = mock(InterpretationContext.class);
        JoranInterpreter interpreter = mock(JoranInterpreter.class);
        when(ec.getJoranInterpreter()).thenReturn(interpreter);

        // Simulate a simple object stack inside the mocked context
        Deque<Object> stack = new ArrayDeque<>();
        doAnswer(invocation -> {
            stack.push(invocation.getArgument(0));
            return null;
        }).when(ec).pushObject(any());
        when(ec.peekObject()).thenAnswer(invocation -> stack.peek());
        doAnswer(invocation -> {
            stack.pop();
            return null;
        }).when(ec).popObject();

        // Mock the XML attributes used by begin()
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("pattern")).thenReturn("myPattern");
        when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // Execute begin() to initialise internal state and push the selector
        action.begin(ec, "newRule", attrs);
        assertEquals("selector should be on the stack after begin()", 1, stack.size());

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        action.end(ec, "newRule");

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Verify that the rule was added to the interpreter with the correct selector
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        verify(interpreter).addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // The selector's string representation contains the pattern we supplied
        assertThat("selector pattern", selectorCaptor.getValue().toString(), containsString("myPattern"));
        assertThat("registered action type", actionCaptor.getValue(), instanceOf(DummyAction.class));

        // The stack must be empty after end()
        assertTrue("stack should be empty after end()", stack.isEmpty());
    }

    /**
     * Minimal concrete {@link Action} implementation used for instantiation
     * by {@link NewRuleAction#end(...)}.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ec, String localName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ec, String name) {
            // no‑op
        }
    }
}
