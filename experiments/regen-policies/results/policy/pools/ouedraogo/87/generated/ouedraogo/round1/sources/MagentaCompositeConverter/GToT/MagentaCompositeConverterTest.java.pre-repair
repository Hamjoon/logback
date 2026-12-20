package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link MagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API exposed by {@code MagentaCompositeConverter} and its super‑classes</li>
 *   <li>Normal conversion flow (child converter returns a non‑null string)</li>
 *   <li>Edge cases – null child, null event, child returning {@code null}</li>
 *   <li>Lifecycle handling (start / stop)</li>
 *   <li>Option handling (option list & first option)</li>
 *   <li>Context handling</li>
 * </ul>
 *
 * The implementation of {@link ForegroundCompositeConverterBase} wraps the
 * child output with the ANSI colour code returned by {@code getForegroundColorCode}
 * and the reset code defined in {@link ANSIConstants#DEFAULT_FG}.  The constant
 * values are read via reflection so the test does not depend on the exact
 * escape‑sequence literals.
 */
public class MagentaCompositeConverterTest {

    private MagentaCompositeConverter<Object> converter;
    private SimpleStringConverter child;

    /**
     * A minimal concrete {@link Converter} that simply returns a fixed string.
     */
    private static class SimpleStringConverter extends Converter<Object> {
        private final String toReturn;

        SimpleStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(Object event) {
            return toReturn;
        }
    }

    @Before
    public void setUp() {
        converter = new MagentaCompositeConverter<>();
        child = new SimpleStringConverter("payload");
        converter.setChildConverter(child);
    }

    /**
     * Helper to read the ANSI colour constants without importing the internal class
     * directly (the test must compile even if the constant values change).
     */
    private static String getAnsiConstant(String fieldName) {
        try {
            java.lang.reflect.Field f = ANSIConstants.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new AssertionError("Unable to read ANSIConstants." + fieldName, e);
        }
    }

    // -------------------------------------------------------------------------
    //  Basic public API tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetChildConverter() {
        assertSame("Child converter should be returned unchanged", child, converter.getChildConverter());
    }

    @Test
    public void testSetChildConverter_Null() {
        converter.setChildConverter(null);
        assertNull("Child converter should be null after setting null", converter.getChildConverter());
    }

    @Test
    public void testToString_NotNull() {
        // The default implementation in CompositeConverter returns the class name.
        assertNotNull("toString() must never return null", converter.toString());
        assertTrue("toString() should contain class name",
                converter.toString().contains(MagentaCompositeConverter.class.getSimpleName()));
    }

    // -------------------------------------------------------------------------
    //  Lifecycle tests (inherited from DynamicConverter / LifeCycle)
    // -------------------------------------------------------------------------

    @Test
    public void testLifecycle_StartStop() {
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() should not be started", converter.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Option handling (inherited from DynamicConverter)
    // -------------------------------------------------------------------------

    @Test
    public void testOptionHandling() {
        List<String> opts = Collections.singletonList("firstOption");
        converter.setOptionList(opts);
        assertEquals("Option list must be stored unchanged", opts, converter.getOptionList());
        assertEquals("First option must be returned correctly", "firstOption", converter.getFirstOption());
    }

    // -------------------------------------------------------------------------
    //  Context handling (inherited from ContextAware)
    // -------------------------------------------------------------------------

    @Test
    public void testContextHandling() {
        Context mockContext = new Context() {
            // minimal stub – only required methods are implemented
            @Override public String getName() { return "testContext"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        converter.setContext(mockContext);
        assertSame("Context should be stored and returned", mockContext, converter.getContext());
    }

    // -------------------------------------------------------------------------
    //  Conversion tests – normal flow
    // -------------------------------------------------------------------------

    @Test
    public void testConvert_NormalPayload() {
        // Given a started converter (some implementations ignore start/stop, but it is good practice)
        converter.start();

        String result = converter.convert(new Object());

        // Expected format: <MAGENTA_FG>payload<DEFAULT_FG>
        String expectedPrefix = getAnsiConstant("MAGENTA_FG");
        String expectedSuffix = getAnsiConstant("DEFAULT_FG");

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with magenta colour code", result.startsWith(expectedPrefix));
        assertTrue("Result must end with default colour reset code", result.endsWith(expectedSuffix));
        assertTrue("Result must contain the child payload",
                result.contains("payload"));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvert_NullChild() {
        converter.setChildConverter(null);
        // According to the contract of CompositeConverter, a null child should lead to a null result
        // (or at least not throw NPE). We assert that the method returns null.
        assertNull("convert() should return null when child converter is null", converter.convert(new Object()));
    }

    @Test
    public void testConvert_ChildReturnsNull() {
        // Child that deliberately returns null
        converter.setChildConverter(new SimpleStringConverter(null));
        converter.start();

        String result = converter.convert(new Object());

        // The base implementation should still wrap the null string with colour codes,
        // resulting in only the prefix and suffix concatenated.
        String expectedPrefix = getAnsiConstant("MAGENTA_FG");
        String expectedSuffix = getAnsiConstant("DEFAULT_FG");

        assertNotNull("Result must not be null even if child returns null", result);
        assertEquals("Result should consist only of colour codes when child returns null",
                expectedPrefix + expectedSuffix, result);
    }

    @Test
    public void testConvert_NullEvent() {
        // The event object is not used by the magenta converter, but we verify that a null
        // event does not cause a NullPointerException.
        converter.start();
        String result = converter.convert(null);

        String expectedPrefix = getAnsiConstant("MAGENTA_FG");
        String expectedSuffix = getAnsiConstant("DEFAULT_FG");

        assertNotNull("Result must not be null when event is null", result);
        assertTrue("Result must still contain colour prefix", result.startsWith(expectedPrefix));
        assertTrue("Result must still contain colour suffix", result.endsWith(expectedSuffix));
    }

    // -------------------------------------------------------------------------
    //  Additional sanity test – ensure protected method returns the expected constant
    // -------------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCode_ProtectedMethod() throws Exception {
        // Use reflection to invoke the protected method directly
        java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String colourCode = (String) m.invoke(converter, new Object());

        assertEquals("Protected method must return the magenta ANSI code",
                getAnsiConstant("MAGENTA_FG"), colourCode);
    }
}
