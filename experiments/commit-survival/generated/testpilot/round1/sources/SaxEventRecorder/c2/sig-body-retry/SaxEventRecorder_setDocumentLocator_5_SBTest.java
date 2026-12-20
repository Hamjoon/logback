package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Fixed test for {@link SaxEventRecorder#setDocumentLocator(Locator)}.
 *
 * <p>The original test failed because {@code SaxEventRecorder} does not have a
 * no‑arg constructor.  The class requires a {@link Context} (and optionally an
 * {@link ElementPath}) to be supplied.  We create mock instances of those
 * dependencies and pass them to the appropriate constructor.</p>
 */
public class SaxEventRecorder_setDocumentLocator_5_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create the required dependencies as mocks
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);

        // SaxEventRecorder has a constructor that takes (Context) or (Context, ElementPath)
        // Using the two‑argument constructor to be safe.
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockElementPath);

        Locator firstLocator = Mockito.mock(Locator.class);
        Locator secondLocator = Mockito.mock(Locator.class);

        // Act: set the first locator
        recorder.setDocumentLocator(firstLocator);

        // Use reflection to read the private 'locator' field
        Field locatorField = SaxEventRecorder.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(recorder);

        // Assert: the stored locator is the same instance we set
        assertSame("Locator should be stored after first setDocumentLocator call",
                firstLocator, storedLocator);

        // Act: set a different locator
        recorder.setDocumentLocator(secondLocator);
        Object storedLocator2 = locatorField.get(recorder);

        // Assert: the stored locator is now the second instance
        assertSame("Locator should be replaced after second setDocumentLocator call",
                secondLocator, storedLocator2);
    }
}
