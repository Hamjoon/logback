package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.ContextAware;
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
        // -----------------------------------------------------------------
        // 1. Verify that the encoder forwards the parent's Context to its Layout
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // mock Layout and ContextAware (parent)
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        ContextAware mockParent = Mockito.mock(ContextAware.class);
        Context mockContext = Mockito.mock(Context.class);

        // configure parent to return the mock context
        Mockito.when(mockParent.getContext()).thenReturn(mockContext);

        // attach the layout to the encoder
        encoder.setLayout(mockLayout);

        // invoke the method under test
        encoder.setParent(mockParent);

        // start the encoder so that the layout receives the context
        encoder.start();

        // the layout should receive the same context as the parent
        Mockito.verify(mockLayout, Mockito.times(1)).setContext(mockContext);

        // -----------------------------------------------------------------
        // 2. Verify that calling setParent when no layout is set does not NPE
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<String> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        // this should simply complete without throwing any exception
        encoderWithoutLayout.setParent(mockParent);
        // No layout is attached, so start should also be safe (it will just log an error internally)
        encoderWithoutLayout.start();
    }
}
