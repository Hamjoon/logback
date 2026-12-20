package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setParent_12_SBDTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create encoder and a mock ContextAware
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set a non‑null parent
        encoder.setParent(mockParent);

        // Assert: the private field "parent" now holds the mock instance
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object storedParent = parentField.get(encoder);
        assertSame("Parent should be stored correctly", mockParent, storedParent);

        // Act: set a null parent
        encoder.setParent(null);

        // Assert: the field is now null
        Object clearedParent = parentField.get(encoder);
        assertNull("Parent should be cleared when null is passed", clearedParent);
    }
}
