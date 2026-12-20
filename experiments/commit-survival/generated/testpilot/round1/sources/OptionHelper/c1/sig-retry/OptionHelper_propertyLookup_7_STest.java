package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_propertyLookup_7_STest {

    private static final String SYS_KEY = "sysKey";
    private static final String SYS_VALUE = "sysValue";

    private PropertyContainer pc1;
    private PropertyContainer pc2;

    @Before
    public void setUp() {
        // arrange – set a system property that will be used as a fallback
        System.setProperty(SYS_KEY, SYS_VALUE);

        // create two mock PropertyContainer instances
        pc1 = Mockito.mock(PropertyContainer.class);
        pc2 = Mockito.mock(PropertyContainer.class);

        // pc1 has precedence over pc2
        Mockito.when(pc1.getProperty("key1")).thenReturn("valueFromPc1");
        Mockito.when(pc2.getProperty("key1")).thenReturn("valueFromPc2");

        // key only present in pc2
        Mockito.when(pc2.getProperty("key2")).thenReturn("valueOnlyInPc2");
    }

    @After
    public void tearDown() {
        // clean up the system property to avoid side‑effects on other tests
        System.clearProperty(SYS_KEY);
    }

    @Test
    public void testPropertyLookupNormalCases() {
        // act & assert – key found in pc1 (highest priority)
        assertEquals("valueFromPc1",
                OptionHelper.propertyLookup("key1", pc1, pc2));

        // act & assert – key not in pc1 but in pc2
        assertEquals("valueOnlyInPc2",
                OptionHelper.propertyLookup("key2", pc1, pc2));

        // act & assert – key not in either container, fallback to system property
        assertEquals(SYS_VALUE,
                OptionHelper.propertyLookup(SYS_KEY, pc1, pc2));
    }

    @Test
    public void testPropertyLookupWithNullKey() {
        try {
            OptionHelper.propertyLookup(null, pc1, pc2);
            fail("Expected IllegalArgumentException or NullPointerException for null key");
        } catch (Exception e) {
            // The implementation throws a NullPointerException with message "key can't be null"
            // Accept any RuntimeException that indicates the key is invalid.
            assertTrue(e instanceof NullPointerException || e instanceof IllegalArgumentException);
        }
    }
}
