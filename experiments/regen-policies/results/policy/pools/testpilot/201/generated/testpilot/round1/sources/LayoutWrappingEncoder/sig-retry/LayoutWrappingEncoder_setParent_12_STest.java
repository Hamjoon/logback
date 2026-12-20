package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setParent_12_STest {

    @Test
    public void testSetParent() {
        // Arrange – create mocks for ContextAware and Context
        ContextAware parent = mock(ContextAware.class);
        Context context = mock(Context.class);
        when(parent.getContext()).thenReturn(context);

        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Act – call setParent when no layout is attached (should be a no‑op, not throw)
        encoder.setParent(parent);

        // Attach a mock Layout and call setParent again
        @SuppressWarnings("unchecked")
        Layout<String> layout = mock(Layout.class);
        // make the layout behave like a LifeCycle (start/stop) – do nothing on start()
        doNothing().when(layout).start();
        // initially the layout has no context
        when(layout.getContext()).thenReturn(null);
        encoder.setLayout(layout);

        // Act – set the parent again now that a layout is present and start the encoder
        encoder.setParent(parent);
        encoder.start(); // start triggers the layout to receive the context

        // Assert – verify that the layout received the context from the parent exactly once
        verify(layout, times(1)).setContext(context);

        // Also verify that the parent reference inside the encoder is the same mock
        // (using reflection because there is no public getter)
        try {
            java.lang.reflect.Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            Object actualParent = parentField.get(encoder);
            assertSame("Encoder's parent field should be set to the supplied ContextAware",
                       parent, actualParent);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking the parent field: " + e.getMessage());
        }
    }
}
