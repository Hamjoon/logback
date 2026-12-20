package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.quality.Strictness;

import java.util.List;

/**
 * Tests for {@link LayoutWrappingEncoder#start()}.
 */
public class LayoutWrappingEncoder_start_10_STest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) When a layout is supplied the encoder should start
        //    and delegate start() to the layout.
        // -------------------------------------------------
        LayoutWrappingEncoder<String> encoderWithLayout = new LayoutWrappingEncoder<>();
        ContextBase context = new ContextBase();
        encoderWithLayout.setContext(context);

        // Create a mock that implements both Layout and LifeCycle
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(
                Layout.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        encoderWithLayout.setLayout(mockLayout);
        encoderWithLayout.start();

        // encoder must be marked as started
        assertTrue("Encoder should be started when layout is present", encoderWithLayout.isStarted());

        // layout.start() must have been invoked exactly once
        Mockito.verify((LifeCycle) mockLayout, Mockito.times(1)).start();

        // -------------------------------------------------
        // 2) When no layout is set the encoder must NOT start
        //    and must record an error status.
        // -------------------------------------------------
        LayoutWrappingEncoder<String> encoderWithoutLayout = new LayoutWrappingEncoder<>();
        encoderWithoutLayout.setContext(context); // reuse same context

        encoderWithoutLayout.start();

        // encoder must remain stopped
        assertFalse("Encoder should not be started when layout is missing", encoderWithoutLayout.isStarted());

        // an error status with the expected message must have been added
        StatusManager sm = encoderWithoutLayout.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        assertThat("An error status should be present",
                statusList,
                Matchers.hasItem(
                        Matchers.hasProperty("message",
                                Matchers.containsString("No layout was set for the LayoutWrappingEncoder"))));
    }
}
