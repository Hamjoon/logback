package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_SBDTest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Default prudent flag should be false", appender.isPrudent());

        // Set prudent to true and verify
        appender.setPrudent(true);
        assertTrue("Prudent flag should be true after setPrudent(true)", appender.isPrudent());

        // Set prudent back to false and verify again
        appender.setPrudent(false);
        assertFalse("Prudent flag should be false after setPrudent(false)", appender.isPrudent());
    }
}
