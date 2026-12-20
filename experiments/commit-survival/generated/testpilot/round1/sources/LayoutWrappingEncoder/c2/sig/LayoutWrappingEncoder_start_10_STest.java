package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#start()}.
 */
public class LayoutWrappingEncoder_start_10_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. When no layout is set, start() must not mark the encoder as started
        //    and must add an error status containing the expected message.
        // -------------------------------------------------
        LayoutWrappingEncoder<Object> encoderNoLayout = new LayoutWrappingEncoder<>();
        ContextBase context = new ContextBase();
        encoderNoLayout.setContext(context);
        encoderNoLayout.start();

        assertFalse("Encoder should not be started when layout is null", encoderNoLayout.isStarted());

        boolean errorFound = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage() != null &&
                        s.getMessage().contains("No layout set for the LayoutWrappingEncoder"));
        assertTrue("An error status about missing layout should be recorded", errorFound);

        // -------------------------------------------------
        // 2. When a layout is provided, start() must delegate to layout.start()
        //    and the encoder must become started.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        LayoutWrappingEncoder<Object> encoderWithLayout = new LayoutWrappingEncoder<>();
        encoderWithLayout.setContext(context);
        encoderWithLayout.setLayout(mockLayout);
        encoderWithLayout.start();

        // Verify that the layout's start() method was invoked exactly once.
        Mockito.verify(mockLayout, Mockito.times(1)).start();

        // Verify that the encoder reports itself as started.
        assertTrue("Encoder should be started when a valid layout is set", encoderWithLayout.isStarted());
    }
}
