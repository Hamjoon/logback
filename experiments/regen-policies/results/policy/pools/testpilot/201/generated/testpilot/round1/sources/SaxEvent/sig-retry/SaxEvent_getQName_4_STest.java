package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Tests for {@link SaxEvent#getQName()}.
 *
 * The {@code SaxEvent} class does not provide a no‑arg constructor nor a
 * {@code setQName(String)} method.  Its qualified name must be supplied via the
 * constructor that expects the following parameters:
 *
 * <pre>
 * SaxEvent(String namespaceURI, String localName, String qName, Locator locator)
 * </pre>
 *
 * This test therefore creates instances using that constructor and verifies
 * the behaviour of {@code getQName()} both when a non‑null value is supplied
 * and when {@code null} is supplied.
 */
public class SaxEvent_getQName_4_STest {

    @Test
    public void testGetQNameWhenSet() {
        // Arrange
        String expectedQName = "myTestElement";

        // Act
        SaxEvent event = new SaxEvent(null, null, expectedQName, (Locator) null);

        // Assert
        assertEquals("The QName should match the value passed to the constructor",
                     expectedQName, event.getQName());
    }

    @Test
    public void testGetQNameWhenNull() {
        // Act
        SaxEvent event = new SaxEvent(null, null, null, (Locator) null);

        // Assert
        assertNull("A SaxEvent constructed with a null qName should return null from getQName()",
                   event.getQName());
    }
}
