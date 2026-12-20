package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionMap;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create a minimal, valid interpreter instance
        Context context = new ContextBase();
        ActionMap actionMap = new ActionMap();
        // put at least one action so the interpreter is fully initialised
        actionMap.put("dummy", new NOPAction());

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, actionMap);

        // Act: retrieve the EventPlayer twice
        Object playerFirstCall = interpreter.getEventPlayer();
        Object playerSecondCall = interpreter.getEventPlayer();

        // Assert: the returned object is non‑null and the same instance each time
        assertNotNull("EventPlayer should not be null", playerFirstCall);
        assertSame("Subsequent calls must return the same EventPlayer instance",
                playerFirstCall, playerSecondCall);
    }
}
