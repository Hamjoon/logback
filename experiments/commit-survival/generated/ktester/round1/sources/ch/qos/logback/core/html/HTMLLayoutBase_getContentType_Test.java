package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.function.Consumer;
import org.junit.jupiter.params.provider.Arguments;

class HTMLLayoutBase_getContentType_Test {

    private HTMLLayoutBase<Object> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract HTMLLayoutBase.
        layout = new HTMLLayoutBase<Object>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The default converter map is not relevant for this test.
                return new HashMap<>();
            }

            @Override
            public String doLayout(Object event) {
                // Layout logic is irrelevant for the getContentType tests.
                return "";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference.
        layout = null;
    }

    private static Stream<Arguments> group1Provider() {
        return Stream.of(// 1. Fresh instance – no modifications.
        Arguments.of("Default instance", (Consumer<HTMLLayoutBase<Object>>) l -> {
        }), // 2. After setting a custom conversion pattern.
        Arguments.of("After setPattern(\"%msg\")", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.setPattern("%msg");
        }), // 3. After setting a custom title.
        Arguments.of("After setTitle(\"My Title\")", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.setTitle("My Title");
        }), // 4. After assigning a CssBuilder instance.
        Arguments.of("After setCssBuilder(mock)", (Consumer<HTMLLayoutBase<Object>>) l -> {
            CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);
            l.setCssBuilder(mockBuilder);
        }), // 5. After invoking start().
        Arguments.of("After start()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.start();
        }), // 6. After manually incrementing the protected counter field.
        Arguments.of("After incrementing counter", (Consumer<HTMLLayoutBase<Object>>) l -> {
            try {
                Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
                counterField.setAccessible(true);
                long current = (Long) counterField.get(l);
                counterField.set(l, current + 42L);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }));
    }

    private static Stream<Arguments> group2Provider() {
        return Stream.of(// setPattern(null)
        Arguments.of("setPattern(null)", (Consumer<HTMLLayoutBase<Object>>) l -> l.setPattern(null)), // setPattern("")
        Arguments.of("setPattern(\"\")", (Consumer<HTMLLayoutBase<Object>>) l -> l.setPattern("")), // setTitle(null)
        Arguments.of("setTitle(null)", (Consumer<HTMLLayoutBase<Object>>) l -> l.setTitle(null)), // setTitle("")
        Arguments.of("setTitle(\"\")", (Consumer<HTMLLayoutBase<Object>>) l -> l.setTitle("")), // setCssBuilder(null)
        Arguments.of("setCssBuilder(null)", (Consumer<HTMLLayoutBase<Object>>) l -> l.setCssBuilder(null)), // setCssBuilder(non‑null)
        Arguments.of("setCssBuilder(new CssBuilder())", (Consumer<HTMLLayoutBase<Object>>) l -> {
            CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);
            l.setCssBuilder(mockBuilder);
        }), // getFileHeader()
        Arguments.of("invoke getFileHeader()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.setPattern("%msg");
            l.getFileHeader();
        }), // getFileFooter()
        Arguments.of("invoke getFileFooter()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.getFileFooter();
        }), // getPresentationHeader()
        Arguments.of("invoke getPresentationHeader()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.getPresentationHeader();
        }), // getPresentationFooter()
        Arguments.of("invoke getPresentationFooter()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.getPresentationFooter();
        }), // getEffectiveConverterMap()
        Arguments.of("invoke getEffectiveConverterMap()", (Consumer<HTMLLayoutBase<Object>>) l -> {
            l.getEffectiveConverterMap();
        }), // Two successive calls – reference equality
        Arguments.of("two successive calls (reference equality)", (Consumer<HTMLLayoutBase<Object>>) l -> {
            String first = l.getContentType();
            String second = l.getContentType();
            assertSame(first, second, "Two successive calls must return the same String instance.");
        }), // Non‑null after multiple start() invocations
        Arguments.of("multiple start() calls (non‑null)", (Consumer<HTMLLayoutBase<Object>>) l -> {
            for (int i = 0; i < 3; i++) {
                l.start();
            }
            assertNotNull(l.getContentType(), "Content type must never be null after multiple start() calls.");
        }), // start() called 5 times
        Arguments.of("start() called 5 times", (Consumer<HTMLLayoutBase<Object>>) l -> {
            for (int i = 0; i < 5; i++) {
                l.start();
            }
        }));
    }

    @Test
    void getContentType_returnsTextHtml() {
        // When
        String contentType = layout.getContentType();
        // Then
        assertEquals("text/html", contentType, "Content type should be \"text/html\"");
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic configuration changes
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("group1Provider")
    void getContentType_variousConfigurations(String description, Consumer<HTMLLayoutBase<Object>> configurator) {
        // Apply the configuration for the current test case.
        configurator.accept(layout);
        // Exercise the method under test.
        String contentType = layout.getContentType();
        // Verify the contract – always the constant "text/html".
        assertEquals("text/html", contentType, "Content type should always be \"text/html\" regardless of configuration.");
    }

    /* -------------------------------------------------------------
     *  Group 2 – edge and interaction cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("group2Provider")
    void getContentType_edgeAndInteractionCases(String description, Consumer<HTMLLayoutBase<Object>> configurator) {
        // Apply the configuration for the current test case.
        configurator.accept(layout);
        // Exercise the method under test.
        String contentType = layout.getContentType();
        // Verify the constant value.
        assertEquals("text/html", contentType, "Content type must remain \"text/html\" after: " + description);
    }

    /* -------------------------------------------------------------
     *  Additional explicit test for reference equality (stand‑alone)
     * ------------------------------------------------------------- */
    @Test
    void getContentType_twoCallsReturnSameInstance() {
        String first = layout.getContentType();
        String second = layout.getContentType();
        assertSame(first, second, "Two successive calls should return the same String instance.");
    }
}
