package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.BodyAware;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // ---------- common test data ----------
        Context mockContext = mock(Context.class);
        RuleStore mockRuleStore = mock(RuleStore.class);
        ElementPath mockElementPath = mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // ---------- scenario 1 : non‑empty, trimmed body ----------
        // Create a mock Action that also implements BodyAware so we can verify setBody(...)
        BodyAware mockAction = mock(BodyAware.class);

        // Real interpreter (no spying needed)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Push the mock action onto the interpreter's internal action stack
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(interpreter);
        actionStack.push(mockAction);

        // Body with surrounding whitespace – should be trimmed to "hello"
        Locator mockLocator = mock(Locator.class);
        BodyEvent nonEmptyEvent = new BodyEvent("  hello  ", mockLocator);
        interpreter.characters(nonEmptyEvent);

        // Verify that the BodyAware#setBody method was invoked exactly once with the trimmed text
        verify(mockAction, times(1)).setBody(eq("hello"));

        // ---------- scenario 2 : body only whitespace (no call) ----------
        // New interpreter instance
        SaxEventInterpreter interpreterEmpty = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Re‑use the same mock action (reset interactions first)
        reset(mockAction);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack2 = (Stack<Action>) stackField.get(interpreterEmpty);
        actionStack2.push(mockAction);

        // Body consisting solely of whitespace – after trim length is 0, so no call
        BodyEvent emptyEvent = new BodyEvent("   \t\n", mockLocator);
        interpreterEmpty.characters(emptyEvent);

        // Verify that BodyAware#setBody was never invoked for the empty/whitespace body
        verify(mockAction, never()).setBody(anyString());
    }
}
