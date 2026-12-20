package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConverterTest {

    /**
     * Simple concrete implementation of the abstract Converter class.
     * It converts a {@link String} event to upper‑case; a {@code null}
     * event is represented by the literal string {@code "null"}.
     */
    private static class UpperCaseStringConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event == null ? "null" : event.toUpperCase();
        }
    }

    @Test
    public void testWrite_AppendsConvertedString() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "abc");
        assertEquals("prefix-ABC", sb.toString());
    }

    @Test
    public void testWrite_WithNullEvent_AppendsLiteralNull() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, null);
        assertEquals("null", sb.toString());
    }

    @Test
    public void testGetNext_ReturnsNullWhenNotSet() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        assertNull("Next converter should be null before it is set", conv.getNext());
    }

    @Test
    public void testSetNext_And_GetNext_WorkCorrectly() {
        UpperCaseStringConverter first = new UpperCaseStringConverter();
        UpperCaseStringConverter second = new UpperCaseStringConverter();

        first.setNext(second);
        assertSame("getNext should return the converter that was set", second, first.getNext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetNext_ThrowsIfAlreadySet() {
        UpperCaseStringConverter first = new UpperCaseStringConverter();
        UpperCaseStringConverter second = new UpperCaseStringConverter();
        UpperCaseStringConverter third = new UpperCaseStringConverter();

        first.setNext(second);
        // second call must fail
        first.setNext(third);
    }

    @Test
    public void testSetNext_AllowsSettingNull() {
        UpperCaseStringConverter conv = new UpperCaseStringConverter();
        // Setting a null next should be allowed (no exception) and leave next as null
        conv.setNext(null);
        assertNull("Next converter should be null after setting null", conv.getNext());
    }

    @Test
    public void testWrite_DoesNotAutomaticallyInvokeNext() {
        UpperCaseStringConverter first = new UpperCaseStringConverter();
        UpperCaseStringConverter second = new UpperCaseStringConverter() {
            @Override
            public String convert(String event) {
                // Distinguish the second converter's output
                return event == null ? "SECOND_NULL" : ("SECOND_" + event.toUpperCase());
            }
        };
        first.setNext(second);

        StringBuilder sb = new StringBuilder();
        // Only the first converter is asked to write; the next converter must not be invoked automatically.
        first.write(sb, "test");
        assertEquals("Only the first converter's result should be present", "TEST", sb.toString());

        // Manually invoke the next converter to verify its behaviour.
        second.write(sb, "test");
        assertEquals("Both results concatenated when both converters are called explicitly",
                "TESTSECOND_TEST", sb.toString());
    }
}
