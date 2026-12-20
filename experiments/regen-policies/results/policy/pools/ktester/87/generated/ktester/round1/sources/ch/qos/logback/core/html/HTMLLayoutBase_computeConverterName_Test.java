package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class HTMLLayoutBase_computeConverterName_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Concrete subclass used only for testing the protected method.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are needed for this test.
            return Collections.emptyMap();
        }

        // HTMLLayoutBase is abstract – we must implement {@code doLayout}.
        @Override
        public String doLayout(Object event) {
            // The layout is irrelevant for these tests.
            return "";
        }

        /**
         * Exposes the protected {@code computeConverterName} for testing.
         */
        String exposeComputeConverterName(ch.qos.logback.core.pattern.Converter<Object> c) {
            return computeConverterName(c);
        }
    }

    /**
     * Simple converter whose class name ends with "Converter".
     */
    private static class DummyConverter extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
            /* no‑op */
        }

        public void stop() {
            /* no‑op */
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter whose class name does NOT contain the word "Converter".
     */
    private static class NoSuffix extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
            /* no‑op */
        }

        public void stop() {
            /* no‑op */
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter whose name contains "Converter" in the middle.
     */
    private static class MidConverterName extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Simple converter whose name does not contain the word "Converter".
     */
    private static class Simple extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name does not contain the word "Converter".
     */
    private static class DummyNoConverter extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name ends with "Converter".
     */
    private static class MyConverter extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name contains "Converter" in the middle.
     */
    private static class MySpecialConverterXYZ extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name is exactly "Converter".
     * This class intentionally shadows the imported type, but it extends the *fully‑qualified*
     * {@code ch.qos.logback.core.pattern.Converter} to avoid cyclic inheritance.
     */
    private static class Converter extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name starts with "Converter" but has extra characters.
     */
    private static class ConverterXYZ extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Class name contains two occurrences of "Converter".
     */
    private static class MyConverterSpecialConverter extends ch.qos.logback.core.pattern.Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
    }

    /**
     * Supplies the arguments for {@link #computeConverterName_variousScenarios}.
     */
    private static Stream<Arguments> computeConverterNameProvider() {
        return Stream.of(Arguments.of(new DummyNoConverter(), "DummyNoConverter", "Class name does not contain the word 'Converter'; method should return the full simple class name."), Arguments.of(new MyConverter(), "My", "Class name ends with 'Converter'; method should strip the suffix and return the prefix."), Arguments.of(new MySpecialConverterXYZ(), "MySpecial", "Class name contains 'Converter' in the middle; method should return the substring before the first occurrence."), Arguments.of(new Converter(), "", "Class name is exactly 'Converter'; index is 0, so the method returns an empty string."), Arguments.of(new MyConverterSpecialConverter(), "My", "Class name contains two occurrences of 'Converter'; method should use the first occurrence and return the prefix before it."), Arguments.of(new ConverterXYZ(), "", "Class name starts with 'Converter' but has additional characters; first occurrence is at index 0, so the method returns an empty string."));
    }

    @Test
    void computeConverterName_removesConverterSuffix_whenPresent() {
        // GIVEN
        DummyConverter converter = new DummyConverter();
        // WHEN
        String result = layout.exposeComputeConverterName(converter);
        // THEN
        // The class name is "DummyConverter", the method should strip the suffix.
        assertEquals("Dummy", result);
    }

    @Test
    void computeConverterName_returnsFullClassName_whenSuffixAbsent() {
        // GIVEN
        NoSuffix converter = new NoSuffix();
        // WHEN
        String result = layout.exposeComputeConverterName(converter);
        // THEN
        // The class name does not contain "Converter", so the full name is returned.
        assertEquals("NoSuffix", result);
    }

    @Test
    void computeConverterName_returnsClassName_whenConverterWordIsInMiddle() {
        // GIVEN
        MidConverterName converter = new MidConverterName();
        // WHEN
        String result = layout.exposeComputeConverterName(converter);
        // THEN
        // The first occurrence of "Converter" is at index 3 ("MidConverterName" -> "Mid").
        assertEquals("Mid", result);
    }

    @Test
    void computeConverterName_returnsClassName_whenConverterWordNotFound() {
        // GIVEN
        Simple converter = new Simple();
        // WHEN
        String result = layout.exposeComputeConverterName(converter);
        // THEN
        assertEquals("Simple", result);
    }

    /**
     * Parameterised test that verifies the behaviour of {@code computeConverterName}
     * for a variety of class‑name patterns.
     *
     * @param converter the converter instance to be examined
     * @param expected   the expected result of {@code computeConverterName}
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("computeConverterNameProvider")
//     void computeConverterName_variousScenarios(Converter<Object> converter, String expected, String description) {
//         // WHEN
//         String result = layout.exposeComputeConverterName(converter);
//         // THEN
//         assertEquals(expected, result, description);
//     }

    @Test
    void computeConverterName_throwsNullPointerException_whenArgumentIsNull() {
        // GIVEN
        ch.qos.logback.core.pattern.Converter<Object> nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.exposeComputeConverterName(nullConverter), "Passing a null reference should result in a NullPointerException because the method dereferences the argument.");
    }
}