package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

/**
 * Test for {@link SaxEventInterpreter#setDocumentLocator(org.xml.sax.Locator)}.
 * The method simply stores the supplied {@link Locator} in a private field.
 * This test verifies that the field is correctly updated using reflection.
 */
public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create interpreter and a mock Locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: invoke the method under test
        interpreter.setDocumentLocator(mockLocator);

        // Assert: the private field 'locator' now references the mock instance
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object fieldValue = locatorField.get(interpreter);
        assertSame("The locator field should contain the mock Locator passed to setDocumentLocator",
                mockLocator, fieldValue);
    }
}
