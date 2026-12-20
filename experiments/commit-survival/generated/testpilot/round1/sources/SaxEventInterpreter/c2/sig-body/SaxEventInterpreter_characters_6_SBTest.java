package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

public class SaxEventInterpreter_characters_6_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a SaxEventInterpreter instance and spy on it so we can
        //    verify the protected callBodyAction(...) method.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        SaxEventInterpreter spy = Mockito.spy(interpreter);

        // -----------------------------------------------------------------
        // 2. Obtain the private actionStack field (a Stack<Action>) and push a
        //    mock Action onto it.  The interpreter will peek this action when
        //    processing the BodyEvent.
        // -----------------------------------------------------------------
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Action> actionStack = (Stack<Action>) stackField.get(spy);
        if (actionStack == null) {
            actionStack = new Stack<>();
            stackField.set(spy, actionStack);
        }
        Action mockAction = Mockito.mock(Action.class);
        actionStack.push(mockAction);

        // -----------------------------------------------------------------
        // 3. Mock a Locator – the interpreter should store this locator.
        // -----------------------------------------------------------------
        Locator locator = Mockito.mock(Locator.class);

        // -----------------------------------------------------------------
        // 4. First scenario: body text contains non‑blank characters.
        //    After trimming, the interpreter must invoke callBodyAction with
        //    the trimmed string.
        // -----------------------------------------------------------------
        BodyEvent nonEmptyBody = new BodyEvent(locator, "  hello world  ");
        spy.characters(nonEmptyBody);

        // Verify that the document locator was set correctly.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("documentLocator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(spy);
        assertSame("Document locator should be stored", locator, storedLocator);

        // Verify that callBodyAction was invoked with the trimmed body.
        Mockito.verify(spy).callBodyAction(mockAction, "hello world");

        // -----------------------------------------------------------------
        // 5. Second scenario: body text is only whitespace.
        //    After trimming the length is zero, so callBodyAction must NOT be
        //    invoked.
        // -----------------------------------------------------------------
        Mockito.reset(spy); // clear previous interactions

        // The actionStack still contains the mockAction from step 2.
        BodyEvent emptyBody = new BodyEvent(locator, "   \n\t  ");
        spy.characters(emptyBody);

        // Ensure callBodyAction was never called for the whitespace‑only body.
        Mockito.verify(spy, Mockito.never()).callBodyAction(any(Action.class), anyString());
    }
}
