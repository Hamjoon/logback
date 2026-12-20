package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setParent_12_STest {

    @Test
    public void testSetParent() {
        // Mock a ContextAware parent and its Context
        ContextAware parent = mock(ContextAware.class);
        Context ctx = mock(Context.class);
        when(parent.getContext()).thenReturn(ctx);

        // Mock a Layout that also implements ContextAware
        Layout<Object> layout = mock(Layout.class,
                withSettings().extraInterfaces(ContextAware.class));
        ContextAware layoutAsContextAware = (ContextAware) layout;

        // Create the encoder and assign the layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        // Invoke the method under test
        encoder.setParent(parent);

        // Starting the encoder triggers the propagation of the Context to the layout
        encoder.start();

        // Verify that the layout (as ContextAware) received the same Context
        verify(layoutAsContextAware, times(1)).setContext(ctx);
        // Verify that the layout was started (as required by the encoder contract)
        verify(layout, times(1)).start();

        // Ensure the parent was queried for its Context
        verify(parent, atLeastOnce()).getContext();

        // No other unexpected interactions on the parent
        verifyNoMoreInteractions(parent);
    }
}
