package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_setProperty_Test {

    private static Context context;

    private SimpleBean bean;

    private PropertySetter setter;

    /**
     * Subclass of {@link PropertySetter} that captures warnings issued via
     * {@link ContextAwareBase#addWarn(String)}.  This allows us to verify that
     * a warning is emitted when a property cannot be set.
     */
    private static class TestablePropertySetter extends PropertySetter {

        private final List<String> warnings = new ArrayList<>();

        TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " : " + ex.getMessage());
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * Simple bean used for the happy‑path tests.
     */
    public static class SimpleBean {

        /* fields used by the “intValue / stringValue / booleanValue / charset” tests */
        private int intValue;

        private String stringValue;

        private boolean booleanValue;

        private Charset charset;

        /* fields used by the “count / name / open” tests */
        private int count;

        private String name;

        private boolean open;

        /* ---------- intValue family ---------- */
        public void setIntValue(int intValue) {
            this.intValue = intValue;
        }

        public int getIntValue() {
            return intValue;
        }

        /* ---------- stringValue family ---------- */
        public void setStringValue(String stringValue) {
            this.stringValue = stringValue;
        }

        public String getStringValue() {
            return stringValue;
        }

        /* ---------- booleanValue family ---------- */
        public void setBooleanValue(boolean booleanValue) {
            this.booleanValue = booleanValue;
        }

        public boolean isBooleanValue() {
            return booleanValue;
        }

        /* ---------- charset family ---------- */
        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        public Charset getCharset() {
            return charset;
        }

        /* ---------- count / name / open family ---------- */
        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setOpen(boolean open) {
            this.open = open;
        }

        public boolean isOpen() {
            return open;
        }
    }

    /**
     * Bean whose setter deliberately throws {@link PropertySetterException}.
     */
    public static class FailingBean {

        public void setFailingProperty(String value) throws PropertySetterException {
            throw new PropertySetterException("forced failure");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        bean = new SimpleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        setter = new PropertySetter(cache, bean);
        setter.setContext(context);
    }

    @Test
    void setProperty_assignsBasicValues() {
        setter.setProperty("count", "42");
        setter.setProperty("name", "logback");
        setter.setProperty("open", "true");
        setter.setProperty("charset", "UTF-8");
        assertEquals(42, bean.getCount(), "count should be set to 42");
        assertEquals("logback", bean.getName(), "name should be set to 'logback'");
        assertTrue(bean.isOpen(), "open should be true");
        assertEquals(Charset.forName("UTF-8"), bean.getCharset(), "charset should be UTF-8");
    }

    @Test
    void setProperty_ignoresNullValue() {
        // initialise bean with known values
        bean.setCount(7);
        bean.setName("initial");
        bean.setOpen(false);
        // invoke with null – nothing should change
        setter.setProperty("count", null);
        setter.setProperty("name", null);
        setter.setProperty("open", null);
        assertEquals(7, bean.getCount(), "count must remain unchanged");
        assertEquals("initial", bean.getName(), "name must remain unchanged");
        assertFalse(bean.isOpen(), "open must remain unchanged");
    }

    @Test
    void setProperty_emitsWarningWhenNoSetterFound() {
        // Use the testable subclass to capture warnings
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        TestablePropertySetter testable = new TestablePropertySetter(cache, bean);
        testable.setContext(context);
        // property “unknown” does not correspond to any setter on SimpleBean
        testable.setProperty("unknown", "value");
        // verify that a warning was recorded
        assertFalse(testable.getWarnings().isEmpty(), "A warning should be emitted when the property cannot be resolved");
        String warning = testable.getWarnings().get(0);
        assertTrue(warning.contains("No setter for property [unknown]"), "Warning message should mention the missing setter");
    }

    /**
     * Group: ValueIsNull – method should return without any side‑effects.
     */
    @Test
    void setProperty_valueIsNull_returnsImmediately() throws Exception {
        // Use the testable subclass to verify that no warning is emitted.
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        TestablePropertySetter testable = new TestablePropertySetter(cache, bean);
        testable.setContext(context);
        // invoke with null value
        testable.setProperty("anyProperty", null);
        // No warning should have been recorded.
        assertTrue(testable.getWarnings().isEmpty(), "No warnings should be emitted when value is null");
    }

    /**
     * Group: NoSetterFound – warning is emitted, object stays unchanged.
     */
    @Test
    void setProperty_noSetterFound_emitsWarningAndLeavesObjectUntouched() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        TestablePropertySetter testable = new TestablePropertySetter(cache, bean);
        testable.setContext(context);
        // The bean has no setter for "nonExistentProperty".
        testable.setProperty("nonExistentProperty", "someValue");
        // Verify warning content.
        List<String> warnings = testable.getWarnings();
        assertEquals(1, warnings.size(), "Exactly one warning should be recorded");
        assertTrue(warnings.get(0).contains("No setter for property [nonExistentProperty]"), "Warning must mention the missing setter");
    }

    /**
     * Group: SetterInvocationSuccess – int and String setters work correctly.
     */
    @ParameterizedTest(name = "[{index}] name={0}, value={1}, expected={2}")
    @CsvSource({ "intValue, 42, 42", "stringValue, helloWorld, helloWorld" })
    void setProperty_successfulInvocation(String name, String value, String expected) {
        setter.setProperty(name, value);
        if ("intValue".equals(name)) {
            assertEquals(Integer.parseInt(expected), bean.getIntValue(), "intValue should be set correctly");
        } else {
            assertEquals(expected, bean.getStringValue(), "stringValue should be set correctly");
        }
        // No warnings should be produced.
        // (Using reflection to obtain the underlying TestablePropertySetter is not needed here;
        // the default PropertySetter does not record warnings for successful sets.)
    }

    /**
     * Group: EmptyStringValue – empty string is passed unchanged.
     */
    @Test
    void setProperty_emptyString_isPassedToSetter() {
        setter.setProperty("stringValue", "");
        assertEquals("", bean.getStringValue(), "Empty string must be set unchanged");
    }

    /**
     * Group: WhitespaceStringValue – whitespace string is passed unchanged.
     */
    @Test
    void setProperty_whitespaceString_isPassedToSetter() {
        String ws = "   ";
        setter.setProperty("stringValue", ws);
        assertEquals(ws, bean.getStringValue(), "Whitespace string must be set unchanged");
    }

    /**
     * Group: SetterInvocationException – underlying setter throws PropertySetterException.
     */
    @Test
    void setProperty_setterThrowsPropertySetterException_emitsWarning() throws Exception {
        // Prepare a PropertySetter that works on FailingBean.
        FailingBean failingBean = new FailingBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        TestablePropertySetter testable = new TestablePropertySetter(cache, failingBean);
        testable.setContext(context);
        testable.setProperty("failingProperty", "trigger");
        List<String> warnings = testable.getWarnings();
        assertEquals(1, warnings.size(), "A warning should be recorded");
        assertTrue(warnings.get(0).contains("Failed to set property [failingProperty]"), "Warning must mention the failed property");
        assertTrue(warnings.get(0).contains("forced failure"), "Original exception message should be part of the warning");
    }

    /**
     * Group: AggregationAssessorRuntimeException – unchecked exception propagates.
     */
    @Test
    void setProperty_aggregationAssessorThrowsRuntimeException_propagates() throws Exception {
        // Mock AggregationAssessor to throw IllegalStateException.
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findSetterMethod(anyString())).thenThrow(new IllegalStateException("assessor broken"));
        // Inject the mock via reflection.
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, mockAssessor);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> setter.setProperty("anyProperty", "someValue"));
        assertEquals("assessor broken", ex.getMessage(), "The RuntimeException from the assessor should bubble up");
    }

    /**
     * Group: SetPropertyUncheckedException – conversion error escapes as IllegalArgumentException.
     */
    @Test
    void setProperty_invalidIntConversion_propagatesIllegalArgumentException() {
        // The int setter will try to parse "invalidFormat" and throw NumberFormatException.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> setter.setProperty("intValue", "invalidFormat"));
        assertTrue(ex.getMessage().contains("For input string"), "NumberFormatException (unchecked) should propagate");
    }

    /**
     * Group: NullAggregationAssessor – NPE when assessor is null.
     */
    @Test
    void setProperty_nullAggregationAssessor_throwsNullPointerException() throws Exception {
        // Nullify the aggregationAssessor field.
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, null);
        assertThrows(NullPointerException.class, () -> setter.setProperty("anyProperty", "value"), "Calling findSetterMethod on a null assessor should throw NPE");
    }

    /**
     * Group: NullObjClassWhenNoSetter – NPE while building warning message.
     */
    @Test
    void setProperty_objClassIsNull_andNoSetter_throwsNullPointerException() throws Exception {
        // Mock AggregationAssessor to return null (no setter found).
        AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
        when(mockAssessor.findSetterMethod(anyString())).thenReturn(null);
        // Inject mock assessor.
        Field assessorField = PropertySetter.class.getDeclaredField("aggregationAssessor");
        assessorField.setAccessible(true);
        assessorField.set(setter, mockAssessor);
        // Nullify objClass.
        Field objClassField = PropertySetter.class.getDeclaredField("objClass");
        objClassField.setAccessible(true);
        objClassField.set(setter, null);
        // Expect NPE before addWarn is invoked.
        assertThrows(NullPointerException.class, () -> setter.setProperty("missingProperty", "someValue"), "Building the warning string with a null objClass should throw NPE");
    }
}
