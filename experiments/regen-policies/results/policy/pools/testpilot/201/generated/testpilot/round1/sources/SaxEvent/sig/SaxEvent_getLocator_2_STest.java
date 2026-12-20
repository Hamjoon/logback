// Use this package and copy the imports your test needs.
package ch.qos.logback.core.joran.event;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

// ch.qos.logback.core.joran.event.SaxEvent
// public Locator getLocator()
public class SaxEvent_getLocator_2_STest {

    @Test
    public void testGetLocator() {
        // Create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // SaxEvent with a non‑null locator
        SaxEvent eventWithLocator = new SaxEvent(
                SaxEvent.START_ELEMENT,   // event type
                "testElement",            // element name
                null,                     // attributes (not needed for this test)
                mockLocator);             // the locator we set

        // Verify that getLocator returns the same instance that was supplied
        assertSame("Locator should be returned as set", mockLocator, eventWithLocator.getLocator());

        // SaxEvent with a null locator
        SaxEvent eventWithoutLocator = new SaxEvent(
                SaxEvent.START_ELEMENT,
                "anotherElement",
                null,
                null);                    // no locator

        // Verify that getLocator returns null when no locator was supplied
        assertNull("Locator should be null when not set", eventWithoutLocator.getLocator());
    }
}
