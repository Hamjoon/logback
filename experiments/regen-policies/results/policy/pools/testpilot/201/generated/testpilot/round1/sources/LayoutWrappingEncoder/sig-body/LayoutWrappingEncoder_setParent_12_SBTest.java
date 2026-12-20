package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SBTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create the encoder and a mock ContextAware
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        ContextAware mockParent = Mockito.mock(ContextAware.class);

        // Act: set the parent
        encoder.setParent(mockParent);

        // Assert: the private 'parent' field (declared in EncoderBase) now holds the mock
        Field parentField = encoder.getClass().getSuperclass().getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("Parent should be the mock instance set via setParent()", mockParent, actualParent);

        // Act again: set parent to null
        encoder.setParent(null);

        // Assert: the field is now null
        Object afterNull = parentField.get(encoder);
        assertNull("Parent should be null after setting null", afterNull);
    }
}
