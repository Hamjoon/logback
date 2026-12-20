package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_getCharset_Test {

    private DummyEncoder<Object> encoder;

    /**
     * Container class describing one scenario for the parameterised test.
     */
    private static class Scenario {

        final String description;

        final boolean setFirst;

        // may be null when setFirst == true
        final Charset firstCharset;

        final boolean setSecond;

        // may be null when setSecond == true
        final Charset secondCharset;

        final boolean setHeader;

        final String fileHeader;

        final boolean setFooter;

        final String fileFooter;

        final Charset expected;

        Scenario(String description, boolean setFirst, Charset firstCharset, boolean setSecond, Charset secondCharset, boolean setHeader, String fileHeader, boolean setFooter, String fileFooter, Charset expected) {
            this.description = description;
            this.setFirst = setFirst;
            this.firstCharset = firstCharset;
            this.setSecond = setSecond;
            this.secondCharset = secondCharset;
            this.setHeader = setHeader;
            this.fileHeader = fileHeader;
            this.setFooter = setFooter;
            this.fileFooter = fileFooter;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor for a clean instance before each test.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        encoder = null;
    }

    /**
     * Supplies all additional scenarios described in the JSON test‑case list.
     */
    private static Stream<Scenario> provideCharsetScenarios() {
        return Stream.of(// 1. ISO‑8859‑1
        new Scenario("After setCharset(ISO_8859_1) getCharset() returns the same instance", true, StandardCharsets.ISO_8859_1, false, null, false, null, false, null, StandardCharsets.ISO_8859_1), // 2. UTF‑16LE
        new Scenario("After setCharset(UTF_16LE) getCharset() returns the same instance", true, StandardCharsets.UTF_16LE, false, null, false, null, false, null, StandardCharsets.UTF_16LE), // 3. Two successive setCharset calls – last one wins
        new Scenario("When setCharset is invoked twice, the last supplied charset (US_ASCII) is returned", true, StandardCharsets.UTF_8, true, StandardCharsets.US_ASCII, false, null, false, null, StandardCharsets.US_ASCII), // 4. Null first, then a valid charset
        new Scenario("Setting charset to null first and then to UTF_8 results in UTF_8 being returned", true, null, true, StandardCharsets.UTF_8, false, null, false, null, StandardCharsets.UTF_8), // 5. Unrelated properties (fileHeader/fileFooter) must not affect charset
        new Scenario("Changing fileHeader and fileFooter does not affect the stored charset (UTF_8)", true, StandardCharsets.UTF_8, false, null, true, "Header", true, "Footer", StandardCharsets.UTF_8), // 6. Charset obtained via Charset.forName("UTF-32BE")
        new Scenario("Charset.forName(\"UTF-32BE\") is stored and returned unchanged", true, Charset.forName("UTF-32BE"), false, null, false, null, false, null, Charset.forName("UTF-32BE")));
    }

    @Test
    @DisplayName("getCharset() returns null when no charset has been set")
    void defaultCharsetIsNull() {
        // given – encoder created in @BeforeEach
        // when
        Charset result = encoder.getCharset();
        // then
        assertNull(result, "Charset should be null if not explicitly set");
    }

    @Test
    @DisplayName("setCharset(Charset) stores the charset and getCharset() returns it")
    void setAndGetCharset() {
        // given
        Charset expected = StandardCharsets.UTF_8;
        // when
        encoder.setCharset(expected);
        Charset actual = encoder.getCharset();
        // then
        assertEquals(expected, actual, "getCharset() should return the charset that was set");
    }

    @Test
    @DisplayName("setCharset(null) clears the charset and getCharset() returns null")
    void setCharsetToNull() {
        // given – first set a non‑null charset to ensure the field changes
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        // when
        encoder.setCharset(null);
        Charset result = encoder.getCharset();
        // then
        assertNull(result, "Setting charset to null should result in getCharset() returning null");
    }

    @Test
    @DisplayName("Constructor with custom val does not affect charset handling")
    void constructorWithValDoesNotImpactCharset() {
        // given – create encoder with custom internal value (does not affect charset)
        DummyEncoder<Object> customEncoder = new DummyEncoder<>("custom");
        // when
        Charset before = customEncoder.getCharset();
        customEncoder.setCharset(StandardCharsets.US_ASCII);
        Charset after = customEncoder.getCharset();
        // then
        assertNull(before, "Initially charset should be null");
        assertEquals(StandardCharsets.US_ASCII, after, "After setting, getCharset() should return the new charset");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideCharsetScenarios")
    @DisplayName("Additional getCharset() scenarios")
    void additionalCharsetScenarios(Scenario s) {
        // given – a fresh encoder (created in @BeforeEach)
        // Apply the first setCharset if requested
        if (s.setFirst) {
            encoder.setCharset(s.firstCharset);
        }
        // Apply the second setCharset if requested
        if (s.setSecond) {
            encoder.setCharset(s.secondCharset);
        }
        // Apply unrelated properties if requested
        if (s.setHeader) {
            encoder.setFileHeader(s.fileHeader);
        }
        if (s.setFooter) {
            encoder.setFileFooter(s.fileFooter);
        }
        // when
        Charset actual = encoder.getCharset();
        // then
        assertEquals(s.expected, actual, s.description);
    }
}
