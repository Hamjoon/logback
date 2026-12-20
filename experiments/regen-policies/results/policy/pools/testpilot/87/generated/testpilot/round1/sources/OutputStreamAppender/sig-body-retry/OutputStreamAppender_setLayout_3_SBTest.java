package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_setLayout_3_SBTest {

    @Test
    public void testSetLayout() {
        // ----- arrange -------------------------------------------------------
        // concrete appender (OutputStreamAppender is abstract)
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            @Override
            public java.io.OutputStream getOutputStream() {
                return new ByteArrayOutputStream();
            }
        };

        // use a real Context so we can inspect the StatusManager
        ContextBase context = new ContextBase();
        appender.setContext(context);
        // make sure the appender is started (some internal checks need it)
        appender.start();

        // mock layout
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        // ----- act -----------------------------------------------------------
        appender.setLayout(mockLayout);

        // ----- assert ---------------------------------------------------------
        // 1. encoder must be a LayoutWrappingEncoder wrapping the supplied layout
        assertNotNull("Encoder should have been set", appender.getEncoder());
        assertTrue("Encoder should be a LayoutWrappingEncoder",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) appender.getEncoder();
        assertSame("LayoutWrappingEncoder should contain the supplied layout", mockLayout, lwe.getLayout());

        // 2. three warning statuses must have been added
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // filter only WarnStatus entries
        List<WarnStatus> warns = (List) statusList.stream()
                .filter(s -> s instanceof WarnStatus)
                .collect(Collectors.toList());

        assertThat("Exactly three warning messages should have been added", warns, hasSize(3));

        // verify the content of each warning (order is preserved)
        assertThat(warns.get(0).getMessage(),
                containsString("This appender no longer admits a layout as a sub-component"));
        assertThat(warns.get(1).getMessage(),
                containsString("To ensure compatibility, wrapping your layout in LayoutWrappingEncoder."));
        assertThat(warns.get(2).getMessage(),
                containsString("See also"));
    }
}
