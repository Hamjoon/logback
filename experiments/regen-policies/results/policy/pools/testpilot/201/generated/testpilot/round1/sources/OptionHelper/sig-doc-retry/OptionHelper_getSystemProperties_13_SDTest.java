package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Properties;

/**
 * Tests for {@link OptionHelper#getSystemProperties()}.
 *
 * <p>
 * The original test attempted to install a {@code SecurityManager} to verify
 * that {@code OptionHelper.getSystemProperties()} returns an empty {@code Properties}
 * instance when a {@code SecurityException} is thrown.  Since the {@code SecurityManager}
 * API has been deprecated and its use now throws {@code UnsupportedOperationException}
 * on recent JDKs, that part of the test has been removed.  The remaining test
 * validates the normal, expected behaviour of the method.
 * </p>
 */
public class OptionHelper_getSystemProperties_13_SDTest {

    @Test
    public void testGetSystemProperties() {
        // -----------------------------------------------------------------
        // 1. Normal operation – the method should return the real system
        //    properties and contain a well‑known key.
        // -----------------------------------------------------------------
        Properties sysProps = OptionHelper.getSystemProperties();
        assertNotNull("Returned properties must not be null", sysProps);
        // java.version is guaranteed to be present on any JVM
        assertThat("System properties should contain java.version",
                sysProps.stringPropertyNames(),
                Matchers.hasItem("java.version"));
    }
}
