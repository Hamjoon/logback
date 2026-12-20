package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a real interpreter with a real Context
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // The constructor of SaxEventInterpreter requires a RuleStore,
        // an ElementPath and a List<SaxEvent>.  We can safely mock the
        // first two and provide an empty list for the events.
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, mockRuleStore, mockElementPath, emptyEventList);

        // mock Action and Attributes
        Action mockAction = Mockito.mock(Action.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String tagName = "testTag";

        // ------------------------------------------------------------
        // Capture private fields that the method should interact with
        // ------------------------------------------------------------
        // 1. the InterpretationContext used by the interpreter
        Field icField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        InterpretationContext ic = (InterpretationContext) icField.get(interpreter);

        // 2. the internal action stack
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        int sizeBefore = actionStack.size();

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        interpreter.callBeginAction(mockAction, tagName, mockAttrs);

        // ------------------------------------------------------------
        // Assert – verify interactions with the Action
        // ------------------------------------------------------------
        // the interpreter must set the context on the action
        Mockito.verify(mockAction).setContext(context);
        // the interpreter must set the same InterpretationContext on the action
        Mockito.verify(mockAction).setInterpretationContext(ic);
        // the interpreter must set the element name on the action
        // (in newer Logback versions the method is called setElementName)
        Mockito.verify(mockAction).setElementName(tagName);
        // the interpreter must call begin with the InterpretationContext,
        // the tag name and the supplied attributes
        Mockito.verify(mockAction).begin(ic, tagName, mockAttrs);

        // ------------------------------------------------------------
        // Assert – verify the internal stack state
        // ------------------------------------------------------------
        assertThat("action stack size should increase by one", actionStack.size(),
                is(sizeBefore + 1));
        assertThat("the top of the stack should be the action we passed",
                actionStack.peek(), sameInstance(mockAction));
    }
}
