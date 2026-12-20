package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create interpreter and a mock Locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the locator via the ContentHandler method
        interpreter.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame("The locator returned by getLocator() should be the one set via setDocumentLocator()", 
                   mockLocator, interpreter.getLocator());
    }
}
