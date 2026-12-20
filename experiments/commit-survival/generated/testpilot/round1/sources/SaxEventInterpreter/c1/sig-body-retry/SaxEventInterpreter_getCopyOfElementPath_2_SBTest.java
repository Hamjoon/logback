package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.RuleStoreBase;
import org.junit.Test;
import static org.junit.Assert.*;

import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() {
        // -----------------------------------------------------------------
        // Set‑up the interpreter – it needs a Context, a RuleStore,
        // an initial (empty) ElementPath and a list to hold SaxEvents.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new RuleStoreBase();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, eventList);

        // -----------------------------------------------------------------
        // Simulate a simple XML structure: <root><child/></root>
        // -----------------------------------------------------------------
        // 1. <root>
        interpreter.addEvent(
                new StartEvent(
                        new ElementPath(),   // current path before this start
                        "root",              // element name
                        null,                // namespace URI
                        "root",              // qName
                        (Attributes) null,
                        (Locator) null));

        // 2. <child>
        interpreter.addEvent(
                new StartEvent(
                        new ElementPath(),
                        "child",
                        null,
                        "child",
                        (Attributes) null,
                        (Locator) null));

        // At this point the internal elementPath should be "root/child".
        ElementPath copyBeforePop = interpreter.getCopyOfElementPath();
        assertEquals("root/child", copyBeforePop.toString());

        // 3. </child> – this will pop "child" from the internal elementPath.
        interpreter.addEvent(
                new EndEvent(
                        "child",
                        null,          // namespace URI
                        "child",       // qName
                        (Locator) null));

        // The interpreter's current path should now be just "root".
        ElementPath currentPath = interpreter.getCopyOfElementPath();
        assertEquals("root", currentPath.toString());

        // The previously obtained copy must remain unchanged, proving it is a true copy.
        assertEquals("root/child", copyBeforePop.toString());

        // 4. </root> – clean up.
        interpreter.addEvent(
                new EndEvent(
                        "root",
                        null,
                        "root",
                        (Locator) null));
    }
}
