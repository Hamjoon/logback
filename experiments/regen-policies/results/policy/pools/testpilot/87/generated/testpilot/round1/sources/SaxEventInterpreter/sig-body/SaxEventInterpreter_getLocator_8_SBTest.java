package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getLocator()}.
 */
public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create a mock Context and a SaxEventInterpreter instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // Arrange: create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the locator on the interpreter
        interpreter.setLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame("The locator returned by getLocator() should be the one that was set",
                mockLocator, interpreter.getLocator());
    }
}
