package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Map;

class HTMLLayoutBase_computeConverterName_Test {

    private TestHTMLLayoutBase layout;

    /**
     * Concrete subclass exposing the protected method for testing.
     */
//     private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        /**
         * Expose the protected method.
         */
        String computeName(Converter<Object> c) {
            return computeConverterName(c);
        }

        /**
         * {@link HTMLLayoutBase} requires subclasses to provide a default converter map.
         * For the purpose of these tests we can safely return an empty map.
         */
//         @Override
//         protected Map<String, Converter<Object>> getDefaultConverterMap() {
//             return Collections.emptyMap();
//         }
    }

    // -----------------------------------------------------------------
    private static class Custom extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class SimpleConverter extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class PrefixConverterSuffix extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class NoMatch extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class ConverterOnly extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class ConverterAConverterB extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
        }

        public String convert(Object event) {
            return null;
        }
    }

    private static class FooConverter extends Converter<Object> {

        public void start() {
        }

        public void stop() {
        }

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void setContext(Context context) {
        }

        public Context getContext() {
            return null;
        }

        public void setParentConverter(Converter<?> parent) {
        }

        public Converter<?> getParentConverter() {
            return null;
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
     * Provides a stream of arguments: a concrete {@link Converter} instance and the
     * expected result of {@code computeConverterName}.
     */
    private static Stream<Arguments> provideComputeConverterNameCases() {
        return Stream.of(Arguments.of(new SimpleConverter(), "Simple"), Arguments.of(new PrefixConverterSuffix(), "Prefix"), Arguments.of(new NoMatch(), "NoMatch"), Arguments.of(new ConverterOnly(), ""), Arguments.of(new ConverterAConverterB(), ""));
    }

    @Test
    void computeConverterName_WithConverterSuffix_returnsTrimmedName() {
        // GIVEN
        FooConverter converter = new FooConverter();
        // WHEN
        String result = layout.computeName(converter);
        // THEN
        // FooConverter -> "Foo"
        assertEquals("Foo", result);
    }

    @Test
    void computeConverterName_WithoutConverterSuffix_returnsFullSimpleName() {
        // GIVEN
        Custom converter = new Custom();
        // WHEN
        String result = layout.computeName(converter);
        // THEN
        // Class name is "Custom", no "Converter" substring, so the whole name is returned.
        assertEquals("Custom", result);
    }

    @ParameterizedTest(name = "computeConverterName({0}) => \"{1}\"")
    @MethodSource("provideComputeConverterNameCases")
    void computeConverterName_VariousScenarios(Converter<Object> converter, String expected) {
        // WHEN
        String actual = layout.computeName(converter);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void computeConverterName_NullReference_throwsNullPointerException() {
        // GIVEN a null converter
        Converter<Object> nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> layout.computeName(nullConverter), "Calling computeConverterName with null should throw NullPointerException");
    }
}