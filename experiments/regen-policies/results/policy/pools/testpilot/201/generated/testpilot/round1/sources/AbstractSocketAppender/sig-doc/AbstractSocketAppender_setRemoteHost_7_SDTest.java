package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected OutputStream getOutputStream() {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testSetRemoteHost() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        String expectedHost = "example.com";

        // Act
        appender.setRemoteHost(expectedHost);

        // Assert – use reflection to read the protected field 'remoteHost'
        Field remoteHostField = AbstractSocketAppender.class.getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        String actualHost = (String) remoteHostField.get(appender);

        assertEquals("The remoteHost field should be set to the value passed to setRemoteHost",
                     expectedHost, actualHost);
    }
}
