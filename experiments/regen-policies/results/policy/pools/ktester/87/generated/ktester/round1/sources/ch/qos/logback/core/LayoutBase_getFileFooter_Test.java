package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getFileFooter_Test {

    /**
     * Concrete instance used for testing.
     */
    private LayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of LayoutBase.
        layout = new LayoutBase<Object>() {

            /**
             * The {@code Layout} interface requires a {@code doLayout} method.
             * For the purpose of these tests the implementation can be a stub
             * that simply returns {@code null}.
             */
            @Override
            public String doLayout(Object event) {
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        layout = null;
    }

    static Stream<Arguments> footerProvider() {
        return Stream.of(// empty string
        Arguments.of("", ""), // normal string
        Arguments.of("SimpleFooter", "SimpleFooter"), // explicit null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getFileFooter() returns the value set via setFileFooter()")
    void testGetFileFooterReturnsSetValue() {
        // given
        String expectedFooter = "myFooter";
        layout.setFileFooter(expectedFooter);
        // when
        String actualFooter = layout.getFileFooter();
        // then
        assertEquals(expectedFooter, actualFooter, "The getter should return the same value that was set by the setter.");
    }

    @Test
    @DisplayName("getFileFooter() returns null when no footer has been set")
    void testGetFileFooterWhenNotSetReturnsNull() {
        // given – no footer is set
        // when
        String actualFooter = layout.getFileFooter();
        // then
        assertNull(actualFooter, "The getter should return null if the footer has never been set.");
    }

    @Test
    @DisplayName("getFileFooter() returns null when no footer has been set")
    void testGetFileFooter_DefaultNull() {
        // given – nothing has been set
        // when
        String actual = layout.getFileFooter();
        // then
        assertNull(actual, "A freshly created LayoutBase should return null for fileFooter");
    }

    /**
     * Parameterized test covering empty string, regular non‑empty string and
     * explicit null values. The expected result is exactly the value passed to
     * {@code setFileFooter}.
     */
    @ParameterizedTest(name = "[{index}] setFileFooter({0}) ⇒ getFileFooter() = {1}")
    @MethodSource("footerProvider")
    @DisplayName("getFileFooter() returns the value set via setFileFooter()")
    void testGetFileFooter_VariousValues(String setValue, String expected) {
        // given
        layout.setFileFooter(setValue);
        // when
        String actual = layout.getFileFooter();
        // then
        assertEquals(expected, actual, () -> "Getter should return the same value that was set (" + setValue + ")");
    }

    @Test
    @DisplayName("Setting footer to a non‑null value then to null results in null")
    void testSetFileFooter_ToNull() {
        // given
        layout.setFileFooter("NonNullValue");
        assertNotNull(layout.getFileFooter(), "Pre‑condition: footer should be non‑null");
        // when
        layout.setFileFooter(null);
        // then
        assertNull(layout.getFileFooter(), "After setting footer to null, getter must return null");
    }

    @Test
    @DisplayName("When setFileFooter is called multiple times, the last value wins")
    void testMultipleSetFileFooter() {
        // given
        layout.setFileFooter("FirstFooter");
        assertEquals("FirstFooter", layout.getFileFooter(), "First assignment should be visible");
        // when
        layout.setFileFooter("SecondFooter");
        // then
        assertEquals("SecondFooter", layout.getFileFooter(), "The most recent assignment should overwrite the previous one");
    }

    @Test
    @DisplayName("Setting the footer before start() is not altered by start()")
    void testSetFooter_BeforeStart() {
        // given
        layout.setFileFooter("FooterBeforeStart");
        assertEquals("FooterBeforeStart", layout.getFileFooter(), "Footer should be set before start()");
        // when
        // start() does not modify fileFooter
        layout.start();
        // then
        assertEquals("FooterBeforeStart", layout.getFileFooter(), "Footer must remain unchanged after start()");
    }

    @Test
    @DisplayName("Setting the footer after stop() is retained")
    void testSetFooter_AfterStop() {
        // given
        // ensure we are in a started state
        layout.start();
        // transition to stopped state
        layout.stop();
        // when
        layout.setFileFooter("FooterAfterStop");
        // then
        assertEquals("FooterAfterStop", layout.getFileFooter(), "Footer set after stop() should be returned unchanged");
    }
}