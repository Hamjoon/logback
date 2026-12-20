package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Test suite for {@link IdentityCompositeConverter}.
 *
 * The class under test only overrides {@code transform(E, String)} to return the
 * supplied string unchanged.  The test therefore concentrates on:
 *
 * <ul>
 *   <li>the basic contract of {@code transform}</li>
 *   <li>handling of {@code null} values for both parameters</li>
 *   <li>behaviour of the inherited public API (option handling, child
 *       converter management and the {@link LifeCycle} methods)</li>
 *   <li>edge‑case scenarios that could surface NPEs or unexpected results</li>
 * </ul>
 *
 * All tests use only the public (or protected) API that is declared in the
 * supplied class hierarchy – no extra mocking or subclassing of library types
 * is performed.
 */
public class IdentityCompositeConverterTest {

    /** Helper to obtain a fresh instance for each test. */
    private IdentityCompositeConverter<String> newConverter() {
        return new IdentityCompositeConverter<>();
    }

    /* --------------------------------------------------------------
     *  Tests for the overridden transform method
     * -------------------------------------------------------------- */

    @Test
    public void transformReturnsSameString() throws Exception {
        IdentityCompositeConverter<String> icc = newConverter();
        String input = "sample message";
        // Use reflection because transform is protected
        java.lang.reflect.Method m = IdentityCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(icc, "anyEvent", input);
        assertSame("transform should return the exact same String instance",
                input, result);
    }

    @Test
    public void transformHandlesNullInputString() throws Exception {
        IdentityCompositeConverter<String> icc = newConverter();
        java.lang.reflect.Method m = IdentityCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(icc, "anyEvent", null);
        assertNull("transform must return null when the input string is null", result);
    }

    @Test
    public void transformIgnoresEventParameter() throws Exception {
        IdentityCompositeConverter<String> icc = newConverter();
        java.lang.reflect.Method m = IdentityCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        String input = "unchanged";
        // Pass a different event object each time – result must stay the same
        String r1 = (String) m.invoke(icc, "event1", input);
        String r2 = (String) m.invoke(icc, 12345, input);
        String r3 = (String) m.invoke(icc, null, input);
        assertEquals(input, r1);
        assertEquals(input, r2);
        assertEquals(input, r3);
    }

    /* --------------------------------------------------------------
     *  Tests for option handling (inherited from DynamicConverter)
     * -------------------------------------------------------------- */

    @Test
    public void setOptionListAndGetFirstOption() {
        IdentityCompositeConverter<String> icc = newConverter();
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        icc.setOptionList(opts);
        assertEquals("first", icc.getFirstOption());
    }

    @Test
    public void getFirstOptionReturnsNullWhenOptionListIsEmpty() {
        IdentityCompositeConverter<String> icc = newConverter();
        icc.setOptionList(Collections.emptyList());
        assertNull("First option should be null for an empty option list", icc.getFirstOption());
    }

    @Test
    public void setOptionListAcceptsNullWithoutThrowing() {
        IdentityCompositeConverter<String> icc = newConverter();
        // The contract does not forbid null; we only verify that no NPE is thrown
        icc.setOptionList(null);
        // Subsequent calls should behave gracefully
        assertNull("First option must be null after setting a null option list", icc.getFirstOption());
    }

    /* --------------------------------------------------------------
     *  Tests for child converter management (inherited from CompositeConverter)
     * -------------------------------------------------------------- */

    @Test
    public void setAndGetChildConverter() {
        IdentityCompositeConverter<String> icc = newConverter();
        // Use a simple anonymous Converter implementation as a concrete child
        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "child:" + event;
            }
        };
        icc.setChildConverter(child);
        assertSame("The retrieved child converter should be the same instance that was set",
                child, icc.getChildConverter());
    }

    @Test
    public void setChildConverterAcceptsNull() {
        IdentityCompositeConverter<String> icc = newConverter();
        icc.setChildConverter(null);
        assertNull("getChildConverter should return null after setting null", icc.getChildConverter());
    }

    /* --------------------------------------------------------------
     *  Tests for LifeCycle methods (inherited from DynamicConverter)
     * -------------------------------------------------------------- */

    @Test
    public void lifecycleStartStop() {
        IdentityCompositeConverter<String> icc = newConverter();
        // The default state before start() is unspecified; we simply verify that
        // the calls do not throw and that isStarted reflects the expected state.
        icc.start();
        assertTrue("Converter should report started after start()", icc.isStarted());
        icc.stop();
        assertFalse("Converter should report not started after stop()", icc.isStarted());
    }

    /* --------------------------------------------------------------
     *  Tests for toString (inherited from CompositeConverter)
     * -------------------------------------------------------------- */

    @Test
    public void toStringDoesNotThrowAndReturnsNonNull() {
        IdentityCompositeConverter<String> icc = newConverter();
        String s = icc.toString();
        assertNotNull("toString should never return null", s);
        // The exact format is implementation dependent; we only check that it contains the class name
        assertThat(s, containsString(IdentityCompositeConverter.class.getSimpleName()));
    }
}
