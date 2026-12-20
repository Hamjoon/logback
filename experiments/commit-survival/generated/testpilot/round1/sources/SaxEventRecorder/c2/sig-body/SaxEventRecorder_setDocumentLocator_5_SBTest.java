package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class SaxEventRecorder_setDocumentLocator_5_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create recorder and a mock Locator
        SaxEventRecorder recorder = new SaxEventRecorder();
        Locator firstLocator = Mockito.mock(Locator.class);
        Locator secondLocator = Mockito.mock(Locator.class);

        // Act: set the first locator
        recorder.setDocumentLocator(firstLocator);

        // Use reflection to read the private 'locator' field
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(recorder);

        // Assert: the stored locator is the same instance we set
        assertSame("Locator should be stored after first setDocumentLocator call", firstLocator, storedLocator);

        // Act: set a different locator
        recorder.setDocumentLocator(secondLocator);
        Object storedLocator2 = locatorField.get(recorder);

        // Assert: the stored locator is now the second instance
        assertSame("Locator should be replaced after second setDocumentLocator call", secondLocator, storedLocator2);
    }
}
