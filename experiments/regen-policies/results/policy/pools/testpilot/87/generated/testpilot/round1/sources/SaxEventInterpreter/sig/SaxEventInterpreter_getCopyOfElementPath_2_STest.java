package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // ------------------------------------------------------------
        // Arrange – create a minimal environment for SaxEventInterpreter
        // ------------------------------------------------------------
        Context context = new ContextBase();

        // a very small action map – we only need actions that do not throw
        Map<String, Action> actionMap = new HashMap<>();
        actionMap.put("configuration", new NOPAction());
        actionMap.put("appender", new NOPAction());

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, actionMap);

        // ------------------------------------------------------------
        // Act – feed a couple of start events so the internal path becomes
        //       configuration / appender
        // ------------------------------------------------------------
        interpreter.interpret(new StartEvent("configuration", new AttributesImpl()));
        interpreter.interpret(new StartEvent("appender", new AttributesImpl()));

        // ------------------------------------------------------------
        // Assert – the copy reflects the current path
        // ------------------------------------------------------------
        SaxEventInterpreter.ElementPath copyBefore = interpreter.getCopyOfElementPath();
        assertNotNull(copyBefore);
        // ElementPath's toString() joins the elements with '/' (as in Logback)
        assertEquals("configuration/appender", copyBefore.toString());

        // ------------------------------------------------------------
        // Act – now close the innermost element and obtain a new copy
        // ------------------------------------------------------------
        interpreter.interpret(new EndEvent("appender"));
        SaxEventInterpreter.ElementPath copyAfter = interpreter.getCopyOfElementPath();

        // ------------------------------------------------------------
        // Assert – the interpreter's internal path has been updated,
        //          while the earlier copy remains unchanged.
        // ------------------------------------------------------------
        assertEquals("configuration", copyAfter.toString());
        // The first copy must still contain both elements, proving it is a true copy.
        assertEquals("configuration/appender", copyBefore.toString());
    }
}
