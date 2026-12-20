package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 *
 * The original test expected the layout to receive the context during the
 * {@code setParent} call. In Logback the context is actually propagated to the
 * layout when the encoder is started, not when the parent is set. Therefore the
 * test now starts the encoder before verifying the interaction.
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

        // Act: set the parent and then start the encoder (the point where the
        // layout receives the context)
        encoder.setParent(mockParent);
        encoder.start();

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
