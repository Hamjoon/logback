package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class StartEvent_getElementPath_1_SBTest {

    @Test
    public void testGetElementPath() {
        // Build an ElementPath that mimics a typical configuration hierarchy
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");

        // Mock the Attributes required by the StartEvent constructor
        Attributes attrs = Mockito.mock(Attributes.class);

        // Create the StartEvent with the prepared path
        StartEvent event = new StartEvent(path, "appender", attrs);

        // Verify that getElementPath returns the exact instance supplied at construction
        ElementPath returnedPath = event.getElementPath();
        assertSame("StartEvent#getElementPath should return the same ElementPath instance supplied to the constructor",
                path, returnedPath);
    }
}
