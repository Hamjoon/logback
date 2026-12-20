package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SaxEventInterpreter#setDocumentLocator(org.xml.sax.Locator)}.
 * The method simply stores the supplied {@link Locator} in a private field.
 * This test verifies that the field is correctly updated using reflection.
 */
public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create interpreter with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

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
