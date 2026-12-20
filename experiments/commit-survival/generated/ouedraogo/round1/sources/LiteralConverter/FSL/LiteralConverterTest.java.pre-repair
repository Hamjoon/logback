package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LiteralConverterTest {

    // ------------------------------------------------------------
    //  convert(..) tests
    // ------------------------------------------------------------

    @Test
    public void convertShouldReturnProvidedLiteral() {
        LiteralConverter<String> lc = new LiteralConverter<>("literal-value");
        assertThat(lc.convert("any-input"), is("literal-value"));
        assertThat(lc.convert(null), is("literal-value"));
        assertThat(lc.convert(12345), is("literal-value"));
    }

    @Test
    public void convertShouldHandleEmptyStringLiteral() {
        LiteralConverter<Object> lc = new LiteralConverter<>("");
        assertThat(lc.convert(new Object()), is(""));
    }

    @Test
    public void convertShouldReturnNullWhenLiteralIsNull() {
        LiteralConverter<String> lc = new LiteralConverter<>(null);
        assertNull(lc.convert("whatever"));
    }

    // ------------------------------------------------------------
    //  setNext / getNext linkage tests
    // ------------------------------------------------------------

    @Test
    public void setNextShouldLinkConverters() {
        LiteralConverter<String> first = new LiteralConverter<>("first");
        LiteralConverter<String> second = new LiteralConverter<>("second");
        LiteralConverter<String> third = new LiteralConverter<>("third");

        // link first -> second
        first.setNext(second);
        assertSame(second, first.getNext());

        // chain further: second -> third
        second.setNext(third);
        assertSame(third, second.getNext());

        // verify the whole chain
        assertSame(second, first.getNext());
        assertSame(third, first.getNext().getNext());
    }

    @Test
    public void setNextWithNullShouldClearLink() {
        LiteralConverter<String> lc = new LiteralConverter<>("solo");
        lc.setNext(null);
        assertNull(lc.getNext());
    }

    // ------------------------------------------------------------
    //  write(..) tests – delegated to convert(..)
    // ------------------------------------------------------------

    @Test
    public void writeShouldAppendLiteralToStringBuilder() {
        LiteralConverter<String> lc = new LiteralConverter<>("written");
        StringBuilder sb = new StringBuilder();

        lc.write(sb, "ignored-event");
        assertThat(sb.toString(), is("written"));
    }

    @Test
    public void writeShouldNotModifyBufferWhenLiteralIsNull() {
        LiteralConverter<String> lc = new LiteralConverter<>(null);
        StringBuilder sb = new StringBuilder("prefix-");
        lc.write(sb, "event");
        // The Converter.write implementation in Logback appends only if convert(event) != null
        assertThat(sb.toString(), is("prefix-"));
    }

    // ------------------------------------------------------------
    //  Direct field access (package‑private) sanity check
    // ------------------------------------------------------------

    @Test
    public void literalFieldShouldReflectConstructorArgument() throws NoSuchFieldException, IllegalAccessException {
        LiteralConverter<Integer> lc = new LiteralConverter<>("fieldCheck");
        // The field is package‑private, so we can access it directly
        assertEquals("fieldCheck", lc.literal);
    }
}
