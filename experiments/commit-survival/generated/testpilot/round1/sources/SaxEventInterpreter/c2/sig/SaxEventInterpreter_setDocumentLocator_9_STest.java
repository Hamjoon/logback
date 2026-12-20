package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#setDocumentLocator(Locator)}.
 */
public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create interpreter and a mock Locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);

        // Act: invoke the method under test
        interpreter.setDocumentLocator(mockLocator);

        // Assert: the private field "locator" now holds the same instance
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object fieldValue = locatorField.get(interpreter);
        assertSame("The locator field should reference the mock locator passed in",
                mockLocator, fieldValue);
    }
}
