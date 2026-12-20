package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code setLayout(Layout<E>)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_setLayout_3_SBTest {

    @Test
    public void testSetLayout() {
        // ----- arrange -------------------------------------------------------
        // a simple status manager to capture warnings
        SimpleStatusManager statusManager = new SimpleStatusManager();

        // mock Context that returns the above status manager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);

        // the appender under test
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setContext(mockContext);

        // mock Layout that will be wrapped
        Layout<DeferredProcessingAware> mockLayout = Mockito.mock(Layout.class);

        // ----- act -----------------------------------------------------------
        appender.setLayout(mockLayout);

        // ----- assert ---------------------------------------------------------
        // 1. encoder must be a LayoutWrappingEncoder wrapping the supplied layout
        Encoder<DeferredProcessingAware> encoder = appender.getEncoder();
        assertNotNull("Encoder should not be null after setLayout", encoder);
        assertTrue("Encoder should be a LayoutWrappingEncoder",
                encoder instanceof LayoutWrappingEncoder);
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<DeferredProcessingAware> lwe =
                (LayoutWrappingEncoder<DeferredProcessingAware>) encoder;
        assertSame("The LayoutWrappingEncoder must contain the original layout",
                mockLayout, lwe.getLayout());

        // 2. three warning messages must have been added to the status manager
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly three warnings should be recorded", 3, statusList.size());

        assertThat(statusList.get(0).getMessage(),
                containsString("This appender no longer admits a layout as a sub-component"));
        assertThat(statusList.get(1).getMessage(),
                containsString("To ensure compatibility, wrapping your layout in LayoutWrappingEncoder"));
        assertThat(statusList.get(2).getMessage(),
                containsString("See also"));
    }
}
