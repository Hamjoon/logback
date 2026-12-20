package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

public class SyslogAppenderBase_setLayout_14_SBTest {

    @Test
    public void testSetLayout() {
        // Arrange: a dummy layout instance
        Layout<String> dummyLayout = Mockito.mock(Layout.class);

        // Create a mock SyslogAppenderBase that invokes real methods (so setLayout runs its code)
        SyslogAppenderBase<String> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Act: call the method under test
        appender.setLayout(dummyLayout);

        // Assert: a warning should have been issued containing the expected text
        Mockito.verify(appender).addWarn(Mockito.argThat(
                msg -> msg != null && msg.contains(
                        "The layout of a SyslogAppender cannot be set directly")));
    }
}
