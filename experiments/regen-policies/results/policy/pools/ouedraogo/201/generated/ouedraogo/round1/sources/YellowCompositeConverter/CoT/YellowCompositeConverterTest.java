package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YellowCompositeConverterTest {

    /**
     * Helper method to expose the protected {@code getForegroundColorCode}
     * of {@link YellowCompositeConverter} via reflection.
     */
    private String invokeGetForegroundColorCode(YellowCompositeConverter<?> converter, Object event) {
        try {
            Method m = YellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper method to expose the protected {@code transform} method of the
     * {@link ForegroundCompositeConverterBase} class via reflection.
     */
    private String invokeTransform(YellowCompositeConverter<?> converter, Object event, String in) {
        try {
            Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("transform", Object.class, String.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event, in);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * A minimal {@link Converter} implementation that simply returns a pre‑defined string.
     */
    private static class StubConverter extends Converter<Object> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(Object event) {
            return result;
        }
    }

    /**
     * PUBLIC METHOD LIST (inherited and declared)
     *
     * - String convert(E event)                         // from CompositeConverter
     * - Converter<E> getChildConverter()               // from CompositeConverter
     * - void setChildConverter(Converter<E> child)       // from CompositeConverter
     * - String toString()                                // from CompositeConverter
     * - void start()                                     // from LifeCycle / DynamicConverter
     * - void stop()                                      // from LifeCycle / DynamicConverter
     * - boolean isStarted()                             // from LifeCycle / DynamicConverter
     * - void setOptionList(List<String> optionList)     // from DynamicConverter
     * - String getFirstOption()                         // from DynamicConverter
     * - List<String> getOptionList()                    // protected, from DynamicConverter
     * - void setContext(Context context)                 // from ContextAware / DynamicConverter
     * - Context getContext()                            // from ContextAware / DynamicConverter
     * - void addStatus(Status status)                   // from ContextAware / DynamicConverter
     * - void addInfo(String msg)                        // from ContextAware / DynamicConverter
     * - void addInfo(String msg, Throwable ex)         // from ContextAware / DynamicConverter
     * - void addWarn(String msg)                        // from ContextAware / DynamicConverter
     * - void addWarn(String msg, Throwable ex)         // from ContextAware / DynamicConverter
     * - void addError(String msg)                       // from ContextAware / DynamicConverter
     * - void addError(String msg, Throwable ex)        // from ContextAware / DynamicConverter
     * - protected String transform(E event, String in)  // overridden in ForegroundCompositeConverterBase
     * - protected abstract String getForegroundColorCode(E event) // overridden in YellowCompositeConverter
     */

    /** --------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------------- */

    @Test
    public void testGetForegroundColorCodeReturnsYellow() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertEquals("Foreground colour code should be the yellow ANSI constant",
                ANSIConstants.YELLOW_FG, code);
    }

    @Test
    public void testConvertWrapsChildOutputWithYellowCode() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // child that returns a known payload
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Expected format: YELLOW_FG + payload + ANSI reset (if any). We only assert that
        // the result starts with the yellow code and contains the payload.
        assertThat(result, startsWith(ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("payload"));
    }

    @Test
    public void testConvertWithEmptyChildOutput() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter child = new StubConverter("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // Should still contain the colour code even if payload is empty
        assertThat(result, startsWith(ANSIConstants.YELLOW_FG));
        // No other characters besides colour codes
        assertEquals(ANSIConstants.YELLOW_FG, result);
    }

    @Test
    public void testConvertWithNullEventDoesNotThrow() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter child = new StubConverter("nullEventTest");
        converter.setChildConverter(child);

        // The event is null; the implementation should not dereference it
        // because getForegroundColorCode does not use the event.
        String result = converter.convert(null);
        assertThat(result, startsWith(ANSIConstants.YELLOW_FG));
        assertThat(result, containsString("nullEventTest"));
    }

    @Test(expected = NullPointerException.class)
    public void testConvertWithoutChildThrowsNPE() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // No child converter set – the base implementation will attempt to call
        // child.convert(event) and therefore throw NPE.
        converter.convert(new Object());
    }

    /** --------------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     * -------------------------------------------------------------------- */

    @Test
    public void testTransformDirectlyMatchesConvertBehaviour() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        StubConverter child = new StubConverter("directTransform");
        converter.setChildConverter(child);

        // The public convert method internally calls transform, which we invoke via reflection.
        String viaConvert = converter.convert(new Object());
        String viaTransform = invokeTransform(converter, new Object(), "directTransform");

        // Both results should be identical.
        assertEquals(viaConvert, viaTransform);
    }

    @Test
    public void testMultipleConvertCallsAreStateless() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        StubConverter child = new StubConverter("repeat");
        converter.setChildConverter(child);

        String first = converter.convert("event1");
        String second = converter.convert("event2");

        // Both calls should produce the same coloured output irrespective of the event object.
        assertEquals(first, second);
        assertThat(first, startsWith(ANSIConstants.YELLOW_FG));
        assertThat(first, containsString("repeat"));
    }

    @Test
    public void testSetAndGetChildConverter() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        StubConverter child = new StubConverter("child");
        converter.setChildConverter(child);

        Converter<String> retrieved = converter.getChildConverter();
        assertSame("The retrieved child converter should be the one that was set", child, retrieved);
    }

    @Test
    public void testToStringContainsClassName() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        String s = converter.toString();
        assertThat(s, containsString(YellowCompositeConverter.class.getSimpleName()));
    }
}
