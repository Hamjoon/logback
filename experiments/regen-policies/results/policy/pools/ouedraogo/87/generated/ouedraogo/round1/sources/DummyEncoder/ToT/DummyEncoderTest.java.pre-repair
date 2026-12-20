package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class DummyEncoderTest {

    /*** Constructor tests ***/

    @Test
    public void defaultConstructor_setsDefaultVal() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        // The default value is DummyEncoder.DUMMY
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(DummyEncoder.DUMMY.getBytes(), result);
    }

    @Test
    public void stringConstructor_overridesDefaultVal() {
        String custom = "myCustomValue";
        DummyEncoder<Object> encoder = new DummyEncoder<>(custom);
        byte[] result = encoder.encode(new Object());
        assertArrayEquals(custom.getBytes(), result);
    }

    /*** Charset handling ***/

    @Test
    public void encodeString_usesDefaultCharsetWhenNoneSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("äöü");
        // No charset set – should use platform default
        byte[] expected = "äöü".getBytes(); // default charset
        byte[] actual = encoder.encode(new Object());
        assertArrayEquals(expected, actual);
    }

    @Test
    public void encodeString_usesExplicitCharsetWhenSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>("äöü");
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] expected = "äöü".getBytes(StandardCharsets.UTF_8);
        byte[] actual = encoder.encode(new Object());
        assertArrayEquals(expected, actual);
        // also verify getter returns the same charset
        assertEquals(StandardCharsets.UTF_8, encoder.getCharset());
    }

    /*** Header generation ***/

    @Test
    public void headerBytes_returnsEmptyWhenFileHeaderIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader(null);
        byte[] header = encoder.headerBytes();
        assertArrayEquals(new byte[0], header);
    }

    @Test
    public void headerBytes_includesLineSeparatorWhenHeaderIsNonNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String headerText = "HEADER";
        encoder.setFileHeader(headerText);
        byte[] header = encoder.headerBytes();
        String expectedString = headerText + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedString.getBytes(), header);
    }

    @Test
    public void headerBytes_withoutAdditionalSeparatorWhenHeaderIsEmptyString() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("");
        byte[] header = encoder.headerBytes();
        // Empty string does not increase length, thus no separator is appended
        assertArrayEquals(new byte[0], header);
    }

    /*** Footer generation ***/

    @Test
    public void footerBytes_returnsNullWhenFileFooterIsNull() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileFooter(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytes_returnsEncodedFooterWhenSet() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footer = "FOOTER";
        encoder.setFileFooter(footer);
        byte[] footerBytes = encoder.footerBytes();
        assertArrayEquals(footer.getBytes(), footerBytes);
    }

    /*** Header and Footer interaction with charset ***/

    @Test
    public void headerAndFooterRespectConfiguredCharset() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_16);
        encoder.setFileHeader("H");
        encoder.setFileFooter("F");
        byte[] header = encoder.headerBytes();
        byte[] footer = encoder.footerBytes();

        assertArrayEquals("H".getBytes(StandardCharsets.UTF_16), header);
        // Header appends a line separator, which must also be encoded with UTF‑16
        byte[] expectedHeader = ("H" + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_16);
        assertArrayEquals(expectedHeader, header);

        assertArrayEquals("F".getBytes(StandardCharsets.UTF_16), footer);
    }

    /*** Getter/Setter round‑trip tests ***/

    @Test
    public void getSetFileHeaderRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String header = "MyHeader";
        encoder.setFileHeader(header);
        assertEquals(header, encoder.getFileHeader());
    }

    @Test
    public void getSetFileFooterRoundTrip() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        String footer = "MyFooter";
        encoder.setFileFooter(footer);
        assertEquals(footer, encoder.getFileFooter());
    }

    /*** Ensure header() method is correctly delegated by headerBytes() ***/

    @Test
    public void headerBytesDelegatesToHeaderMethod() {
        DummyEncoder<Object> encoder = new DummyEncoder<>();
        encoder.setFileHeader("DelegateTest");
        // Call header() via reflection to compare results (optional, but we stay within allowed APIs)
        byte[] directHeader = encoder.header(); // package‑private, accessible within same package
        byte[] viaHeaderBytes = encoder.headerBytes();
        assertArrayEquals(directHeader, viaHeaderBytes);
    }
}
