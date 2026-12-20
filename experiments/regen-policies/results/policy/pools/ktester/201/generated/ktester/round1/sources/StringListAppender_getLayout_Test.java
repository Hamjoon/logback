package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_getLayout_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        appender = null;
    }

    @Test
    void getLayout_ShouldReturnNull_WhenLayoutNotSet() {
        // Given: a newly created appender with no layout assigned
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertNull(result, "Layout should be null if it has not been set");
    }

    @Test
    void getLayout_ShouldReturnSameInstance_AsSetViaSetLayout() {
        // Given: a layout mock is set on the appender
        appender.setLayout(mockLayout);
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertSame(mockLayout, result, "getLayout should return the layout that was set");
    }

    @Test
    void getLayout_ShouldReturnNull_AfterClearingLayout() {
        // Given: a layout has been set previously
        appender.setLayout(mockLayout);
        // And: the layout is explicitly cleared
        appender.setLayout(null);
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertNull(result, "Layout should be null after it has been cleared with setLayout(null)");
    }
}
