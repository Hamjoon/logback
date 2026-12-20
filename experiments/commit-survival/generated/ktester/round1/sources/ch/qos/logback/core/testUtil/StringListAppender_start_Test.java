package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringListAppender_start_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the appender before each test
        appender = new StringListAppender<>();
        // Ensure the list has some content so we can verify it gets cleared
        appender.strList.add("pre‑existing");
        // Initialise Mockito annotations (needed for @Mock fields)
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        appender = null;
    }

    private static Stream<Arguments> prePopulatedListProvider() {
        return Stream.of(// layout == null
        Arguments.of(null, false, "null layout"), // layout not started
        Arguments.of(false, false, "layout not started"), // layout started
        Arguments.of(true, true, "layout started"));
    }

    @Test
    void start_clearsListWhenLayoutIsNull() {
        // Given: layout is null (default)
        appender.setLayout(null);
        assertNotNull(appender.strList);
        assertFalse(appender.strList.isEmpty(), "pre‑condition: list should contain data");
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "list must be cleared");
        assertFalse(appender.isStarted(), "appender must not be started when layout is null");
    }

    @Test
    void start_clearsListWhenLayoutNotStarted() {
        // Given: layout exists but is not started
        when(mockLayout.isStarted()).thenReturn(false);
        appender.setLayout(mockLayout);
        assertFalse(appender.isStarted());
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "list must be cleared");
        assertFalse(appender.isStarted(), "appender must not be started when layout is not started");
    }

    @Test
    void start_startsAppenderWhenLayoutStarted() {
        // Given: layout exists and is started
        when(mockLayout.isStarted()).thenReturn(true);
        appender.setLayout(mockLayout);
        assertFalse(appender.isStarted());
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "list must be cleared");
        assertTrue(appender.isStarted(), "appender should be started when layout is started");
    }

    @Test
    void start_clearsListEvenIfAlreadyEmpty() {
        // Given: list is already empty and layout is started
        appender.strList.clear();
        when(mockLayout.isStarted()).thenReturn(true);
        appender.setLayout(mockLayout);
        assertTrue(appender.strList.isEmpty());
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "list should remain empty after start");
        assertTrue(appender.isStarted(), "appender should be started when layout is started");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("prePopulatedListProvider")
    void start_withPrePopulatedList(Boolean layoutStarted, boolean expectedStarted, String description) {
        // Populate the list with several strings
        appender.strList.clear();
        appender.strList.add("one");
        appender.strList.add("two");
        appender.strList.add("three");
        // Configure layout according to the test case
        if (layoutStarted == null) {
            appender.setLayout(null);
        } else {
            when(mockLayout.isStarted()).thenReturn(layoutStarted);
            appender.setLayout(mockLayout);
        }
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "The internal list must be cleared irrespective of layout state.");
        assertEquals(expectedStarted, appender.isStarted(), "Appender started flag does not match expectation for case: " + description);
    }

    @Test
    void start_throws_NullPointerException_whenStrListIsNull() throws Exception {
        // Use reflection to set the public field to null (simulates external tampering)
        Field field = StringListAppender.class.getDeclaredField("strList");
        field.set(appender, null);
        // When / Then
        assertThrows(NullPointerException.class, () -> appender.start(), "Calling start() with a null strList should throw NPE");
    }

    @Test
    void start_propagates_RuntimeException_fromLayoutIsStarted() {
        // Mock layout to throw a RuntimeException when isStarted() is invoked
        when(mockLayout.isStarted()).thenThrow(new RuntimeException("boom"));
        appender.setLayout(mockLayout);
        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.start(), "RuntimeException from layout.isStarted() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void start_propagates_IllegalStateException_whenAlreadyStarted() {
        // First start – layout started so the appender becomes started
        when(mockLayout.isStarted()).thenReturn(true);
        appender.setLayout(mockLayout);
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // Second start – should hit AppenderBase.start() which throws IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.start(), "Calling start() on an already started appender must throw IllegalStateException");
        // The exact message is implementation‑specific; we only verify the type.
    }
}