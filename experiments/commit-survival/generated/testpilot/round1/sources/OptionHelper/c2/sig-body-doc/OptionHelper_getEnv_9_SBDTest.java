package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class OptionHelper_getEnv_9_SBDTest {

    @Test
    public void testGetEnv() {
        // Test with a common environment variable that should be present on most systems.
        String knownKey = "PATH";
        String knownValue = OptionHelper.getEnv(knownKey);
        assertNotNull("Expected a non‑null value for existing env variable '" + knownKey + "'", knownValue);
        assertThat("Expected the value for '" + knownKey + "' to be non‑empty",
                knownValue, Matchers.not(Matchers.isEmptyOrNullString()));

        // Test with a key that is extremely unlikely to exist.
        String unknownKey = "THIS_ENV_VAR_SHOULD_NOT_EXIST_12345";
        String unknownValue = OptionHelper.getEnv(unknownKey);
        assertNull("Expected null for non‑existent env variable '" + unknownKey + "'", unknownValue);
    }
}
