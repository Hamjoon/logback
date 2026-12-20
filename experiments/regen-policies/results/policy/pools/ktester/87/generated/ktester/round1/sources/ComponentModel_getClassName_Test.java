package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_getClassName_Test {

    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference.
        componentModel = null;
    }

    private static Stream<Arguments> stringValueProvider() {
        return Stream.of(Arguments.of("Empty string should be returned unchanged", "", ""), Arguments.of("Whitespace‑only string should be returned unchanged", "   ", "   "), Arguments.of("Special characters should be preserved", "com.example.Component$Inner", "com.example.Component$Inner"), Arguments.of("Unicode characters (Chinese) should be preserved", "组件模型", "组件模型"), Arguments.of("Newline characters should be preserved", "Line1\nLine2", "Line1\nLine2"), Arguments.of("Leading and trailing spaces should not be trimmed", "  trim  ", "  trim  "), Arguments.of("Repeated identical values keep the same value", "Same", "Same"));
    }

    @Test
    void getClassName_returnsNullWhenNotSet() {
        // given – componentModel is freshly created (className not set)
        // when
        String result = componentModel.getClassName();
        // then
        assertNull(result, "Expected className to be null when not set");
    }

    @Test
    void getClassName_returnsValueAfterSet() {
        // given
        String expected = "com.example.MyComponent";
        componentModel.setClassName(expected);
        // when
        String actual = componentModel.getClassName();
        // then
        assertEquals(expected, actual, "Getter should return the value set via setClassName");
    }

    @Test
    void getClassName_reflectsLatestSetValue() {
        // given
        componentModel.setClassName("first.Value");
        componentModel.setClassName("second.Value");
        // when
        String actual = componentModel.getClassName();
        // then
        assertEquals("second.Value", actual, "Getter should reflect the most recent value assigned to className");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringValueProvider")
    void getClassName_variousStringValues(String description, String valueToSet, String expected) {
        // given
        componentModel.setClassName(valueToSet);
        // when
        String actual = componentModel.getClassName();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getClassName_becomesNullAfterSettingNull() {
        // given – set a non‑null value first
        componentModel.setClassName("NonNull");
        // when – set to null
        componentModel.setClassName(null);
        // then
        assertNull(componentModel.getClassName(), "After calling setClassName(null) the getter should return null");
    }

    @Test
    void getClassName_independentInstancesDoNotLeakState() {
        ComponentModel first = new ComponentModel();
        ComponentModel second = new ComponentModel();
        first.setClassName("FirstInstance");
        second.setClassName("SecondInstance");
        assertEquals("FirstInstance", first.getClassName(), "First instance should return its own value");
        assertEquals("SecondInstance", second.getClassName(), "Second instance should return its own value");
    }

    @Test
    void getClassName_returnsExactSameStringInstance() {
        // given – create a distinct String object
        String original = new String("ReferenceEquality");
        componentModel.setClassName(original);
        // when
        String returned = componentModel.getClassName();
        // then – the reference must be identical
        assertSame(original, returned, "The getter should return the exact same String instance that was set");
    }

    @Test
    void getClassName_handlesVeryLongString() {
        // given – build a 10,000‑character string (e.g., repeated 'a')
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        componentModel.setClassName(longString);
        // when
        String result = componentModel.getClassName();
        // then
        assertEquals(10_000, result.length(), "Returned string should have the same length as the one set");
        assertEquals(longString, result, "Returned string should be exactly the same as the one set");
    }
}