package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

    /**
     * A thin concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method so that we can invoke it from the test code.
     */
    private static class ExposedBoldCyanCompositeConverter extends BoldCyanCompositeConverter<String> {
        public String callGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Helper method to create a fresh instance of the converter under test.
     */
    private ExposedBoldCyanCompositeConverter createConverter() {
        ExposedBoldCyanCompositeConverter converter = new ExposedBoldCyanCompositeConverter();
        // The converter implements LifeCycle – we start it so that it behaves like a
        // fully‑initialised component (many CompositeConverter implementations expect
        // start() to have been called before convert()).
        converter.start();
        return converter;
    }

    // -----------------------------------------------------------------------
    // 1.  Public methods of BoldCyanCompositeConverter (inherited)
    // -----------------------------------------------------------------------
    // The class itself does not declare any public methods.  All public behaviour
    // is inherited from its super‑classes:
    //   - CompositeConverter<E> : convert(E), getChildConverter(), setChildConverter(...), toString()
    //   - DynamicConverter<E> : start(), stop(), isStarted(), setOptionList(...), getFirstOption(),
    //                           getOptionList(), setContext(...), getContext(),
    //                           addStatus(...), addInfo(...), addWarn(...), addError(...)
    //   - LifeCycle            : start(), stop(), isStarted()
    //   - ContextAware         : setContext(...), getContext(), addStatus(...), addInfo(...),
    //                           addWarn(...), addError(...)
    // The tests below exercise a representative subset of these public methods.

    // -----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_returnsBoldCyan() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        String result = converter.callGetForegroundColorCode("anyEvent");
        // ANSIConstants.BOLD + ANSIConstants.CYAN_FG is the expected prefix
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    @Test
    public void testGetForegroundColorCode_withNullEvent_returnsBoldCyan() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        String result = converter.callGetForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    @Test
    public void testLifecycle_startAndStop() {
        ExposedBoldCyanCompositeConverter converter = new ExposedBoldCyanCompositeConverter();
        assertFalse("Converter should not be started before start()", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testConvert_withoutChild_returnsNull() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        // No child converter has been set; the default behaviour of CompositeConverter
        // is to return null (or the raw input).  We assert the null case because that
        // is the safest expectation without relying on internal implementation details.
        assertNull("convert() should return null when no child converter is configured", converter.convert("event"));
    }

    @Test
    public void testOptionListHandling_doesNotThrow() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        List<String> options = Collections.singletonList("someOption");
        // The base class stores the list; we only verify that no exception is thrown.
        converter.setOptionList(options);
        assertEquals("The first option should be retrievable via getFirstOption()", "someOption", converter.getFirstOption());
        assertSame("The option list returned should be the same instance we set", options, converter.getOptionList());
    }

    @Test
    public void testContextAwareMethods() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public String getName() { return "testContext"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };
        converter.setContext(mockContext);
        assertSame("getContext() should return the context that was set", mockContext, converter.getContext());
    }

    @Test
    public void testStatusAndErrorReporting_doNotThrow() {
        ExposedBoldCyanCompositeConverter converter = createConverter();
        // These methods are part of ContextAware; they should never throw.
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
        // Adding a status object – we use a minimal stub.
        Status stubStatus = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public String getMessage() { return "stub"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
        };
        converter.addStatus(stubStatus);
        // If we reach this point without an exception, the test passes.
        assertTrue(true);
    }
}
