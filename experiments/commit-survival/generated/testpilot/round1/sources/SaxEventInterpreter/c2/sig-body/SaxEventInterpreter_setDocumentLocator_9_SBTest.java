package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionMap;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SaxEventInterpreter#setDocumentLocator(org.xml.sax.Locator)}.
 */
public class SaxEventInterpreter_setDocumentLocator_9_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create a SaxEventInterpreter with the minimal required collaborators
        ContextBase context = new ContextBase();
        ActionMap actionMap = new ActionMap();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, actionMap);

        // Act: set a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);

        // Assert: the private field 'locator' now holds the mock instance
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(interpreter);
        assertSame("The locator stored inside SaxEventInterpreter should be the one supplied",
                mockLocator, storedLocator);
    }
}
