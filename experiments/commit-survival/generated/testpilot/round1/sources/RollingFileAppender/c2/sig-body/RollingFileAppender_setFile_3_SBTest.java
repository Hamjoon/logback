package ch.qos.logback.core.rolling;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.rolling.policy.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class RollingFileAppender_setFile_3_SBTest {

    @Test
    public void testSetFile() {
        // 1. Create a RollingFileAppender and install a rolling policy *before* setting the file.
        RollingFileAppender<ILoggingEvent> appender = new RollingFileAppender<>();
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // 2. Spy the appender so that we can verify protected addError calls.
        RollingFileAppender<ILoggingEvent> spy = Mockito.spy(appender);

        // 3. Call setFile with a non‑null value – this should trigger the error handling path.
        String fileName = "target/test.log";
        spy.setFile(fileName);

        // 4. The file name must still be stored (super.setFile is always invoked).
        assertEquals(fileName, spy.getFile());

        // 5. Verify that the two expected error messages were added.
        verify(spy).addError("File property must be set before any triggeringPolicy or rollingPolicy properties");
        verify(spy).addError(argThat(Matchers.containsString("For more information see")));
    }
}
