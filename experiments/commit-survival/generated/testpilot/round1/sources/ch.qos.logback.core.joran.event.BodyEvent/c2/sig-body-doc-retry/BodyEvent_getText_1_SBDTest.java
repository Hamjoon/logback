package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_SBDTest {

    @Test
    public void testGetText() {
        // mock a Locator – its behaviour is irrelevant for this test
        Locator locator = Mockito.mock(Locator.class);

        // Case 1: text with leading/trailing whitespace should be trimmed
        BodyEvent eventWithSpaces = new BodyEvent("  hello world  ", locator);
        assertEquals("hello world", eventWithSpaces.getText());

        // Case 2: text without surrounding whitespace should be returned unchanged
        BodyEvent eventExact = new BodyEvent("exact", locator);
        assertEquals("exact", eventExact.getText());

        // Case 3: null text should be returned as null (no NPE)
        BodyEvent eventNull = new BodyEvent(null, locator);
        assertNull(eventNull.getText());
    }
}
