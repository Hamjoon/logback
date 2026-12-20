import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_computeConverterName_Test {

    private TestHTMLLayoutBase layout;

//     class MultiConverterConverter extends Converter<Object> {

//         @Override
//         public String convert(Object event) {
//             return "";
//         }
    }

    /**
     * Concrete subclass of {@link HTMLLayoutBase} used only for testing.
     */
//     private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

//         @Override
//         protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
//             // No default converters are needed for the tests.
//             return Collections.emptyMap();
//         }

//         @Override
//         public String doLayout(Object event) {
//             // Simple stub implementation – not relevant for these tests.
//             return "";
//         }
    }

    /**
     * Simple {@link Converter} whose class name ends with "Converter".
     */
//     private static class DummyConverter extends Converter<Object> {

//         @Override
//         public String convert(Object event) {
//             return "";
//         }
    }

    /**
     * Simple {@link Converter} whose class name does NOT contain the word "Converter".
     */
//     private static class SimpleClass extends Converter<Object> {

//         @Override
//         public String convert(Object event) {
//             return "";
//         }
    }

    /**
     * {@link Converter} whose class name is exactly "Converter".
     */
    private static class Converter extends ch.qos.logback.core.pattern.Converter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

//     class MultiConverterConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Used only for the first test case – not directly referenced elsewhere.
     */
    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayoutBase();
    }

//     @Test
//     void computeConverterName_returnsPrefixWhenConverterSuffixPresent() {
//         // GIVEN: class name = "DummyConverter"
//         DummyConverter converter = new DummyConverter();
//         // WHEN
//         String result = layout.computeConverterName(converter);
//         // THEN
//         assertEquals("Dummy", result, "The method should strip the trailing \"Converter\" part of the class name.");
//     }

//     @Test
//     void computeConverterName_returnsWholeNameWhenNoConverterSuffix() {
//         // GIVEN: class name = "SimpleClass"
//         SimpleClass converter = new SimpleClass();
//         // WHEN
//         String result = layout.computeConverterName(converter);
//         // THEN
//         assertEquals("SimpleClass", result, "When the class name does not contain \"Converter\", the full name should be returned.");
//     }

//     @Test
//     void computeConverterName_returnsEmptyStringWhenClassNameIsExactlyConverter() {
//         // GIVEN: class name = "Converter"
//         Converter converter = new Converter();
//         // WHEN
//         String result = layout.computeConverterName(converter);
//         // THEN
//         assertEquals("", result, "If the class name is exactly \"Converter\", the substring before the word is empty.");
//     }

//     @Test
//     void computeConverterName_usesFirstOccurrenceOfConverter() {
//         // GIVEN: class name = "MultiConverterConverter"
//         class MultiConverterConverter extends Converter<Object> {
// 
//             @Override
//             public String convert(Object event) {
//                 return "";
//             }
//         }
//         MultiConverterConverter converter = new MultiConverterConverter();
//         // WHEN
//         String result = layout.computeConverterName(converter);
//         // THEN
//         // indexOf returns the first "Converter" (starting at position 5), so we expect "Multi"
//         assertEquals("Multi", result, "Only the part before the first occurrence of \"Converter\" should be returned.");
//     }

//     @Test
//     void computeConverterName_nullArgument_throwsNullPointerException() {
//         // GIVEN
//         Converter<Object> nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> layout.computeConverterName(nullConverter), "Passing a null Converter should result in a NullPointerException because the method dereferences the argument.");
//     }
}