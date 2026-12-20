package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.DynamicConverter;

class HTMLLayoutBase_getTitle_Test {

    private HTMLLayoutBase<Object> layout;

    /**
     * Minimal concrete implementation of the abstract {@link HTMLLayoutBase}
     * required for testing the non‑abstract methods.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // For the purpose of these tests an empty map is sufficient.
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // Simple stub implementation – the layout's rendering is not exercised in these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        layout = new TestHTMLLayoutBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        layout = null;
    }

    private static Stream<Arguments> titleProvider() {
        return Stream.of(Arguments.of("My Application Log"), Arguments.of(""), Arguments.of("   "), // cast required for var‑args method
        Arguments.of((String) null));
    }

    @Test
    void defaultTitleShouldBeLogbackLogMessages() {
        // given – a freshly created layout (handled in @BeforeEach)
        // when
        String title = layout.getTitle();
        // then
        assertEquals("Logback Log Messages", title, "The default title should be 'Logback Log Messages'");
    }

    @Test
    void setTitleShouldChangeReturnedValue() {
        // given
        String newTitle = "My Custom Title";
        // when
        layout.setTitle(newTitle);
        String title = layout.getTitle();
        // then
        assertEquals(newTitle, title, "After calling setTitle the getter should return the new value");
    }

    @Test
    void nullTitleShouldBeReturnedAsNull() {
        // given
        layout.setTitle(null);
        // when
        String title = layout.getTitle();
        // then
        assertNull(title, "Setting a null title should be reflected by getTitle()");
    }

    @Test
    void emptyTitleShouldBeReturnedAsEmptyString() {
        // given
        layout.setTitle("");
        // when
        String title = layout.getTitle();
        // then
        assertEquals("", title, "An empty string set as title must be returned unchanged");
    }

    @Test
    void whitespaceTitleShouldBeReturnedAsIs() {
        // given
        // three spaces
        String whitespace = "   ";
        layout.setTitle(whitespace);
        // when
        String title = layout.getTitle();
        // then
        assertEquals(whitespace, title, "A title consisting only of whitespace must be returned unchanged");
    }

    @Test
    void longTitleShouldBeReturnedUntruncated() {
        // given – a very long title (several hundred characters)
        StringBuilder sb = new StringBuilder();
        sb.append("L");
        for (int i = 0; i < 2000; i++) {
            sb.append('o');
        }
        sb.append("ng Title");
        String longTitle = sb.toString();
        layout.setTitle(longTitle);
        // when
        String title = layout.getTitle();
        // then
        assertEquals(longTitle, title, "The long title must be returned exactly as set, without truncation");
    }

    @Test
    void titleRemainsAfterStart() {
        // given
        String beforeStart = "Before start";
        layout.setTitle(beforeStart);
        // when
        // lifecycle start – should not touch the title
        layout.start();
        String title = layout.getTitle();
        // then
        assertEquals(beforeStart, title, "Calling start() must not modify the previously set title");
    }

    @Test
    void titleUnaffectedByPatternChange() {
        // given
        String expectedTitle = "Pattern‑Independent Title";
        layout.setTitle(expectedTitle);
        // when
        // change conversion pattern
        layout.setPattern("%msg");
        String title = layout.getTitle();
        // then
        assertEquals(expectedTitle, title, "Changing the conversion pattern must not affect the title");
    }

    @ParameterizedTest(name = "[{index}] setTitle({0}) → getTitle() = {0}")
    @MethodSource("titleProvider")
    void setTitleShouldReturnExactValue(String input) {
        // given
        layout.setTitle(input);
        // when
        String title = layout.getTitle();
        // then
        assertEquals(input, title, "The getter must return exactly the value passed to setTitle()");
    }
}
