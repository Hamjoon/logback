package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class RollingFileAppender_setFile_3_SBTest {

    @Test
    public void testSetFile() throws Exception {
        // 1. Create a RollingFileAppender and install a dummy rolling policy *before* setting the file.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Use reflection to set a non‑null rollingPolicy without needing the actual RollingPolicy type.
        java.lang.reflect.Field rpField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rpField.setAccessible(true);
        rpField.set(appender, new Object());

        // 2. Spy the appender so that we can verify protected addError calls.
        RollingFileAppender<Object> spy = spy(appender);

        // 3. Call setFile with a non‑null value – this should trigger the error handling path.
        String fileName = "target/test.log";
        spy.setFile(fileName);

        // 4. The file name must still be stored (super.setFile is always invoked).
        assertEquals(fileName, spy.getFile());

        // 5. Verify that the two expected error messages were added.
        verify(spy).addError("File property must be set before any triggeringPolicy or rollingPolicy properties");
        verify(spy).addError(contains("For more information see"));
    }
}
