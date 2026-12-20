package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * Lists all public methods (including inherited ones) that are accessible on
     * {@link BoldWhiteCompositeConverter}.  The signatures are taken from the
     * API specifications supplied in the problem statement.
     *
     * <pre>
     *   // from LifeCycle
     *   void start()
     *   void stop()
     *   boolean isStarted()
     *
     *   // from DynamicConverter
     *   void setOptionList(List&lt;String&gt; optionList)
     *   String getFirstOption()
     *   void setContext(Context context)
     *   Context getContext()
     *   void addStatus(Status status)
     *   void addInfo(String msg)
     *   void addInfo(String msg, Throwable ex)
     *   void addWarn(String msg)
     *   void addWarn(String msg, Throwable ex)
     *   void addError(String msg)
     *   void addError(String msg, Throwable ex)
     *
     *   // from CompositeConverter
     *   String convert(E event)
     *   Converter&lt;E&gt; getChildConverter()
     *   void setChildConverter(Converter&lt;E&gt; child)
     *   String toString()
     *
     *   // from FormattingConverter
     *   FormatInfo getFormattingInfo()
     *   void setFormattingInfo(FormatInfo formattingInfo)
     *   void write(StringBuilder buf, E event)
     *
     *   // from Converter
     *   Converter&lt;E&gt; getNext()
     *   void setNext(Converter&lt;E&gt; next)
     *   String convert(E event)   // (re‑declared in CompositeConverter)
     *   void write(StringBuilder buf, E event) // (re‑declared in FormattingConverter)
     * </pre>
     *
     * The only method that {@code BoldWhiteCompositeConverter} introduces is the
     * protected {@code getForegroundColorCode(E)} which we will reach via reflection.
     */
    // ------------------------------------------------------------------------
    //  Basic behaviour tests (start/stop, option handling, context handling)
    // ------------------------------------------------------------------------

    @Test
    public void testLifeCycleStartStop() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it must be started", converter.isStarted());

        // calling start() again must keep the state started (idempotent)
        converter.start();
        assertTrue("Second start() must keep it started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it must be not started", converter.isStarted());

        // calling stop() again must keep the state stopped (idempotent)
        converter.stop();
        assertFalse("Second stop() must keep it stopped", converter.isStarted());
    }

    @Test
    public void testOptionListAndFirstOption() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // No option list set → first option should be null
        assertNull("No options → getFirstOption() must return null", converter.getFirstOption());

        // Set a normal list
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);
        assertEquals("First option must be returned", "first", converter.getFirstOption());

        // Edge case: list with a single null element
        List<String> nullFirst = Collections.singletonList(null);
        converter.setOptionList(nullFirst);
        assertNull("First option is null element → getFirstOption() must return null", converter.getFirstOption());

        // Edge case: empty list
        converter.setOptionList(Collections.emptyList());
        assertNull("Empty list → getFirstOption() must return null", converter.getFirstOption());

        // Edge case: null list (allowed by the signature)
        converter.setOptionList(null);
        assertNull("Null list → getFirstOption() must return null", converter.getFirstOption());
    }

    @Test
    public void testContextHandling() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        Context mockContext = Mockito.mock(Context.class);

        // initially context is null
        assertNull("Initially context must be null", converter.getContext());

        converter.setContext(mockContext);
        assertSame("Context set must be returned by getContext()", mockContext, converter.getContext());

        // set back to null
        converter.setContext(null);
        assertNull("After setting null, getContext() must return null", converter.getContext());
    }

    @Test
    public void testAddStatusInfoWarnErrorDoNotThrow() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        Status mockStatus = Mockito.mock(Status.class);
        Throwable ex = new RuntimeException("test");

        // The methods are void and should never throw – we simply invoke them.
        converter.addStatus(mockStatus);
        converter.addInfo("info message");
        converter.addInfo("info with exception", ex);
        converter.addWarn("warn message");
        converter.addWarn("warn with exception", ex);
        converter.addError("error message");
        converter.addError("error with exception", ex);
    }

    // ------------------------------------------------------------------------
    //  Tests for the protected getForegroundColorCode() via reflection
    // ------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsBoldWhite() throws Exception {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        Method method = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;

        // Normal (non‑null) event
        String result = (String) method.invoke(converter, "any event");
        assertEquals("Foreground code must be BOLD+WHITE_FG", expected, result);

        // Null event – method must ignore the argument
        String resultNull = (String) method.invoke(converter, new Object[]{null});
        assertEquals("Foreground code must be BOLD+WHITE_FG even for null event", expected, resultNull);
    }

    // ------------------------------------------------------------------------
    //  Additional edge‑case tests for lifecycle & option handling
    // ------------------------------------------------------------------------

    @Test
    public void testStartStopIdempotenceAndStateTransitions() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // start → stop → start sequence
        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        // multiple stop calls should keep it stopped
        converter.stop();
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testSetOptionListWithMutableListDoesNotAffectInternalStateAfterChange() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        List<String> mutable = new ArrayList<>();
        mutable.add("original");
        converter.setOptionList(mutable);

        // Change the original list after it has been set
        mutable.add("added later");

        // The converter should still see the first option as "original"
        assertEquals("original", converter.getFirstOption());
    }

    // ------------------------------------------------------------------------
    //  Tests for toString() – it should never be null
    // ------------------------------------------------------------------------

    @Test
    public void testToStringIsNotNull() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        assertNotNull("toString() must never return null", converter.toString());
    }
}
