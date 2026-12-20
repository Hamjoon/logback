package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.spi.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Verify that the colour code returned by the overridden method is exactly the
     * concatenation of the BOLD and MAGENTA foreground ANSI constants.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // the event parameter is irrelevant for this implementation – even a null value must work
        String code = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * The converter inherits the LifeCycle contract from DynamicConverter.
     * After {@code start()} the component must report {@code isStarted()==true},
     * and after {@code stop()} it must report {@code false}.
     */
    @Test
    public void testLifeCycle_startAndStop() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // initially not started
        assertFalse(converter.isStarted());

        converter.start();
        assertTrue(converter.isStarted());

        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * Verify option handling – the base class stores a list of options.
     * When the list is {@code null} or empty {@code getFirstOption()} must return {@code null}.
     * When there are several options the first one must be returned.
     */
    @Test
    public void testOptionHandling_firstOption() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // null option list → first option is null
        converter.setOptionList(null);
        assertNull(converter.getFirstOption());

        // empty list → first option is null
        converter.setOptionList(Collections.emptyList());
        assertNull(converter.getFirstOption());

        // list with one element
        List<String> one = Collections.singletonList("first");
        converter.setOptionList(one);
        assertEquals("first", converter.getFirstOption());

        // list with multiple elements – still the first one
        List<String> many = new ArrayList<>();
        many.add("alpha");
        many.add("beta");
        many.add("gamma");
        converter.setOptionList(many);
        assertEquals("alpha", converter.getFirstOption());
    }

    /**
     * The {@code setContext}/{@code getContext} pair is defined in the
     * {@link ch.qos.logback.core.spi.ContextAware} interface.
     * A simple sanity check ensures that a context object can be stored and retrieved.
     */
    @Test
    public void testContextAware_setAndGetContext() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – only the methods required by the interface are needed.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
        };
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());
    }

    /**
     * The {@code toString()} method is inherited from {@link ch.qos.logback.core.pattern.CompositeConverter}.
     * The default implementation returns the class name; this test confirms that it does not
     * throw and contains the simple class name.
     */
    @Test
    public void testToString_containsClassName() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull(s);
        assertThat(s, org.hamcrest.Matchers.containsString("BoldMagentaCompositeConverter"));
    }

    /**
     * Verify that {@code getFormattingInfo()} never returns {@code null}.
     * The method is final in {@link FormattingConverter} and must always provide a
     * {@link FormatInfo} instance (the default one if none was set).
     */
    @Test
    public void testFormattingInfo_isNeverNull() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        FormatInfo info = converter.getFormattingInfo();
        assertNotNull(info);
    }

    /**
     * The {@code write(StringBuilder, E)} method from {@link FormattingConverter}
     * delegates to {@code convert(E)} and appends the result.
     * With no child converter set, {@code convert} returns {@code null},
     * therefore {@code write} should leave the buffer unchanged.
     */
    @Test
    public void testWrite_withoutChildLeavesBufferUnchanged() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        StringBuilder sb = new StringBuilder("prefix-");
        converter.write(sb, new Object()); // no child converter configured
        assertEquals("prefix-", sb.toString());
    }
}
