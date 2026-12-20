package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setLayout_2_STest {

    @Test
    public void testSetLayout() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Context and assign it to the encoder
        Context mockContext = mock(Context.class);
        encoder.setContext(mockContext);

        // Create a mock Layout that also implements ContextAware
        Layout<String> mockLayout = mock(Layout.class,
                Mockito.withSettings().extraInterfaces(ContextAware.class));

        // Invoke the method under test
        encoder.setLayout(mockLayout);

        // Verify that the layout was stored inside the encoder
        assertSame("Encoder should retain the layout that was set", mockLayout, encoder.getLayout());

        // Verify that the layout (as a ContextAware) received the same context as the encoder
        ContextAware layoutAsContextAware = (ContextAware) mockLayout;
        verify(layoutAsContextAware, times(1)).setContext(mockContext);
    }
}
