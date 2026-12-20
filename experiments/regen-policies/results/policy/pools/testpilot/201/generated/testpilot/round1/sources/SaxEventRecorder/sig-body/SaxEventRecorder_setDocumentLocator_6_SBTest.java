package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class SaxEventRecorder_setDocumentLocator_6_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create the recorder and a mock Locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: invoke the method under test
        recorder.setDocumentLocator(mockLocator);

        // Assert: the private field 'locator' should now reference the mockLocator
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object fieldValue = locatorField.get(recorder);

        assertSame("The locator field should be set to the provided mock Locator",
                mockLocator, fieldValue);
    }
}
