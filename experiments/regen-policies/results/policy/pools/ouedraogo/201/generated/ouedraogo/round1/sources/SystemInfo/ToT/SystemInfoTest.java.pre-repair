package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemInfoTest {

    private static final String PROP_NAME = "java.vendor";

    /**
     * Helper that saves the current value of the system property,
     * runs the test logic, then restores the original value (or clears it).
     */
    private void withJavaVendor(String newValue, Runnable testLogic) {
        String original = System.getProperty(PROP_NAME);
        try {
            if (newValue == null) {
                System.clearProperty(PROP_NAME);
            } else {
                System.setProperty(PROP_NAME, newValue);
            }
            testLogic.run();
        } finally {
            // Restore original state
            if (original == null) {
                System.clearProperty(PROP_NAME);
            } else {
                System.setProperty(PROP_NAME, original);
            }
        }
    }

    /**
     * Typical use‑case: the property is defined and the method should return its value.
     */
    @Test
    public void getJavaVendor_ReturnsDefinedProperty() {
        final String expected = "OpenJDK Runtime Environment";
        withJavaVendor(expected, () -> {
            String actual = SystemInfo.getJavaVendor();
            assertThat("The returned vendor should match the system property value", 
                       actual, is(expected));
        });
    }

    /**
     * Edge‑case: the property is not defined – the method should return {@code null}.
     */
    @Test
    public void getJavaVendor_ReturnsNullWhenPropertyMissing() {
        withJavaVendor(null, () -> {
            String actual = SystemInfo.getJavaVendor();
            assertThat("When the system property is absent, the method must return null",
                       actual, is(nullValue()));
        });
    }

    /**
     * Edge‑case: the property is defined but empty – the method should return an empty string.
     */
    @Test
    public void getJavaVendor_ReturnsEmptyStringWhenPropertyEmpty() {
        withJavaVendor("", () -> {
            String actual = SystemInfo.getJavaVendor();
            assertThat("An empty system property should be returned as an empty string",
                       actual, is(""));
        });
    }

    /**
     * Verify that calling the method does not alter unrelated system properties.
     */
    @Test
    public void getJavaVendor_DoesNotAffectOtherProperties() {
        final String otherProp = "user.home";
        String originalOther = System.getProperty(otherProp);
        final String vendorValue = "TestVendor";

        withJavaVendor(vendorValue, () -> {
            // Invoke the method under test
            SystemInfo.getJavaVendor();

            // Ensure the other property stayed exactly the same
            String after = System.getProperty(otherProp);
            assertThat("Calling getJavaVendor must not change other system properties",
                       after, is(originalOther));
        });
    }

    /**
     * Re‑entrancy test: multiple successive calls return the same value without side‑effects.
     */
    @Test
    public void getJavaVendor_MultipleCallsReturnConsistentResult() {
        final String vendor = "ConsistentVendor";
        withJavaVendor(vendor, () -> {
            for (int i = 0; i < 5; i++) {
                String result = SystemInfo.getJavaVendor();
                assertThat("Each call should consistently return the same value", 
                           result, is(vendor));
            }
        });
    }
}
