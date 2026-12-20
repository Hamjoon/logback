package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() {
        // Arrange – create a mock Context and a fresh interpreter
        Context context = Mockito.mock(Context.class);
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // The path should be empty initially
        assertEquals(0, interpreter.getCopyOfElementPath().size());

        // Act – push a root element onto the path
        Attributes attrs = new AttributesImpl(); // empty attributes
        Locator locator = null;
        interpreter.addEvent(new StartEvent(new ElementPath(), "root", null, null, attrs, locator));

        // Verify the copy reflects the current path
        ElementPath copyAfterRoot = interpreter.getCopyOfElementPath();
        assertEquals(1, copyAfterRoot.size());
        assertEquals("root", copyAfterRoot.get(0));

        // Act – push a child element onto the path
        interpreter.addEvent(new StartEvent(new ElementPath(), "child", null, null, attrs, locator));
        ElementPath copyAfterChild = interpreter.getCopyOfElementPath();
        assertEquals(2, copyAfterChild.size());
        assertEquals("root", copyAfterChild.get(0));
        assertEquals("child", copyAfterChild.get(1));

        // The earlier copy must remain unchanged (prove it is a true copy)
        assertEquals(1, copyAfterRoot.size());
        assertEquals("root", copyAfterRoot.get(0));

        // Each call must return a distinct object
        assertNotSame(copyAfterRoot, copyAfterChild);
        assertNotSame(copyAfterChild, interpreter.getCopyOfElementPath());

        // Act – pop the elements off the stack
        interpreter.addEvent(new EndEvent(new ElementPath(), "child", null, null, locator));
        interpreter.addEvent(new EndEvent(new ElementPath(), "root", null, null, locator));
        ElementPath copyAfterPop = interpreter.getCopyOfElementPath();
        assertEquals(0, copyAfterPop.size());

        // Ensure previously obtained copies are still intact
        assertEquals(2, copyAfterChild.size());
        assertEquals("root", copyAfterChild.get(0));
        assertEquals("child", copyAfterChild.get(1));
    }
}
