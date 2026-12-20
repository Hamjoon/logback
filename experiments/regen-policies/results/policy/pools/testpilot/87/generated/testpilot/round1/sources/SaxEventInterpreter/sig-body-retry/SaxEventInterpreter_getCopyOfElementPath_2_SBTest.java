package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SaxEventInterpreter#getCopyOfElementPath()}.
 */
public class SaxEventInterpreter_getCopyOfElementPath_2_SBTest {

    @Test
    public void testGetCopyOfElementPath() {
        // -----------------------------------------------------------------
        // Arrange – create a SaxEventInterpreter with mocked dependencies
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // ActionList is not needed for this test; pass null safely.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, null);

        // -----------------------------------------------------------------
        // Act – feed a couple of start events so the internal elementPath
        //       contains two elements: "root" and "child"
        // -----------------------------------------------------------------
        // Helper method to create a StartEvent with minimal required arguments
        interpreter.startElement(createStartEvent("root"));
        interpreter.startElement(createStartEvent("child"));

        // Obtain a copy of the current element path
        ElementPath copyBeforePop = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the copy reflects the two‑element path and is a distinct
        //          object from the interpreter's internal path
        // -----------------------------------------------------------------
        assertNotNull(copyBeforePop);
        // toString of ElementPath yields a slash‑separated path, e.g. "root/child"
        assertThat(copyBeforePop.toString(), is("root/child"));
        // The copy must be a different instance than the interpreter's internal one
        ElementPath copyAfterSecondCall = interpreter.getCopyOfElementPath();
        assertNotSame(copyBeforePop, copyAfterSecondCall);

        // -----------------------------------------------------------------
        // Act – now pop the last element by sending an end event
        // -----------------------------------------------------------------
        interpreter.endElement(createEndEvent("child"));

        // Obtain another copy after the pop
        ElementPath copyAfterPop = interpreter.getCopyOfElementPath();

        // -----------------------------------------------------------------
        // Assert – the new copy reflects the shortened path, while the
        //          earlier copy remains unchanged
        // -----------------------------------------------------------------
        assertThat(copyAfterPop.toString(), is("root"));
        // earlier copy still contains both elements
        assertThat(copyBeforePop.toString(), is("root/child"));
        // the two copies are distinct objects
        assertNotSame(copyBeforePop, copyAfterPop);
    }

    // -----------------------------------------------------------------
    // Helper methods to build StartEvent and EndEvent instances
    // -----------------------------------------------------------------
    private static StartEvent createStartEvent(String elementName) {
        ElementPath dummyPath = new ElementPath(); // not used by the interpreter for this test
        String namespaceURI = "";
        String localName = elementName;
        String qName = elementName;
        Attributes attributes = new AttributesImpl(); // empty attributes
        Locator locator = null;
        return new StartEvent(dummyPath, namespaceURI, localName, qName, attributes, locator);
    }

    private static EndEvent createEndEvent(String elementName) {
        String namespaceURI = "";
        String localName = elementName;
        String qName = elementName;
        Locator locator = null;
        return new EndEvent(namespaceURI, localName, qName, locator);
    }
}
