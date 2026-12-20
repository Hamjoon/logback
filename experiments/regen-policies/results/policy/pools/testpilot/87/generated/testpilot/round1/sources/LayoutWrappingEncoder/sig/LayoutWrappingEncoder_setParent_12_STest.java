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

/**
 * Tests for {@link LayoutWrappingEncoder#setParent(ContextAware)}.
 */
public class LayoutWrappingEncoder_setParent_12_STest {

    @Test
    public void testSetParent() {
        // Arrange: create encoder and mock collaborators
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        ContextAware mockParent = Mockito.mock(ContextAware.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockParent.getContext()).thenReturn(mockContext);

        // Act: invoke the method under test
        encoder.setParent(mockParent);

        // Assert: the layout should receive the same context from the parent
        Mockito.verify(mockLayout, Mockito.times(1)).setContext(mockContext);
        // Also verify that no other unexpected interactions occurred
        Mockito.verifyNoMoreInteractions(mockLayout);
    }
}
