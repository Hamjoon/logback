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
 *
 * <p>
 * The behaviour of {@link LayoutWrappingEncoder#start()} changed in newer
 * Logback versions: the encoder is now marked as started even when no layout
 * is set (the error status is still added). This test reflects that behaviour.
 * </p>
 */
public class LayoutWrappingEncoder_start_10_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. When no layout is set, start() must add an error status
        //    containing the expected message. The encoder is started
        //    (newer Logback versions call super.start() unconditionally).
        // -------------------------------------------------
        LayoutWrappingEncoder<Object> encoderNoLayout = new LayoutWrappingEncoder<>();
        ContextBase context = new ContextBase();
        encoderNoLayout.setContext(context);
        encoderNoLayout.start();

        // In current Logback releases the encoder becomes started even if the layout is missing.
        assertTrue("Encoder should be started even when layout is null (newer Logback behaviour)",
                encoderNoLayout.isStarted());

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
