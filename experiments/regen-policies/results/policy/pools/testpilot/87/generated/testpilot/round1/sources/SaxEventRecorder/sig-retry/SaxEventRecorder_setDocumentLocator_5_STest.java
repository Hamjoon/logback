package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Test for {@link SaxEventRecorder#setDocumentLocator(Locator)}.
 */
public class SaxEventRecorder_setDocumentLocator_5_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create a recorder with a mock Context and a mock Locator
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the document locator
        recorder.setDocumentLocator(mockLocator);

        // Assert: the private field "locator" now holds the mock instance
        java.lang.reflect.Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(recorder);
        assertSame("The locator stored inside SaxEventRecorder should be the mock provided",
                mockLocator, storedLocator);
    }
}
