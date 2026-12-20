package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_STest {

    @Test
    public void testGetCopyOfElementPath() {
        // Arrange: create a context and interpreter, then push a single element onto the path
        Context context = new ContextBase();

        // SaxEventInterpreter requires a RuleStore, an ElementPath and a list of SaxEvents
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, initialPath, eventList);

        // Create a StartEvent for the root element.
        // The constructor signature is:
        // StartEvent(ElementPath elementPath, String namespaceURI,
        //            String localName, String qName, Attributes attributes, Locator locator)
        StartEvent startRoot = new StartEvent(
                new ElementPath(),   // the path before this event (empty)
                null,                // namespaceURI
                "root",              // localName
                "root",              // qName
                (Attributes) null,   // attributes
                (Locator) null       // locator
        );

        // Process the event – this will push "root" onto the interpreter's internal ElementPath
        interpreter.interpret(startRoot);

        // Act: obtain a copy of the current element path
        ElementPath copy1 = interpreter.getCopyOfElementPath();

        // Assert: the copy reflects the interpreter's state at this moment
        assertNotNull(copy1);
        assertThat(copy1.toString(), containsString("root"));
        assertThat(copy1.toString(), not(containsString("child")));

        // Mutate the copy – this must NOT affect the interpreter's internal path
        copy1.addElement("child");

        // Obtain a fresh copy from the interpreter
        ElementPath copy2 = interpreter.getCopyOfElementPath();

        // The interpreter should still only contain "root"
        assertThat(copy2.toString(), containsString("root"));
        assertThat(copy2.toString(), not(containsString("child")));

        // The mutated copy still contains the extra element, proving it is a true copy
        assertThat(copy1.toString(), containsString("child"));
    }
}
