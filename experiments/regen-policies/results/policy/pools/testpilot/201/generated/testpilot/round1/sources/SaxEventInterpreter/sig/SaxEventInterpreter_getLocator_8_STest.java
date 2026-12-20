package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Context required by the SaxEventInterpreter constructor
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the interpreter and retrieve its locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);
        Locator locator = interpreter.getLocator();

        // Assert: the locator should not be null and should be the interpreter itself
        assertNotNull("Locator should not be null", locator);
        assertSame("Locator should be the interpreter instance itself", interpreter, locator);
    }
}
