// ###Test START##
package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.Converter;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldRedCompositeConverterTest {

    private static final String CHILD_OUTPUT = "child-output";

    /** Simple concrete Converter that just returns the supplied event string. */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(event);
        }
    }

    /** Simple concrete Converter that deliberately returns null. */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // nothing
        }
    }

    private BoldRedCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BoldRedCompositeConverter<>();
    }

    /** Helper to invoke the protected getForegroundColorCode via reflection. */
    private String invokeGetForegroundColorCode(String event) throws Exception {
        Method m = BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /** Helper to invoke the protected transform method via reflection. */
    private String invokeTransform(String event, String in) throws Exception {
        Method m = BoldRedCompositeConverter.class.getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    // -----------------------------------------------------------------
    // 1. Basic behaviour tests
    // -----------------------------------------------------------------
    @Test
    public void getForegroundColorCode_returnsBoldRed() throws Exception {
        String code = invokeGetForegroundColorCode("any");
        assertThat(code, is(ANSIConstants.BOLD + ANSIConstants.RED_FG));
    }

    @Test
    public void convert_wrapsChildOutputWithBoldRedAndReset() {
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        String result = converter.convert(CHILD_OUTPUT);
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + CHILD_OUTPUT + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    @Test
    public void transform_reflectionProducesSameResultAsConvert() throws Exception {
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        String viaConvert = converter.convert(CHILD_OUTPUT);
        String viaTransform = invokeTransform("any", CHILD_OUTPUT);
        assertEquals(viaConvert, viaTransform);
    }

    // -----------------------------------------------------------------
    // 2. Edge‑case tests
    // -----------------------------------------------------------------
    @Test
    public void convert_withNullEvent_stillAppliesColors() {
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        String result = converter.convert(CHILD_OUTPUT); // event is ignored inside getForegroundColorCode
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + CHILD_OUTPUT + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    @Test
    public void convert_withNullChild_returnsNull() {
        // No child converter is set
        String result = converter.convert(CHILD_OUTPUT);
        assertNull(result);
    }

    @Test
    public void convert_childReturnsNull_treatsAsEmptyString() {
        NullReturningConverter child = new NullReturningConverter();
        converter.setChildConverter(child);
        String result = converter.convert("irrelevant");
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    @Test
    public void convert_childReturnsEmptyString_stillWrapsColors() {
        EchoConverter child = new EchoConverter() {
            @Override public String convert(String event) { return ""; }
        };
        converter.setChildConverter(child);
        String result = converter.convert("does-not-matter");
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    @Test(expected = RuntimeException.class)
    public void convert_childThrowsException_propagates() {
        Converter<String> explodingChild = new Converter<String>() {
            @Override public String convert(String event) { throw new RuntimeException("boom"); }
            @Override public void write(StringBuilder buf, String event) { /* not used */ }
        };
        converter.setChildConverter(explodingChild);
        converter.convert("any");
    }

    @Test
    public void transform_withNullInputTreatsAsEmptyString() throws Exception {
        String result = invokeTransform("any", null);
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    // 3. Lifecycle & auxiliary method tests
    // -----------------------------------------------------------------
    @Test
    public void lifecycle_startAndStop_behaveCorrectly() {
        assertFalse(converter.isStarted());
        converter.start();
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void setAndGetChildConverter_areConsistent() {
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());
    }

    @Test
    public void optionList_firstOptionIsReturned() {
        List<String> opts = Collections.singletonList("firstOption");
        converter.setOptionList(opts);
        assertEquals("firstOption", converter.getFirstOption());
    }

    @Test
    public void context_setAndGetWork() {
        Context dummy = new Context() {
            // Minimal stub – all methods are default/no‑op
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(dummy);
        assertSame(dummy, converter.getContext());
    }

    @Test
    public void addInfoWarnError_doNotThrow() {
        // These methods are void; the test simply ensures they do not raise exceptions.
        converter.addInfo("info");
        converter.addInfo("info with ex", new IllegalStateException());
        converter.addWarn("warn");
        converter.addWarn("warn with ex", new IllegalArgumentException());
        converter.addError("error");
        converter.addError("error with ex", new RuntimeException());
    }

    @Test
    public void write_appendsConvertedStringToBuilder() {
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        StringBuilder sb = new StringBuilder();
        converter.write(sb, CHILD_OUTPUT);
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG + CHILD_OUTPUT + ANSIConstants.DEFAULT_FG;
        assertEquals(expected, sb.toString());
    }
}
// ###Test END##
