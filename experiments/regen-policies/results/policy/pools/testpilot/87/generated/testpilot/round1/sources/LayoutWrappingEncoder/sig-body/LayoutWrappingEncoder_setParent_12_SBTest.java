package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_setParent_12_SBTest {

    @Test
    public void testSetParent() {
        // create an encoder instance
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // first, set a non‑null parent and verify the field is updated
        ContextAware mockParent = Mockito.mock(ContextAware.class);
        encoder.setParent(mockParent);

        try {
            java.lang.reflect.Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            Object fieldValue = parentField.get(encoder);
            assertSame("Parent should be the mock instance that was set", mockParent, fieldValue);
        } catch (Exception e) {
            fail("Reflection error while checking non‑null parent: " + e);
        }

        // now set the parent to null and verify the field becomes null
        encoder.setParent(null);
        try {
            java.lang.reflect.Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            Object fieldValue = parentField.get(encoder);
            assertNull("Parent should be null after setting null", fieldValue);
        } catch (Exception e) {
            fail("Reflection error while checking null parent: " + e);
        }
    }
}
