package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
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
        // a mock StatusManager that records added Status objects
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        List<Status> recordedStatuses = new ArrayList<>();
        Mockito.doAnswer(invocation -> {
            Status s = invocation.getArgument(0);
            recordedStatuses.add(s);
            return null;
        }).when(mockStatusManager).add(Mockito.any(Status.class));

        // mock Context that returns the above status manager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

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
        assertEquals("Exactly three warnings should be recorded", 3, recordedStatuses.size());

        assertThat(recordedStatuses.get(0).getMessage(),
                containsString("This appender no longer admits a layout as a sub-component"));
        assertThat(recordedStatuses.get(1).getMessage(),
                containsString("To ensure compatibility, wrapping your layout in LayoutWrappingEncoder"));
        assertThat(recordedStatuses.get(2).getMessage(),
                containsString("See also"));
    }
}
