package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyWrapperForScriptsTest {

    private static final String TEST_KEY = "propertywrapperforscripts.testkey";
    private static final String TEST_VALUE = "testValue";

    private String originalSystemProperty;

    private PropertyWrapperForScripts wrapper;

    @Before
    public void setUp() {
        // Preserve any existing system property with the same name
        originalSystemProperty = System.getProperty(TEST_KEY);
        System.setProperty(TEST_KEY, TEST_VALUE);

        wrapper = new PropertyWrapperForScripts();
        // Use null containers – OptionHelper falls back to system properties
        wrapper.setPropertyContainers(null, null);
    }

    @After
    public void tearDown() {
        // Restore original system property (or clear if it was absent)
        if (originalSystemProperty != null) {
            System.setProperty(TEST_KEY, originalSystemProperty);
        } else {
            System.clearProperty(TEST_KEY);
        }
    }

    @Test
    public void testIsDefinedWhenPropertyExists() {
        assertTrue("Existing system property should be reported as defined", wrapper.isDefined(TEST_KEY));
    }

    @Test
    public void testIsNullWhenPropertyExists() {
        assertFalse("Existing system property should not be reported as null", wrapper.isNull(TEST_KEY));
    }

    @Test
    public void testPropertyReturnsCorrectValue() {
        String result = wrapper.property(TEST_KEY);
        assertEquals("property() should return the system property value", TEST_VALUE, result);
    }

    @Test
    public void testPMethodDelegatesToProperty() {
        String resultViaP = wrapper.p(TEST_KEY);
        String resultDirect = wrapper.property(TEST_KEY);
        assertEquals("p() should delegate to property()", resultDirect, resultViaP);
    }

    @Test
    public void testIsDefinedWhenPropertyMissing() {
        String missingKey = TEST_KEY + ".missing";
        assertFalse("Missing property should not be reported as defined", wrapper.isDefined(missingKey));
    }

    @Test
    public void testIsNullWhenPropertyMissing() {
        String missingKey = TEST_KEY + ".missing";
        assertTrue("Missing property should be reported as null", wrapper.isNull(missingKey));
    }

    @Test
    public void testPropertyReturnsEmptyStringWhenMissing() {
        String missingKey = TEST_KEY + ".missing";
        String result = wrapper.property(missingKey);
        assertEquals("property() should return empty string for missing key", "", result);
    }

    @Test
    public void testSetPropertyContainersAcceptsNulls() {
        // This test simply ensures that calling setPropertyContainers with null arguments does not throw.
        PropertyWrapperForScripts pw = new PropertyWrapperForScripts();
        pw.setPropertyContainers(null, null);
        // Verify that after setting null containers the wrapper still behaves correctly.
        assertTrue("After setting null containers, existing system property should be defined",
                pw.isDefined(TEST_KEY));
    }

    @Test
    public void testSetPropertyContainersWithNonNullContainersDoesNotAffectLookupWhenContainersAreNull() {
        // Create a dummy PropertyContainer implementation using an anonymous class.
        // This is allowed because we are not mocking; we are providing a concrete implementation for the test.
        PropertyContainer dummy = new PropertyContainer() {
            @Override
            public void addSubstitutionProperty(String key, String value) {
                // no‑op for test
            }

            @Override
            public String getProperty(String key) {
                // Return a distinct value to prove that the container is *not* consulted
                // when we pass null for the other container.
                if (TEST_KEY.equals(key)) {
                    return "dummyValue";
                }
                return null;
            }

            @Override
            public java.util.Map<String, String> getCopyOfPropertyMap() {
                return java.util.Collections.emptyMap();
            }
        };

        // Set only the local container (context stays null)
        wrapper.setPropertyContainers(dummy, null);

        // Because OptionHelper.propertyLookup checks the first container first,
        // the dummy value would be returned if the lookup used the local container.
        // However, the contract of PropertyWrapperForScripts is to use the containers
        // exactly as supplied, so we expect the dummy value to be visible.
        assertEquals("When a non‑null local container is supplied, its value should be returned",
                "dummyValue", wrapper.property(TEST_KEY));

        // Reset to null containers and verify system property is used again.
        wrapper.setPropertyContainers(null, null);
        assertEquals("After resetting to null containers, system property should be returned",
                TEST_VALUE, wrapper.property(TEST_KEY));
    }
}
