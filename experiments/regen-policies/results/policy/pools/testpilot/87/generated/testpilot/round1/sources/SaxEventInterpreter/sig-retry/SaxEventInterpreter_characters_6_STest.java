package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a SaxEventInterpreter with the minimal required constructor
        // -----------------------------------------------------------------
        Context dummyContext = Mockito.mock(Context.class);
        RuleStore dummyRuleStore = Mockito.mock(RuleStore.class);
        ElementPath dummyElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                dummyContext,
                dummyRuleStore,
                dummyElementPath,
                emptyEventList
        );

        // -----------------------------------------------------------------
        // 2. Push a mock Action onto the interpreter's private ActionStack
        // -----------------------------------------------------------------
        Action mockAction = Mockito.mock(Action.class);

        // obtain the private ActionStack field
        Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(interpreter); // instance of ActionStack

        // invoke ActionStack.pushObject(mockAction)
        Method pushMethod = stackObj.getClass().getMethod("pushObject", Object.class);
        pushMethod.invoke(stackObj, mockAction);

        // -----------------------------------------------------------------
        // 3. Prepare a BodyEvent that returns a known body string
        // -----------------------------------------------------------------
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);
        String expectedBody = "sample body text";
        Mockito.when(bodyEvent.getBody()).thenReturn(expectedBody);

        // -----------------------------------------------------------------
        // 4. Call the method under test
        // -----------------------------------------------------------------
        interpreter.characters(bodyEvent);

        // -----------------------------------------------------------------
        // 5. Verify that the Action received a call to body(..) with the
        //    expected arguments
        // -----------------------------------------------------------------
        // The first argument is a SaxEventInterpretationContext (or its subclass)
        // – we only care that it is non‑null.
        Mockito.verify(mockAction, Mockito.times(1))
                .body(Mockito.any(InterpretationContext.class), Mockito.eq(expectedBody));
    }
}
