package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldWhiteCompositeConverterTest {

    private BoldWhiteCompositeConverter<String> converter;

    /**
     * A very small {@link Converter} implementation used as a child for the
     * {@link BoldWhiteCompositeConverter}. It simply returns the event string
     * unchanged.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    @Before
    public void setUp() {
        converter = new BoldWhiteCompositeConverter<>();
        // attach a child converter so that {@code convert(...)} has something to delegate to
        converter.setChildConverter(new EchoConverter());
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} method returns the
     * concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#WHITE_FG}.
     * The method is {@code protected}, therefore we invoke it via reflection.
     */
    @Test
    public void testGetForegroundColorCode_ReturnsBoldWhite() throws Exception {
        // Use reflection to access the protected method
        Method method = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // The method does not use the event argument, so we can pass null
        String result = (String) method.invoke(converter, (Object) null);

        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals("Foreground color code should be BOLD + WHITE_FG", expected, result);
    }

    /**
     * The {@code convert} method is inherited from {@link CompositeConverter}.
     * When a child converter is present, the result must contain the colour code
     * prefix returned by {@code getForegroundColorCode} and the child output.
     */
    @Test
    public void testConvert_IncludesColorPrefixAndChildOutput() {
        // The converter has not been started yet; start it to follow the normal lifecycle
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        String payload = "sample-message";
        String result = converter.convert(payload);

        // The result should start with the colour prefix
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertTrue("Result should start with the colour prefix",
                result != null && result.startsWith(expectedPrefix));

        // The payload produced by the child converter must appear in the result
        assertTrue("Result should contain the child converter output",
                result.contains(payload));

        // Lifecycle stop
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /**
     * Ensure that the converter correctly reports its type hierarchy.
     * This is not a functional test of behaviour but guarantees that the
     * concrete class is assignable to the expected super‑classes and interfaces.
     */
    @Test
    public void testTypeHierarchy() {
        assertTrue("Instance should be a ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
        assertTrue("Instance should be a CompositeConverter",
                converter instanceof CompositeConverter);
        assertTrue("Instance should be a ContextAware (via DynamicConverter)",
                converter instanceof ContextAware);
    }

    /**
     * Verify that setting a {@code null} child converter does not cause a
     * {@code NullPointerException} when {@code convert} is called. The expected
     * behaviour (as defined by the Logback library) is to return {@code null}
     * because there is nothing to delegate to.
     */
    @Test
    public void testConvert_WithNullChild_ReturnsNull() {
        BoldWhiteCompositeConverter<String> noChild = new BoldWhiteCompositeConverter<>();
        noChild.start();

        // Explicitly set the child to null
        noChild.setChildConverter(null);

        String result = noChild.convert("any");
        assertNull("When no child converter is set, convert() should return null", result);
    }
}
