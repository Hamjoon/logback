package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * Exposes the protected getForegroundColorCode method so that it can be tested directly.
     */
    private static class TestableBoldWhiteCompositeConverter extends BoldWhiteCompositeConverter<String> {
        public String exposeGetForegroundColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void getForegroundColorCode_returnsBoldWhite() {
        TestableBoldWhiteCompositeConverter converter = new TestableBoldWhiteCompositeConverter();
        String code = converter.exposeGetForegroundColorCode("any");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void convert_wrapsChildOutputWithBoldWhitePrefix() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "CHILD_OUTPUT";
            }
        };
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("IGNORED_EVENT");
        assertNotNull(result);
        assertTrue("Result must start with the ANSI colour prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result must contain the child output", result.contains("CHILD_OUTPUT"));
    }

    /* -------------------------------------------------
     *  Edge‑case / exception handling tests
     * ------------------------------------------------- */

    @Test
    public void convert_withNullChildConverter_returnsOnlyPrefixOrNull() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(null);
        converter.start();

        String result = converter.convert("event");
        // Acceptable behaviours: null (no child) or just the colour prefix.
        assertTrue(result == null ||
                   result.equals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
    }

    @Test
    public void convert_whenChildReturnsNull_handlesGracefully() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null; // child deliberately returns null
            }
        };
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("event");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
    }

    @Test
    public void convert_withNullEvent_doesNotThrow() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "output";
            }
        };
        converter.setChildConverter(child);
        converter.start();

        // Passing a null event – should be tolerated
        String result = converter.convert(null);
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue(result.contains("output"));
    }

    @Test
    public void convert_beforeLifecycleStart_stillWorks() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "msg";
            }
        };
        converter.setChildConverter(child);
        // deliberately NOT calling start()

        String result = converter.convert("event");
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue(result.contains("msg"));
    }

    @Test
    public void setEmptyOptionList_hasNoImpactOnConversion() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        List<String> empty = Collections.emptyList();
        converter.setOptionList(empty);

        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "opt";
            }
        };
        converter.setChildConverter(child);
        converter.start();

        String result = converter.convert("event");
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue(result.contains("opt"));
    }
}
