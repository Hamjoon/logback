package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class SaxEventRecorder_setDocumentLocator_5_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create the recorder with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // Create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the locator on the recorder
        recorder.setDocumentLocator(mockLocator);

        // Assert: the private field "locator" now holds the mock instance
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object fieldValue = locatorField.get(recorder);

        assertSame(
                "The locator field should reference the mock Locator passed to setDocumentLocator",
                mockLocator,
                fieldValue
        );
    }
}
