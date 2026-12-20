package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConsoleAppender#setWithJansi(boolean)}.
 */
public class ConsoleAppender_setWithJansi_5_STest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a ConsoleAppender instance (type parameter is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Access the private 'withJansi' field via reflection
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);

        // Verify the default value is false
        assertFalse("Default withJansi should be false", (Boolean) withJansiField.get(appender));

        // Set withJansi to true and verify the field changes accordingly
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", (Boolean) withJansiField.get(appender));

        // Set withJansi back to false and verify again
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", (Boolean) withJansiField.get(appender));
    }
}
