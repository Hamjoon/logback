package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

        // RuleStore required by SaxEventInterpreter
        RuleStore ruleStore = new SimpleRuleStore();

        // The element path that the interpreter will manipulate
        SaxEventInterpreter.ElementPath elementPath = new SaxEventInterpreter.ElementPath();

        // Event list – not used by the test but required by the constructor
        List<SaxEvent> eventList = new ArrayList<>();

        // Build the interpreter with the correct constructor signature
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                elementPath,
                eventList
        );

        // ------------------------------------------------------------
        // Act – feed a couple of start events so the internal path becomes
        //       configuration / appender
        // ------------------------------------------------------------
        // StartEvent constructor:
        //   StartEvent(ElementPath elementPath,
        //             String namespaceURI,
        //             String localName,
        //             String qName,
        //             Attributes attributes,
        //             Locator locator)
        interpreter.interpret(new StartEvent(
                elementPath,
                "",               // namespaceURI
                "configuration", // localName
                "configuration", // qName
                new AttributesImpl(),
                (Locator) null    // locator
        ));
        interpreter.interpret(new StartEvent(
                elementPath,
                "",          // namespaceURI
                "appender",  // localName
                "appender",  // qName
                new AttributesImpl(),
                (Locator) null
        ));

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
        // EndEvent constructor:
        //   EndEvent(String namespaceURI, String localName, String qName, Locator locator)
        interpreter.interpret(new EndEvent(
                "",          // namespaceURI
                "appender",  // localName
                "appender", // qName
                (Locator) null
        ));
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
