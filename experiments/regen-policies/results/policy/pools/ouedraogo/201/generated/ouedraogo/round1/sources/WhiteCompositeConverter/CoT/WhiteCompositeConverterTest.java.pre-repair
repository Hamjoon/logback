package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link WhiteCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from the super‑classes.</li>
 *   <li>Correct ANSI colour code insertion (white).</li>
 *   <li>Behaviour with null / empty child output.</li>
 *   <li>Lifecycle handling (start / stop).</li>
 *   <li>Option list handling.</li>
 *   <li>Context getter / setter.</li>
 * </ul>
 */
public class WhiteCompositeConverterTest {

    /**
     * A tiny concrete {@link Converter} used as a child for the composite
     * converter. It simply returns the string supplied at construction time,
     * ignoring the event argument.
     */
    private static class DummyConverter extends Converter<Object> {
        private final String value;

        DummyConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /**
     * Sub‑class that exposes the protected {@code getForegroundColorCode}
     * method so that it can be tested directly.
     */
    private static class TestableWhiteCompositeConverter extends WhiteCompositeConverter<Object> {
        String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signatures (extracted from the hierarchy)
    // ------------------------------------------------------------------------
    // The following public methods are available on WhiteCompositeConverter
    // (inherited from its super‑classes):
    //
    //   String convert(Object event)
    //   void setChildConverter(Converter<Object> child)
    //   Converter<Object> getChildConverter()
    //   String toString()
    //   void start()
    //   void stop()
    //   boolean isStarted()
    //   void setOptionList(List<String> optionList)
    //   String getFirstOption()
    //   List<String> getOptionList()
    //   void setContext(Context context)
    //   Context getContext()
    //   void addStatus(Status status)
    //   void addInfo(String msg)
    //   void addInfo(String msg, Throwable ex)
    //   void addWarn(String msg)
    //   void addWarn(String msg, Throwable ex)
    //   void addError(String msg)
    //   void addError(String msg, Throwable ex)

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsWhiteConstant() {
        TestableWhiteCompositeConverter converter = new TestableWhiteCompositeConverter();
        String code = converter.exposeGetForegroundColorCode(new Object());
        // ANSIConstants.WHITE_FG is the expected constant
        assertThat("Foreground color code must be the white ANSI constant",
                code, is(equalTo(ANSIConstants.WHITE_FG)));
    }

    @Test
    public void testConvertAddsWhiteAnsiCode() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // set a child that returns a known payload
        converter.setChildConverter(new DummyConverter("payload"));
        // start the component – many CompositeConverters ignore the start flag,
        // but the real implementation checks it, so we start it to be safe.
        converter.start();

        String result = converter.convert(new Object());

        // The result must contain the white colour code and the original payload.
        assertNotNull("Result must not be null", result);
        assertThat(result, containsString(ANSIConstants.WHITE_FG));
        assertThat(result, containsString("payload"));
        // The result should also contain the reset sequence (DEFAULT_FG) at the end.
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
    }

    @Test
    public void testConvertWithNullChildReturnsNull() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // No child converter is set – this is an edge case.
        converter.start();

        String result = converter.convert(new Object());

        // According to the contract of CompositeConverter, a null child should
        // cause a null result rather than an NPE.
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // Child that deliberately returns null
        converter.setChildConverter(new DummyConverter(null));
        converter.start();

        String result = converter.convert(new Object());

        // The implementation should gracefully handle a null payload.
        // Expected behaviour: the colour codes are still added around an empty string.
        assertNotNull("Result should not be null even if child returns null", result);
        assertThat(result, containsString(ANSIConstants.WHITE_FG));
        assertThat(result, not(containsString("null"))); // literal "null" should not appear
    }

    // ------------------------------------------------------------------------
    // 3.  Lifecycle tests
    // ------------------------------------------------------------------------

    @Test
    public void testLifecycleStartStop() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    // ------------------------------------------------------------------------
    // 4.  Option list handling tests (edge cases)
    // ------------------------------------------------------------------------

    @Test
    public void testOptionListIsStoredAndRetrievedCorrectly() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        List<String> opts = Collections.singletonList("firstOption");
        converter.setOptionList(opts);

        assertEquals("First option must be returned correctly",
                "firstOption", converter.getFirstOption());

        assertSame("Returned option list must be the same instance that was set",
                opts, converter.getOptionList());
    }

    @Test
    public void testOptionListWithEmptyList() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        converter.setOptionList(Collections.emptyList());

        assertNull("getFirstOption() should return null for an empty option list",
                converter.getFirstOption());
        assertTrue("Option list should be empty", converter.getOptionList().isEmpty());
    }

    @Test
    public void testSetOptionListWithNullDoesNotThrow() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // The API does not forbid null; we verify that it is handled gracefully.
        converter.setOptionList(null);
        assertNull("Option list should be null after setting null", converter.getOptionList());
        assertNull("First option should be null when option list is null", converter.getFirstOption());
    }

    // ------------------------------------------------------------------------
    // 5.  Context handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testSetAndGetContext() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // Context is a class from logback; we can use a simple stub implementation.
        Context stubContext = new Context() {
            // Minimal stub – all methods are no‑ops for the purpose of the test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        converter.setContext(stubContext);
        assertSame("The context retrieved must be the same instance that was set",
                stubContext, converter.getContext());
    }

    // ------------------------------------------------------------------------
    // 6.  toString() sanity check
    // ------------------------------------------------------------------------

    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertThat(s, containsString(WhiteCompositeConverter.class.getSimpleName()));
    }

    // ------------------------------------------------------------------------
    // 7.  Status / Info / Warn / Error methods – they should not throw.
    // ------------------------------------------------------------------------

    @Test
    public void testLoggingMethodsDoNotThrow() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // These methods are part of ContextAware; we simply verify that they
        // execute without throwing an exception.
        converter.addInfo("info message");
        converter.addInfo("info with exception", new RuntimeException("test"));
        converter.addWarn("warn message");
        converter.addWarn("warn with exception", new IllegalStateException("test"));
        converter.addError("error message");
        converter.addError("error with exception", new AssertionError("test"));
        // No assertions – the absence of an exception is the success criterion.
    }
}
