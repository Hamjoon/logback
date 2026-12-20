package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_setDocumentLocator_5_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create the recorder with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        // also create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: invoke the method under test
        recorder.setDocumentLocator(mockLocator);

        // Assert: the private field "locator" should now reference the mockLocator
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object fieldValue = locatorField.get(recorder);

        assertSame("The locator field should be set to the provided instance", mockLocator, fieldValue);
    }
}
