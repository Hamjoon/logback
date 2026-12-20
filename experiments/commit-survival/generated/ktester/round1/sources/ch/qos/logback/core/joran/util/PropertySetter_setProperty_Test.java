package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.PropertySetterException;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class PropertySetter_setProperty_Test {

    /**
     * Shared test context
     */
    private static Context context;

    /**
     * Helper that inspects the {@link Context}'s status list
     */
//     private static StatusChecker statusChecker;

    /**
     * The bean on which the PropertySetter will act
     */
    private TestBean bean;

    /**
     * Instance under test
     */
    private PropertySetter setter;

    /**
     * Utility bean description cache
     */
    private BeanDescriptionCache beanDescriptionCache;

    /**
     * Simple bean used for exercising {@link PropertySetter}.
     * It contains a handful of properties with conventional JavaBean setters,
     * plus a few special setters used by the extended test cases.
     */
    public static class TestBean {

        private int count;

        private double temperature;

        private String name;

        private boolean open;

        private Charset charset;

        // -------------------------------------------------
        // Regular properties (used by the basic tests)
        // -------------------------------------------------
        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public double getTemperature() {
            return temperature;
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean isOpen() {
            return open;
        }

        public void setOpen(boolean open) {
            this.open = open;
        }

        public Charset getCharset() {
            return charset;
        }

        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        // -------------------------------------------------
        // Additional properties for the extended tests
        // -------------------------------------------------
        private String sample;

        public String getSample() {
            return sample;
        }

        public void setSample(String sample) {
            // No conversion – just store the string
            this.sample = sample;
        }

        private String errorProne;

        public String getErrorProne() {
            return errorProne;
        }

        /**
         * Setter that deliberately throws {@link PropertySetterException}
         * to simulate a conversion failure inside the private {@code setProperty}
         * helper.
         */
        public void setErrorProne(String value) throws PropertySetterException {
            throw new PropertySetterException("forced error", new IllegalArgumentException("bad value"));
        }

        /**
         * Setter that throws an unchecked exception. The outer {@code setProperty}
         * method must not catch this, allowing it to propagate.
         */
        public void setRuntimeError(String value) {
            throw new IllegalStateException("runtime failure");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh bean for each test
        bean = new TestBean();
        // Real cache (the cache itself does not need external resources)
        beanDescriptionCache = new BeanDescriptionCache(context);
        // Create the PropertySetter and bind the context
        setter = new PropertySetter(beanDescriptionCache, bean);
        setter.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure that each test starts with a clean status list
        statusChecker.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No explicit resources to release – just clear the context.
        ((ContextBase) context).reset();
    }

    @Test
    void setProperty_nullValue_isNoOp() {
        // Arrange
        bean.setCount(5);
        // Act
        setter.setProperty("count", null);
        // Assert – value unchanged and no warning produced
        assertEquals(5, bean.getCount(), "Property should stay unchanged when value is null");
        assertTrue(statusChecker.getStatusList().isEmpty(), "No status should be added when value is null");
    }

    @Test
    void setProperty_successfulBasicConversions() {
        // Act
        setter.setProperty("count", "42");
        setter.setProperty("temperature", "36.6");
        setter.setProperty("name", "Alice");
        setter.setProperty("open", "true");
        setter.setProperty("charset", "UTF-8");
        // Assert
        assertEquals(42, bean.getCount(), "int conversion failed");
        assertEquals(36.6d, bean.getTemperature(), 0.0001, "double conversion failed");
        assertEquals("Alice", bean.getName(), "String conversion failed");
        assertTrue(bean.isOpen(), "boolean conversion failed");
        assertEquals(Charset.forName("UTF-8"), bean.getCharset(), "charset conversion failed");
        // No warnings should have been generated
        assertTrue(statusChecker.getStatusList().isEmpty(), "Successful conversions must not produce warnings");
    }

    @Test
    void setProperty_unknownProperty_addsWarning() {
        // Act
        setter.setProperty("nonExisting", "value");
        // Assert – bean unchanged
        assertNull(bean.getName(), "Bean should stay untouched for unknown property");
        // Verify that a warning about missing setter was added
        assertTrue(statusChecker.containsWarningMessage("No setter for property [nonExisting]"), "Expected warning about missing setter");
    }

    @Test
    void setProperty_invalidValue_addsWarning() {
        // Act – try to set an int property with a non‑numeric string
        setter.setProperty("count", "notANumber");
        // Assert – original value unchanged (default 0)
        assertEquals(0, bean.getCount(), "Invalid conversion must not modify the property");
        // Verify that a warning about the failure was added
        assertTrue(statusChecker.containsWarningMessage("Failed to set property [count]"), "Expected warning about conversion failure");
    }

    @Test
    void setProperty_invalidCharset_addsWarning() {
        // Act – supply an unsupported charset name
        setter.setProperty("charset", "UNKNOWN-CHARSET");
        // Assert – charset stays null
        assertNull(bean.getCharset(), "Invalid charset should result in null value");
        // Verify warning about UnsupportedCharsetException
        assertTrue(statusChecker.containsException(UnsupportedCharsetException.class), "Expected UnsupportedCharsetException warning");
    }

    @Test
    void setProperty_nullPropertyName_addsWarning() {
        // Act – name is null, value is non‑null
        setter.setProperty(null, "someValue");
        // No property should have been set
        assertNull(bean.getName(), "Bean should remain unchanged when name is null");
        // Verify that a warning mentioning a null property name is added
        assertTrue(statusChecker.containsWarningMessage("No setter for property [null]"), "Expected warning for null property name");
    }

    @Test
    void setProperty_nullNameAndNullValue_isNoOp() {
        // Act – both arguments null
        setter.setProperty(null, null);
        // No warning must be recorded because the method returns early on null value
        assertTrue(statusChecker.getStatusList().isEmpty(), "No status should be added when both name and value are null");
    }

    @Test
    void setProperty_successfulCustomSetterInvocation() {
        // The bean has a setter setSample(String) that stores the raw string.
        setter.setProperty("sample", "42");
        // Verify that the field was set correctly and no warning was emitted.
        assertEquals("42", bean.getSample(), "Custom setter was not invoked correctly");
        assertTrue(statusChecker.getStatusList().isEmpty(), "Successful custom setter should not generate warnings");
    }

    @Test
    void setProperty_setterThrowsPropertySetterException_addsWarning() {
        // Act – invoke a setter that deliberately throws PropertySetterException
        setter.setProperty("errorProne", "bad");
        // The bean's field should stay at its default (null)
        assertNull(bean.getErrorProne(), "Value must not be set when setter throws PropertySetterException");
        // Verify that a warning containing the expected text is present
        assertTrue(statusChecker.containsWarningMessage("Failed to set property [errorProne] to value \"bad\""), "Expected warning about PropertySetterException");
    }

    @Test
    void setProperty_setterThrowsUncheckedException_propagates() {
        // The underlying setter throws IllegalStateException – we expect it to bubble up.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> setter.setProperty("runtimeError", "trigger"), "Unchecked exceptions must propagate");
        assertEquals("runtime failure", thrown.getMessage(), "Unexpected exception message");
        // No warning should have been added because the exception bypasses the catch block.
        assertTrue(statusChecker.getStatusList().isEmpty(), "No warning should be logged when an unchecked exception propagates");
    }
}