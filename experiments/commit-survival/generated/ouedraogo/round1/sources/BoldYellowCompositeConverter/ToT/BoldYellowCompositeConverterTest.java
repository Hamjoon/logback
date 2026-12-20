package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.YELLOW_FG;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldYellowCompositeConverter}.
 *
 * The tests exercise:
 * <ul>
 *   <li>the concrete implementation of {@code getForegroundColorCode}</li>
 *   <li>the {@link LifeCycle} contract (start/stop/isStarted)</li>
 *   <li>option handling inherited from {@link DynamicConverter}</li>
 *   <li>basic behaviour of {@link CompositeConverter#convert(Object)}</li>
 *   <li>the {@code toString()} implementation (must not be {@code null})</li>
 * </ul>
 *
 * No mocking frameworks are used; only real objects from the public API are
 * instantiated.  The test class lives in the same package as the class under
 * test, therefore the protected {@code getForegroundColorCode} method is
 * directly accessible.
 */
public class BoldYellowCompositeConverterTest {

    /**
     * Verify that the colour code returned by the overridden method matches the
     * constants defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldYellow() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // The method does not depend on the event – we can pass {@code null}
        String code = converter.getForegroundColorCode(null);
        assertEquals("The ANSI colour code should be bold + yellow", BOLD + YELLOW_FG, code);
    }

    /**
     * The {@link LifeCycle} methods must behave as documented:
     * <ul>
     *   <li>after {@code start()} the component reports {@code isStarted()==true}</li>
     *   <li>after {@code stop()} the component reports {@code isStarted()==false}</li>
     * </ul>
     */
    @Test
    public void testLifeCycle_startAndStop() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Ensure that option handling works correctly:
     * <ul>
     *   <li>the first option is returned by {@code getFirstOption()}</li>
     *   <li>the underlying list can be retrieved via {@code getOptionList()}</li>
     *   <li>setting a {@code null} list does not cause an exception and yields {@code null}</li>
     * </ul>
     */
    @Test
    public void testOptionHandling() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // ---- normal list ----
        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        converter.setOptionList(options);

        assertEquals("First option should be returned", "first", converter.getFirstOption());
        assertSame("Returned list must be the same instance supplied", options, converter.getOptionList());

        // ---- null list ----
        converter.setOptionList(null);
        assertNull("First option must be null when option list is null", converter.getFirstOption());
        assertNull("Option list must be null after setting null", converter.getOptionList());
    }

    /**
     * {@link CompositeConverter#convert(Object)} delegates to the child converter
     * (if any) and then applies {@code transform}.  When no child is configured,
     * the method should simply return {@code null} rather than throwing a
     * {@link NullPointerException}.  This test checks the null‑safe behaviour.
     */
    @Test
    public void testConvert_withoutChildConverter_returnsNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // No child converter is set – the default is {@code null}
        Object result = converter.convert(new Object());
        assertNull("convert() must return null when no child converter is present", result);
    }

    /**
     * Verify that {@code toString()} never returns {@code null}.  The concrete
     * implementation is not part of the public contract, therefore we only
     * assert non‑nullity and a non‑empty result.
     */
    @Test
    public void testToString_isNonNullAndNonEmpty() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() must not return an empty string", s.trim().isEmpty());
    }

    /**
     * The {@link ContextAware} methods are no‑ops in the base implementation,
     * but they must be callable without throwing an exception.  This test
     * simply invokes each method with dummy arguments.
     */
    @Test
    public void testContextAware_methodsDoNotThrow() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Dummy objects – the concrete classes are not required for the test
        Context dummyContext = null;
        Status dummyStatus = null;

        // The contract does not specify any side‑effects, only that the calls are safe
        converter.setContext(dummyContext);
        assertEquals("getContext() should return the value set via setContext()", dummyContext, converter.getContext());

        converter.addStatus(dummyStatus);
        converter.addInfo("info message");
        converter.addInfo("info with throwable", new RuntimeException("test"));
        converter.addWarn("warn message");
        converter.addWarn("warn with throwable", new IllegalStateException("test"));
        converter.addError("error message");
        converter.addError("error with throwable", new Exception("test"));
        // No assertions – the mere absence of exceptions is the success criterion
    }

    /**
     * The {@link FormattingConverter} part of the hierarchy provides a
     * {@link FormatInfo} object.  The default must be non‑null.  This test checks
     * that the getter never returns {@code null} even before any explicit
     * configuration.
     */
    @Test
    public void testFormattingInfo_isNeverNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        FormatInfo fmtInfo = converter.getFormattingInfo();
        assertNotNull("FormattingInfo must never be null", fmtInfo);
    }
}
