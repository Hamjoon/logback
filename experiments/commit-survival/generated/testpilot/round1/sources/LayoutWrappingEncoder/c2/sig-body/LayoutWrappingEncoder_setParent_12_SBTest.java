package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class LayoutWrappingEncoder_setParent_12_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create an encoder and a mock ContextAware
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set the parent
        encoder.setParent(mockParent);

        // Assert: the private field "parent" must contain the mock we passed
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("Parent should be the mock ContextAware instance", mockParent, actualParent);

        // Act: set parent to null and verify the field is cleared
        encoder.setParent(null);
        Object clearedParent = parentField.get(encoder);
        assertNull("Parent should be null after setting null", clearedParent);
    }
}
