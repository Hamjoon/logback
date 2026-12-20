package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setParent_12_SDTest {

    @Test
    public void testSetParent() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Mock a Layout that also implements ContextAware
        Layout<String> layoutMock = Mockito.mock(
                Layout.class,
                withSettings().extraInterfaces(ContextAware.class));

        // Attach the mocked layout to the encoder
        encoder.setLayout(layoutMock);

        // Mock the parent ContextAware and its Context
        ContextAware parentMock = mock(ContextAware.class);
        Context contextMock = mock(Context.class);
        when(parentMock.getContext()).thenReturn(contextMock);

        // Invoke the method under test
        encoder.setParent(parentMock);

        // Verify that the layout (as a ContextAware) received the context from the parent
        // Cast is safe because we added the extra interface when creating the mock
        ContextAware layoutAsContextAware = (ContextAware) layoutMock;
        verify(layoutAsContextAware, times(1)).setContext(contextMock);
    }
}
