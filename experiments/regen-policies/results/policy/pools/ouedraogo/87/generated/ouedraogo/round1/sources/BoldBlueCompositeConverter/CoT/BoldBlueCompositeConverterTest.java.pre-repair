package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldBlueCompositeConverterTest {

    /*** ----------------------------------------------------------------------
     *  Helper classes
     *  ------------------------------------------------------------------- ***/

    /** Simple stub converter that returns a predefined string. */
    private static class StubConverter extends Converter<Object> {
        private final String value;

        StubConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /** Simple stub implementation of ContextAware (required by some methods). */
    private static class DummyContextAware implements ContextAware {
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Simple stub implementation of LifeCycle (required by some methods). */
    private static class DummyLifeCycle implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /*** ----------------------------------------------------------------------
     *  1.  Public method signatures of BoldBlueCompositeConverter
     *  ------------------------------------------------------------------- ***/
    /*
        public String convert(E event)
        public Converter<E> getChildConverter()
        public void setChildConverter(Converter<E> child)
        public String toString()
        public void start()
        public void stop()
        public boolean isStarted()
        public void setOptionList(List<String> optionList)
        public String getFirstOption()
        public void setContext(Context context)
        public Context getContext()
        public void addStatus(Status status)
        public void addInfo(String msg)
        public void addInfo(String msg, Throwable ex)
        public void addWarn(String msg)
        public void addWarn(String msg, Throwable ex)
        public void addError(String msg)
        public void addError(String msg, Throwable ex)
        public FormatInfo getFormattingInfo()
        public void setFormattingInfo(FormatInfo formattingInfo)
        public void write(StringBuilder buf, E event)
    */

    /*** ----------------------------------------------------------------------
     *  2.  Basic test cases for each public method
     *  ------------------------------------------------------------------- ***/

    @Test
    public void testConvert_WithChildConverter_ReturnsChildOutputWrapped() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        // The actual result depends on the implementation of the base class.
        // At a minimum it must contain the child output.
        String result = converter.convert(new Object());
        assertNotNull("convert() should never return null when a child is present", result);
        assertThat("Result should contain the child converter's output", result, containsString("payload"));
    }

    @Test
    public void testConvert_WithNullChild_ReturnsNullOrEmpty() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        converter.setChildConverter(null); // explicitly set to null

        String result = converter.convert(new Object());
        // The contract of CompositeConverter when no child is set is to return null.
        // We accept either null or empty string as a reasonable outcome.
        assertTrue("Result should be null or empty when no child converter is set",
                result == null || result.isEmpty());
    }

    @Test
    public void testGetChildAndSetChildConverter() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        StubConverter child = new StubConverter("x");
        converter.setChildConverter(child);
        Converter<Object> retrieved = converter.getChildConverter();
        assertSame("The retrieved child converter must be the same instance that was set", child, retrieved);
    }

    @Test
    public void testToString_NotNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        assertNotNull("toString() must not return null", converter.toString());
    }

    @Test
    public void testLifecycle_StartStop_IsStarted() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    @Test
    public void testOptionList_EmptyAndNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Empty list
        List<String> empty = Collections.emptyList();
        converter.setOptionList(empty);
        assertNull("getFirstOption() should return null when option list is empty", converter.getFirstOption());

        // Null list – the implementation in the superclass tolerates null,
        // but we verify that calling it does not throw an exception.
        try {
            converter.setOptionList(null);
        } catch (Exception e) {
            fail("setOptionList(null) should not throw an exception, but got: " + e);
        }
    }

    @Test
    public void testContextAware_SetAndGetContext() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        // Use a dummy Context implementation (null is acceptable for the purpose of this test)
        converter.setContext(null);
        assertNull("getContext() should return the same context that was set (null in this case)", converter.getContext());
    }

    @Test
    public void testFormattingInfo_GetSet() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        FormatInfo fmt = new FormatInfo(0, 10, true);
        converter.setFormattingInfo(fmt);
        assertSame("FormattingInfo retrieved must be the same instance that was set", fmt, converter.getFormattingInfo());
    }

    @Test
    public void testWrite_AppendsConvertedString() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        StubConverter child = new StubConverter("write-test");
        converter.setChildConverter(child);

        StringBuilder sb = new StringBuilder();
        converter.write(sb, new Object());

        String output = sb.toString();
        assertNotNull("write() must produce a non‑null string", output);
        assertThat("output must contain the child converter's payload", output, containsString("write-test"));
    }

    /*** ----------------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     *  ------------------------------------------------------------------- ***/

    @Test
    public void testGetForegroundColorCode_Reflection_ReturnsBoldBlue() throws Exception {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // The method is protected; obtain it via reflection.
        Method method = BoldBlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, new Object());

        // Expected value is the concatenation of the two constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;
        assertEquals("getForegroundColorCode must return BOLD + BLUE_FG", expected, code);
    }

    @Test
    public void testConvert_NullEvent_DoesNotThrow() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        StubConverter child = new StubConverter("null-event");
        converter.setChildConverter(child);

        try {
            String result = converter.convert(null);
            assertNotNull("Result should not be null even when the event argument is null", result);
            assertThat(result, containsString("null-event"));
        } catch (Exception e) {
            fail("convert(null) should not throw an exception, but threw: " + e);
        }
    }

    @Test
    public void testWrite_NullStringBuilder_ThrowsNPE() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();
        StubConverter child = new StubConverter("irrelevant");
        converter.setChildConverter(child);

        try {
            converter.write(null, new Object());
            fail("write(null, ...) is expected to throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetChildConverter_NullThenNonNull() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Set to null first – should be allowed.
        converter.setChildConverter(null);
        assertNull("Child converter should be null after setting null", converter.getChildConverter());

        // Then set a real child.
        StubConverter child = new StubConverter("re‑assign");
        converter.setChildConverter(child);
        assertSame("Child converter must be the newly assigned instance", child, converter.getChildConverter());
    }

    @Test
    public void testAddInfo_AddWarn_AddError_DoNotThrow() {
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // These methods are inherited from ContextAware; they should never throw.
        try {
            converter.addInfo("info message");
            converter.addInfo("info with exception", new RuntimeException("test"));
            converter.addWarn("warn message");
            converter.addWarn("warn with exception", new IllegalStateException("test"));
            converter.addError("error message");
            converter.addError("error with exception", new Exception("test"));
        } catch (Exception e) {
            fail("addInfo/addWarn/addError methods must not throw exceptions, but got: " + e);
        }
    }

    /*** ----------------------------------------------------------------------
     *  4.  Summary – all public behaviour exercised
     *  ------------------------------------------------------------------- ***/

    // No additional code required – the tests above collectively cover
    // the public contract of BoldBlueCompositeConverter.
}
