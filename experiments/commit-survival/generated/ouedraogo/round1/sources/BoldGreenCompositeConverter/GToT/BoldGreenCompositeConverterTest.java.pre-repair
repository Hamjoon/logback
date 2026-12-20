package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    // -----------------------------------------------------------------------
    // 1.  Public API of BoldGreenCompositeConverter (inherited + declared)
    // -----------------------------------------------------------------------
    // public String convert(E event)
    // public void setChildConverter(Converter<E> child)
    // public Converter<E> getChildConverter()
    // public String toString()
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // public void setOptionList(List<String> optionList)
    // public String getFirstOption()
    // public List<String> getOptionList()
    // public void setContext(Context context)
    // public Context getContext()
    // public void addStatus(Status status)
    // public void addInfo(String msg)
    // public void addInfo(String msg, Throwable ex)
    // public void addWarn(String msg)
    // public void addWarn(String msg, Throwable ex)
    // public void addError(String msg)
    // public void addError(String msg, Throwable ex)
    // public FormatInfo getFormattingInfo()
    // public void setFormattingInfo(FormatInfo formattingInfo)
    // public void write(StringBuilder buf, E event)
    // -----------------------------------------------------------------------

    private BoldGreenCompositeConverter<String> converter;
    private SimpleStringConverter child;

    // -----------------------------------------------------------------------
    // Helper: a minimal concrete Converter that simply returns a constant string
    // -----------------------------------------------------------------------
    private static class SimpleStringConverter extends Converter<String> {
        private final String payload;

        SimpleStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            // ignore the incoming event, just return the payload
            return payload;
        }
    }

    @Before
    public void setUp() {
        converter = new BoldGreenCompositeConverter<>();
        child = new SimpleStringConverter("HELLO");
        converter.setChildConverter(child);
        // Most CompositeConverters need to be started before use
        converter.start();
    }

    // -----------------------------------------------------------------------
    // 2.  Basic functionality: getForegroundColorCode() returns BOLD+GREEN_FG
    // -----------------------------------------------------------------------
    @Test
    public void testGetForegroundColorCode_viaReflection() throws Exception {
        // The method is protected in the base class – use reflection to invoke it
        Method method = BoldGreenCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, "anyEvent");
        assertThat("Foreground color code must be BOLD + GREEN_FG",
                code, is(equalTo(ANSIConstants.BOLD + ANSIConstants.GREEN_FG)));
    }

    // -----------------------------------------------------------------------
    // 3.  Typical use‑case: convert(event) wraps child output in the colour codes
    // -----------------------------------------------------------------------
    @Test
    public void testConvert_wrapsChildOutputWithBoldGreenAndReset() {
        String result = converter.convert("ignoredEvent");
        // Expected format: <BOLD><GREEN>payload<RESET>
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        String expectedSuffix = ANSIConstants.DEFAULT; // DEFAULT is the reset code
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, endsWith(expectedSuffix));
        assertThat(result, containsString("HELLO"));
        // Ensure the payload appears exactly once and is not altered
        assertEquals(expectedPrefix + "HELLO" + expectedSuffix, result);
    }

    // -----------------------------------------------------------------------
    // 4.  Edge case: child converter returns null – should still produce colour codes only
    // -----------------------------------------------------------------------
    @Test
    public void testConvert_childReturnsNull() {
        // replace child with a converter that returns null
        converter.setChildConverter(new SimpleStringConverter(null));
        String result = converter.convert("event");
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT;
        assertEquals("When child returns null the converter should output only colour codes",
                expected, result);
    }

    // -----------------------------------------------------------------------
    // 5.  Edge case: no child converter set – convert should throw IllegalStateException
    // -----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testConvert_withoutChildConverter_throws() {
        BoldGreenCompositeConverter<String> lonely = new BoldGreenCompositeConverter<>();
        lonely.start(); // start the converter, but do NOT set a child
        lonely.convert("event");
    }

    // -----------------------------------------------------------------------
    // 6.  Edge case: null event – child converter receives null, should behave like normal
    // -----------------------------------------------------------------------
    @Test
    public void testConvert_nullEvent() {
        String result = converter.convert(null);
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "HELLO" + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------------
    // 7.  Lifecycle tests – start/stop/isStarted
    // -----------------------------------------------------------------------
    @Test
    public void testLifecycle() {
        BoldGreenCompositeConverter<String> lc = new BoldGreenCompositeConverter<>();
        assertFalse("Initially not started", lc.isStarted());
        lc.start();
        assertTrue("After start() it must be started", lc.isStarted());
        lc.stop();
        assertFalse("After stop() it must not be started", lc.isStarted());
    }

    // -----------------------------------------------------------------------
    // 8.  Option handling – setOptionList / getFirstOption
    // -----------------------------------------------------------------------
    @Test
    public void testOptionListHandling() {
        converter.setOptionList(Collections.singletonList("opt1"));
        assertEquals("First option must be the one we set", "opt1", converter.getFirstOption());
        assertThat(converter.getOptionList(), hasSize(1));
    }

    // -----------------------------------------------------------------------
    // 9.  Context handling – setContext / getContext
    // -----------------------------------------------------------------------
    @Test
    public void testContextAware() {
        Context dummyContext = new Context() {
            // Minimal stub implementation – only methods required for compilation
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };
        converter.setContext(dummyContext);
        assertSame("Context must be the same instance that was set", dummyContext, converter.getContext());
    }

    // -----------------------------------------------------------------------
    // 10.  FormattingInfo handling – setFormattingInfo / getFormattingInfo
    // -----------------------------------------------------------------------
    @Test
    public void testFormattingInfoPropagation() {
        FormatInfo fmt = new FormatInfo();
        fmt.setMinLength(5);
        fmt.setMaxLength(10);
        fmt.setLeftPad(false);
        converter.setFormattingInfo(fmt);
        FormatInfo retrieved = converter.getFormattingInfo();
        assertEquals(5, retrieved.getMinLength());
        assertEquals(10, retrieved.getMaxLength());
        assertFalse(retrieved.isLeftPad());
    }

    // -----------------------------------------------------------------------
    // 11.  write(StringBuilder, E) – should produce the same result as convert()
    // -----------------------------------------------------------------------
    @Test
    public void testWriteProducesSameResultAsConvert() {
        StringBuilder sb = new StringBuilder();
        converter.write(sb, "anyEvent");
        String viaWrite = sb.toString();
        String viaConvert = converter.convert("anyEvent");
        assertEquals("write() must produce the same string as convert()", viaConvert, viaWrite);
    }
}
