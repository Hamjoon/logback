package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    @Test
    public void testIsWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default, withJansi is false → isWithJansi() must be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // Explicitly set withJansi to false and verify again
        appender.setWithJansi(false);
        assertFalse("Explicitly disabling withJansi should yield false", appender.isWithJansi());

        // Reset Loader's cached JANSI availability (if any) to force re‑evaluation
        // Loader caches the result in a private static Boolean field named "jansiAvailable"
        Field cacheField = Loader.class.getDeclaredField("jansiAvailable");
        cacheField.setAccessible(true);
        cacheField.set(null, null); // clear the cache

        // Enable withJansi, but the JANSI library is not on the test classpath,
        // therefore isWithJansi() must still return false
        appender.setWithJansi(true);
        assertFalse("withJansi true but JANSI not present should yield false", appender.isWithJansi());

        // Clean up: restore the cache to its original (null) state for other tests
        cacheField.set(null, null);
    }
}
