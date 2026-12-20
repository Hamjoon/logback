package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Context and a SaxEventInterpreter instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // Create a mock Locator and set it on the interpreter
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);

        // Act: retrieve the locator via the method under test
        Locator returnedLocator = interpreter.getLocator();

        // Assert: the returned locator should be the same instance that was set
        assertSame("The locator returned by getLocator() should be the same instance that was set",
                mockLocator, returnedLocator);
    }
}
