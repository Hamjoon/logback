package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.EndEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.xml.sax.Locator;

/**
 * Test class for {@link EndEvent#toString()}.
 */
public class EndEvent_toString_1_STest {

    /**
     * Minimal {@link Locator} implementation used only for testing.
     */
    private static final Locator DUMMY_LOCATOR = new Locator() {
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return 123; }
        @Override public int getColumnNumber() { return -1; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    };

    @Test
    public void testToString() {
        // Arrange: create an EndEvent with a known element name and a dummy locator.
        // The constructor requires element name, namespace URI, prefix and a Locator.
        EndEvent event = new EndEvent("myElement", "", "", DUMMY_LOCATOR);

        // Act: obtain the string representation.
        String result = event.toString();

        // Assert: the result should not be null and must contain both the class name
        // and the element name that we supplied.
        assertNotNull("toString() returned null", result);
        assertThat("toString() does not contain expected information",
                result,
                Matchers.allOf(
                        Matchers.containsString("EndEvent"),
                        Matchers.containsString("myElement")
                ));
    }
}
