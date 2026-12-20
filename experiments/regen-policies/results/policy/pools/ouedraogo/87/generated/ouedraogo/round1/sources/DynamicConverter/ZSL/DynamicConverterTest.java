package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DynamicConverterTest {

    /**
     * Minimal concrete implementation of the abstract {@link DynamicConverter}
     * needed for exercising the non‑abstract behaviour.
     */
    private static class TestConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // simple pass‑through conversion
            return event;
        }
    }

    @Test
    public void testLifeCycleStartStop() {
        TestConverter converter = new TestConverter();

        // initially not started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // start -> started flag true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop -> started flag false again
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling_nullAndEmpty() {
        TestConverter converter = new TestConverter();

        // null option list → first option is null
        converter.setOptionList(null);
        assertNull("First option must be null when option list is null", converter.getFirstOption());
        assertNull("Option list getter must return null when not set", converter.getOptionList());

        // empty option list → first option is null
        converter.setOptionList(Collections.emptyList());
        assertNull("First option must be null when option list is empty", converter.getFirstOption());
        assertEquals("Option list getter must return the empty list that was set",
                Collections.emptyList(), converter.getOptionList());
    }

    @Test
    public void testOptionListHandling_multipleElements() {
        TestConverter converter = new TestConverter();

        List<String> options = Arrays.asList("firstOption", "secondOption", "thirdOption");
        converter.setOptionList(options);

        // getOptionList should return the exact list instance we supplied
        assertSame("Option list getter must return the same instance set via setOptionList",
                options, converter.getOptionList());

        // getFirstOption must return the first element
        assertEquals("First option should be the first element of the list",
                "firstOption", converter.getFirstOption());
    }

    @Test
    public void testContextAwareDelegation_setAndGetContext() {
        TestConverter converter = new TestConverter();

        // Setting a null context should be accepted and retrieved as null
        converter.setContext(null);
        assertNull("Context should be null after setting null", converter.getContext());

        // The internal ContextAwareBase instance should hold a reference to the
        // declaring converter as its declared origin.
        try {
            Field cabField = DynamicConverter.class.getDeclaredField("cab");
            cabField.setAccessible(true);
            ContextAwareBase cab = (ContextAwareBase) cabField.get(converter);

            Method getDeclaredOrigin = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
            getDeclaredOrigin.setAccessible(true);
            Object origin = getDeclaredOrigin.invoke(cab);

            assertSame("Declared origin of ContextAwareBase must be the converter instance",
                    converter, origin);
        } catch (Exception e) {
            fail("Reflection on internal ContextAwareBase failed: " + e);
        }
    }

    @Test
    public void testStatusReportingMethodsDoNotThrow() {
        TestConverter converter = new TestConverter();

        // These methods simply delegate to ContextAwareBase; we verify that they
        // execute without throwing any exception when no Context is configured.
        try {
            converter.addInfo("info message");
            converter.addInfo("info with exception", new RuntimeException("test"));
            converter.addWarn("warn message");
            converter.addWarn("warn with exception", new IllegalStateException("test"));
            converter.addError("error message");
            converter.addError("error with exception", new NullPointerException("test"));
            converter.addStatus(new Status() {
                @Override public int getLevel() { return 0; }
                @Override public int getEffectiveLevel() { return 0; }
                @Override public Object getOrigin() { return null; }
                @Override public String getMessage() { return "dummy"; }
                @Override public Throwable getThrowable() { return null; }
                @Override public long getTimestamp() { return System.currentTimeMillis(); }
                @Override public boolean hasChildren() { return false; }
                @Override public void add(Status child) {}
                @Override public boolean remove(Status child) { return false; }
                @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
                @Override public Long getDate() { return null; }
            });
        } catch (Exception e) {
            fail("Status reporting methods should not throw, but threw: " + e);
        }
    }
}
