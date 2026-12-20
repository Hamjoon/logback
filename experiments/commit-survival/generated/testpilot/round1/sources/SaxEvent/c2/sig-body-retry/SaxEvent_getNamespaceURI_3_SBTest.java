package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEvent#getNamespaceURI()}.
 */
public class SaxEvent_getNamespaceURI_3_SBTest {

    @Test
    public void testGetNamespaceURI() {
        // ----- non‑null namespace URI -----
        String expectedNs = "http://example.com/ns";

        // Mock a Locator (the constructor of SaxEvent expects a Locator, not an int)
        Locator mockLocator = Mockito.mock(Locator.class);

        // SaxEvent constructor signature: (String name, String namespaceURI, Attributes attributes, Locator locator)
        SaxEvent eventWithNs = new SaxEvent("element", expectedNs, null, mockLocator);
        assertThat("Namespace URI should be returned unchanged",
                eventWithNs.getNamespaceURI(), is(expectedNs));

        // ----- null namespace URI -----
        SaxEvent eventWithoutNs = new SaxEvent("element", null, null, mockLocator);
        assertThat("Namespace URI should be null when not supplied",
                eventWithoutNs.getNamespaceURI(), nullValue());

        // ----- using a mocked Attributes instance (ensuring constructor works with non‑null attributes)
        Attributes mockedAttrs = Mockito.mock(Attributes.class);
        SaxEvent eventWithMockAttrs = new SaxEvent("element", expectedNs, mockedAttrs, mockLocator);
        assertThat("Namespace URI should still be correct when Attributes is non‑null",
                eventWithMockAttrs.getNamespaceURI(), is(expectedNs));
    }
}
