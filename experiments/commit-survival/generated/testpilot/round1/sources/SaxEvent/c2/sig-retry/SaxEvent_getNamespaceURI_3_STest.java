package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

/**
 * Test for {@link StartEvent#getNamespaceURI()}.
 *
 * The original test used a non‑existent constructor of {@link StartEvent},
 * which caused compilation errors.  The correct constructor requires an
 * {@link ElementPath}, the element name, the namespace URI, the qualified
 * name, an {@link Attributes} instance and a {@link Locator}.  For the
 * purpose of this unit test we can safely pass {@code null} for the
 * {@code Attributes} and {@code Locator} arguments and use an empty
 * {@link ElementPath}.
 */
public class SaxEvent_getNamespaceURI_3_STest {

    @Test
    public void testGetNamespaceURI() {
        // Prepare a minimal element path (empty is fine for this test)
        ElementPath elementPath = new ElementPath();

        // Test with a non‑null namespace URI
        String ns = "http://example.com/ns";
        StartEvent eventWithNs = new StartEvent(
                elementPath,          // element path
                "element",            // local name
                ns,                   // namespace URI
                "element",            // qualified name (qName)
                (Attributes) null,    // attributes
                (Locator) null        // locator
        );
        assertEquals("Namespace URI should be returned as set", ns, eventWithNs.getNamespaceURI());

        // Test with a null namespace URI
        StartEvent eventWithoutNs = new StartEvent(
                elementPath,
                "element",
                null,                 // no namespace URI
                "element",
                (Attributes) null,
                (Locator) null
        );
        assertNull("Namespace URI should be null when not set", eventWithoutNs.getNamespaceURI());
    }
}
