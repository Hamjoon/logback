package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_setLayout_Test {

    /**
     * Instance under test
     */
    private StringListAppender<String> appender;

    /**
     * Mocked layout that will be injected
     */
    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies a stream of layouts: a mock instance and {@code null}.
     */
    private static Stream<Layout<String>> layoutProvider() {
        Layout<String> mock = mock(Layout.class);
        return Stream.of(mock, null);
    }

    @Test
    void setLayout_assignsGivenLayout() {
        // GIVEN – a fresh appender and a mocked layout (already injected by Mockito)
        // WHEN – the layout is set
        appender.setLayout(mockLayout);
        // THEN – the appender should return the same layout via the public getter
        assertSame(mockLayout, appender.getLayout(), "The layout returned by getLayout() should be the same instance that was set");
    }

    @Test
    void setLayout_allowsNullLayout() {
        // GIVEN – a fresh appender with a previously set layout
        appender.setLayout(mockLayout);
        assertNotNull(appender.getLayout(), "Pre‑condition: layout should be non‑null before resetting to null");
        // WHEN – the layout is set to null
        appender.setLayout(null);
        // THEN – the getter should now return null
        assertNull(appender.getLayout(), "Setting a null layout should result in getLayout() returning null");
    }

    @Test
    void setLayout_doesNotAlterStringList() {
        // GIVEN – an appender with some pre‑existing strings in its list
        appender.strList.add("first");
        appender.strList.add("second");
        assertEquals(2, appender.strList.size(), "Pre‑condition: list should contain two elements");
        // WHEN – we set a new layout
        appender.setLayout(mockLayout);
        // THEN – the internal string list must remain unchanged
        assertEquals(2, appender.strList.size(), "Setting the layout must not modify the internal string list");
        assertEquals("first", appender.strList.get(0));
        assertEquals("second", appender.strList.get(1));
    }

    @Test
    void setLayout_replacesExistingLayout() {
        // GIVEN – two distinct mock layouts
        Layout<String> firstLayout = mock(Layout.class);
        Layout<String> secondLayout = mock(Layout.class);
        // WHEN – set the first layout, then replace it with the second
        appender.setLayout(firstLayout);
        appender.setLayout(secondLayout);
        // THEN – the getter must return the most recently set layout
        assertSame(secondLayout, appender.getLayout(), "After replacing, getLayout() should return the second layout instance");
    }

    @Test
    void setLayout_idempotentWhenSameInstance() {
        // GIVEN – a single mock layout
        Layout<String> layout = mock(Layout.class);
        // WHEN – set the same layout twice
        appender.setLayout(layout);
        appender.setLayout(layout);
        // THEN – the getter still returns that layout and no exception is thrown
        assertSame(layout, appender.getLayout(), "Repeatedly setting the same layout should leave the internal reference unchanged");
    }

    @Test
    void setLayout_afterStart_keepsAppenderStarted() {
        // GIVEN – start the appender first
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // WHEN – set a layout after start
        appender.setLayout(mockLayout);
        // THEN – layout is set and the appender remains started
        assertSame(mockLayout, appender.getLayout(), "Layout should be set correctly after start");
        assertTrue(appender.isStarted(), "Calling setLayout after start must not change the started state");
    }

    @Test
    void setLayout_afterStop_allowsNullLayout() {
        // GIVEN – stop the appender (it may be started or not; stop is safe either way)
        // safe even if not started
        appender.stop();
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be stopped");
        // WHEN – set a null layout after stop
        appender.setLayout(null);
        // THEN – getter returns null and no exception is thrown
        assertNull(appender.getLayout(), "Setting null layout after stop should result in a null layout reference");
    }

    @Test
    void setLayout_acceptsRawLayoutReference() {
        // GIVEN – a mock layout but referenced as a raw type
        @SuppressWarnings("unchecked")
        Layout // raw type, unchecked cast
        rawLayout = mock(Layout.class);
        // WHEN – set the raw layout (the method signature expects Layout<String>)
        // The unchecked cast is safe for the test because we only verify identity.
        appender.setLayout((Layout<String>) rawLayout);
        // THEN – the same instance is returned by the generic getter
        assertSame(rawLayout, appender.getLayout(), "The raw Layout instance should be stored and returned unchanged");
    }

    @ParameterizedTest(name = "{index} => layout={0}")
    @MethodSource("layoutProvider")
    void setLayout_parameterized(Layout<String> layout) {
        // WHEN – set the supplied layout (may be null)
        appender.setLayout(layout);
        // THEN – getter must return exactly what was supplied
        assertSame(layout, appender.getLayout(), "Getter should return the layout instance that was set (including null)");
    }
}
