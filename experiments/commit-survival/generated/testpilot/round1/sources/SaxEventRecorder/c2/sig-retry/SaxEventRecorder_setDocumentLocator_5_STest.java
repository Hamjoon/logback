package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;

public class SaxEventRecorder_setDocumentLocator_5_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create a mock Context (required by SaxEventRecorder's constructor)
        Context mockContext = mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Arrange: create a mock Locator
        Locator mockLocator = mock(Locator.class);

        // Act: invoke the method under test
        recorder.setDocumentLocator(mockLocator);

        // Assert: the private field "locator" now holds the same instance we passed
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(recorder);
        assertSame("The locator stored inside SaxEventRecorder should be the mock instance",
                mockLocator, storedLocator);
    }
}
