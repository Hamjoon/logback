package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionHelper_propertyLookup_7_SBTest {

    @Test
    public void testPropertyLookup() {
        // ----- prepare mocks -----
        PropertyContainer pc1 = Mockito.mock(PropertyContainer.class);
        PropertyContainer pc2 = Mockito.mock(PropertyContainer.class);

        // pc1 returns a value for "key1"
        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        // pc1 returns null for everything else
        Mockito.when(pc1.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String k = invocation.getArgument(0);
            return "key1".equals(k) ? "valueFromPc1" : null;
        });

        // pc2 returns a value for "key2"
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueFromPc2");
        // pc2 returns null for everything else
        Mockito.when(pc2.getProperty(Mockito.anyString())).thenAnswer(invocation -> {
            String k = invocation.getArgument(0);
            return "key2".equals(k) ? "valueFromPc2" : null;
        });

        // ----- 1. value found in pc1 (should win over system property) -----
        System.setProperty("key1", "systemValue1");
        try {
            String result = OptionHelper.propertyLookup("key1", pc1, pc2);
            assertEquals("valueFromPc1", result);
        } finally {
            System.clearProperty("key1");
        }

        // ----- 2. value not in pc1 but found in pc2 -----
        String result2 = OptionHelper.propertyLookup("key2", pc1, pc2);
        assertEquals("valueFromPc2", result2);

        // ----- 3. value not in any container, fallback to system property -----
        System.setProperty("sysKey", "systemValue");
        try {
            String result3 = OptionHelper.propertyLookup("sysKey", pc1, pc2);
            assertEquals("systemValue", result3);
        } finally {
            System.clearProperty("sysKey");
        }

        // ----- 4. value not in containers nor system property, fallback to environment variable -----
        // Use a common environment variable that is almost always present.
        String envKey = "HOME";
        // Ensure no system property masks it
        System.clearProperty(envKey);
        String envValue = System.getenv(envKey);
        assumeThat("Environment variable HOME must be defined on the test platform", envValue, notNullValue());

        String result4 = OptionHelper.propertyLookup(envKey, pc1, pc2);
        assertEquals(envValue, result4);
    }

    // Helper to make assumptions in JUnit 4 (fails the test if assumption is false)
    private static void assumeThat(String reason, Object actual, org.hamcrest.Matcher<?> matcher) {
        if (!matcher.matches(actual)) {
            org.junit.Assume.assumeTrue(reason, false);
        }
    }
}
