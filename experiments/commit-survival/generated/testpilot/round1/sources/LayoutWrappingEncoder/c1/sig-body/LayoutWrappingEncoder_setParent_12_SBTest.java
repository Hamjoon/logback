package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setParent_12_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create a mock ContextAware and a concrete LayoutWrappingEncoder instance
        ContextAware mockParent = Mockito.mock(ContextAware.class);
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // Act: set the parent
        encoder.setParent(mockParent);

        // Assert: the protected 'parent' field should now reference the mock we passed
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("The parent field should be set to the mock ContextAware instance", mockParent, actualParent);
    }
}
