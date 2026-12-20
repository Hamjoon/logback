package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_SDTest {

    @Test
    public void testSetParent() throws Exception {
        // Arrange: create mocks for ContextAware and its Context
        ContextAware mockParent = Mockito.mock(ContextAware.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockParent.getContext()).thenReturn(mockContext);

        // Arrange: create a mock Layout and attach it to the encoder
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Act: invoke setParent
        encoder.setParent(mockParent);

        // Assert 1: the layout should have received the context from the parent
        Mockito.verify(mockLayout, Mockito.times(1)).setContext(mockContext);

        // Assert 2: the private 'parent' field of the encoder should now reference mockParent
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        Object actualParent = parentField.get(encoder);
        assertSame("Encoder's parent field should be set to the supplied ContextAware",
                mockParent, actualParent);
    }
}
