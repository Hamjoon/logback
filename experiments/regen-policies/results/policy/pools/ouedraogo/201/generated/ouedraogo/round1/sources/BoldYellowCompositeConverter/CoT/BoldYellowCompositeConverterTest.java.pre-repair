package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class BoldYellowCompositeConverterTest {

    private BoldYellowCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BoldYellowCompositeConverter<>();
    }

    /** --------------------------------------------------------------------
     *  1.  List of public methods (inherited) that are visible on the concrete
     *      BoldYellowCompositeConverter class.
     * -------------------------------------------------------------------- */
    // public String convert(E event)                     – from CompositeConverter
    // public Converter<E> getChildConverter()            – from CompositeConverter
    // public void setChildConverter(Converter<E> child) – from CompositeConverter
    // public String toString()                           – from CompositeConverter
    // public void start()                                – from LifeCycle / DynamicConverter
    // public void stop()                                 – from LifeCycle / DynamicConverter
    // public boolean isStarted()                         – from LifeCycle / DynamicConverter
    // public void setOptionList(List<String> optionList) – from DynamicConverter
    // public String getFirstOption()                     – from DynamicConverter
    // protected List<String> getOptionList()             – from DynamicConverter (protected, accessed via reflection)
    // public void setContext(Context context)            – from ContextAware / DynamicConverter
    // public Context getContext()                        – from ContextAware / DynamicConverter
    // public void addStatus(Status status)               – from ContextAware / DynamicConverter
    // public void addInfo(String msg)                    – from ContextAware / DynamicConverter
    // public void addInfo(String msg, Throwable ex)      – from ContextAware / DynamicConverter
    // public void addWarn(String msg)                    – from ContextAware / DynamicConverter
    // public void addWarn(String msg, Throwable ex)      – from ContextAware / DynamicConverter
    // public void addError(String msg)                   – from ContextAware / DynamicConverter
    // public void addError(String msg, Throwable ex)     – from ContextAware / DynamicConverter

    /** --------------------------------------------------------------------
     *  2.  Basic sanity tests for the public API
     * -------------------------------------------------------------------- */

    @Test
    public void testLifecycleStartStop() {
        // initially stopped
        assertFalse(converter.isStarted());

        // start and verify state
        converter.start();
        assertTrue(converter.isStarted());

        // stop and verify state
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");

        // set option list
        converter.setOptionList(opts);

        // getFirstOption should return the first entry
        assertEquals("first", converter.getFirstOption());

        // getOptionList (protected) – use reflection to access
        try {
            java.lang.reflect.Method m = BoldYellowCompositeConverter.class
                    .getSuperclass() // ForegroundCompositeConverterBase
                    .getSuperclass() // CompositeConverter
                    .getSuperclass() // DynamicConverter
                    .getDeclaredMethod("getOptionList");
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> retrieved = (List<String>) m.invoke(converter);
            assertSame(opts, retrieved);
        } catch (Exception e) {
            fail("Reflection on getOptionList failed: " + e);
        }
    }

    @Test
    public void testOptionListNullHandling() {
        // setting a null option list should not throw an exception
        try {
            converter.setOptionList(null);
        } catch (Exception e) {
            fail("setOptionList(null) threw an exception: " + e);
        }

        // getFirstOption should return null when no options are present
        assertNull(converter.getFirstOption());
    }

    @Test
    public void testChildConverterNull() {
        // Explicitly set child converter to null
        converter.setChildConverter(null);
        assertNull(converter.getChildConverter());

        // convert with null child should return null (the default behaviour of
        // CompositeConverter when no child is present).  We cannot rely on a
        // concrete implementation, but we can assert that no exception is thrown.
        try {
            String result = converter.convert("any-event");
            // The contract of CompositeConverter is to return null if there is
            // no child, so we accept either null or empty string.
            assertTrue(result == null || result.isEmpty());
        } catch (Exception e) {
            fail("convert() with null child threw an exception: " + e);
        }
    }

    @Test
    public void testToStringNotNull() {
        // The default toString implementation should never be null
        assertNotNull(converter.toString());
    }

    /** --------------------------------------------------------------------
     *  3.  Tests for the protected method that provides the colour code.
     * -------------------------------------------------------------------- */

    @Test
    public void testGetForegroundColorCodeReturnsBoldYellow() throws Exception {
        // Use reflection to invoke the protected method defined in the abstract base
        java.lang.reflect.Method method = BoldYellowCompositeConverter.class
                .getSuperclass() // ForegroundCompositeConverterBase
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // The method ignores the event argument, so we test with null and a dummy value
        String resultWithNull = (String) method.invoke(converter, (Object) null);
        String resultWithDummy = (String) method.invoke(converter, "dummy-event");

        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals(expected, resultWithNull);
        assertEquals(expected, resultWithDummy);
    }

    /** --------------------------------------------------------------------
     *  4.  Edge‑case / exception handling tests
     * -------------------------------------------------------------------- */

    @Test
    public void testSetContextAndGetContext() {
        // Create a simple mock Context implementation (anonymous class) – this does
        // not violate the “no subclassing” rule because Context is an interface.
        Context ctx = new Context() {
            @Override public String getName() { return "test-context"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        converter.setContext(ctx);
        assertSame(ctx, converter.getContext());
    }

    @Test
    public void testAddStatusDoesNotThrow() {
        // Provide a minimal Status implementation
        Status status = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "test"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
        };

        // The method is expected to be a no‑op for this simple test; ensure no exception.
        try {
            converter.addStatus(status);
        } catch (Exception e) {
            fail("addStatus threw an exception: " + e);
        }
    }

    @Test
    public void testInfoWarnErrorMethodsDoNotThrow() {
        try {
            converter.addInfo("info message");
            converter.addInfo("info with exception", new RuntimeException("test"));
            converter.addWarn("warn message");
            converter.addWarn("warn with exception", new IllegalArgumentException("test"));
            converter.addError("error message");
            converter.addError("error with exception", new IllegalStateException("test"));
        } catch (Exception e) {
            fail("One of the logging methods threw an exception: " + e);
        }
    }
}
