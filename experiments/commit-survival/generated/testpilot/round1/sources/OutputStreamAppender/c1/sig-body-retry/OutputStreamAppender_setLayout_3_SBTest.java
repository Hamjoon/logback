package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;
import ch.qos.logback.core.Layout;

import static org.junit.Assert.*;

public class OutputStreamAppender_setLayout_3_SBTest {

    @Test
    public void testSetLayout() {
        // Arrange – create an appender and give it a real context
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setContext(new ch.qos.logback.core.ContextBase());

        // Mock a Layout instance
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act – invoke the method under test
        appender.setLayout(mockLayout);

        // Assert – the encoder must be a LayoutWrappingEncoder wrapping the supplied layout
        Encoder<String> encoder = appender.getEncoder();
        assertNotNull("Encoder should not be null after setLayout", encoder);
        assertTrue("Encoder should be a LayoutWrappingEncoder",
                encoder instanceof LayoutWrappingEncoder);
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) encoder;
        assertSame("LayoutWrappingEncoder should contain the original layout",
                mockLayout, lwe.getLayout());

        // The encoder must have the same context as the appender
        assertSame("Encoder's context must be the appender's context",
                appender.getContext(), lwe.getContext());

        // Verify that three warning statuses were added
        StatusManager sm = appender.getStatusManager();
        assertNotNull("StatusManager should be present", sm);
        java.util.List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals("Exactly three warning statuses should be added", 3, statusList.size());

        // Check each status is a WarnStatus and contains the expected message fragments
        String[] expectedFragments = new String[] {
                "This appender no longer admits a layout as a sub-component",
                "To ensure compatibility, wrapping your layout in LayoutWrappingEncoder.",
                "See also"
        };
        for (int i = 0; i < expectedFragments.length; i++) {
            Status s = statusList.get(i);
            assertTrue("Status should be a WarnStatus", s instanceof WarnStatus);
            assertThat("Warning message should contain expected fragment",
                    s.getMessage(), org.hamcrest.Matchers.containsString(expectedFragments[i]));
        }
    }
}
