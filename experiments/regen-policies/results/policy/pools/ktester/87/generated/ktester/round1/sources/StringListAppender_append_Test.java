package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringListAppender_append_Test {

    /**
     * The appender under test
     */
    private StringListAppender<String> appender;

    /**
     * Mocked layout used by the appender
     */
    @Mock
    private Layout<String> layoutMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked layout.
        appender = new StringListAppender<>();
        appender.setLayout(layoutMock);
        // Starting the appender mimics the normal lifecycle; it does not affect the
        // behaviour of the `append` method we are testing.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender and release any internal state.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #append_normalOperation(Object, String)}.
     *
     * @return a stream of {@link Arguments} containing event objects and the
     *         corresponding layout result.
     */
    private static Stream<Arguments> provideAppendNormalCases() {
        Object arbitraryObject = new Object();
        return Stream.of(// 1. ordinary string event
        Arguments.of("TestEvent", "formatted TestEvent"), // 2. arbitrary non‑String object
        Arguments.of(arbitraryObject, "formatted Object"), // 3. null event object
        Arguments.of(null, "null formatted"));
    }

    @Test
    void append_shouldAddFormattedStringToList() {
        // given
        String event = "sample event";
        String formatted = "formatted event";
        // stub the layout to return a known string for the given event
        when(layoutMock.doLayout(event)).thenReturn(formatted);
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size(), "The string list should contain exactly one element after a single append.");
        assertEquals(formatted, appender.strList.get(0), "The element stored in the list must be the result of the layout's doLayout call.");
        verify(layoutMock, times(1)).doLayout(event);
    }

    @Test
    void append_multipleCalls_accumulatesAllFormattedStrings() {
        // given
        String event1 = "e1";
        String event2 = "e2";
        when(layoutMock.doLayout(event1)).thenReturn("f1");
        when(layoutMock.doLayout(event2)).thenReturn("f2");
        // when
        appender.append(event1);
        appender.append(event2);
        // then
        assertEquals(2, appender.strList.size(), "The list should contain two entries after two append calls.");
        assertEquals("f1", appender.strList.get(0));
        assertEquals("f2", appender.strList.get(1));
        verify(layoutMock, times(1)).doLayout(event1);
        verify(layoutMock, times(1)).doLayout(event2);
    }

    /**
     * Verifies that a formatted string returned by the layout is added to
     * {@code strList} for a variety of event objects, including {@code null}.
     *
     * @param eventObject   the event passed to {@code append}
     * @param formatted     the string the mocked layout should return
     */
    @ParameterizedTest(name = "{index}: append({0}) → \"{1}\"")
    @MethodSource("provideAppendNormalCases")
    void append_normalOperation(Object eventObject, String formatted) {
        // --- arrange -------------------------------------------------------
        // Use a fresh appender with a generic type matching the eventObject.
        @SuppressWarnings("unchecked")
        StringListAppender<Object> localAppender = new StringListAppender<>();
        @SuppressWarnings("unchecked")
        Layout<Object> layoutMockObj = mock(Layout.class);
        when(layoutMockObj.doLayout(eventObject)).thenReturn(formatted);
        localAppender.setLayout(layoutMockObj);
        localAppender.start();
        // --- act -----------------------------------------------------------
        localAppender.append(eventObject);
        // --- assert --------------------------------------------------------
        assertEquals(1, localAppender.strList.size(), "Exactly one formatted string should be stored.");
        assertEquals(formatted, localAppender.strList.get(0), "The stored string must be the layout's output.");
        verify(layoutMockObj, times(1)).doLayout(eventObject);
    }

    @Test
    void append_whenLayoutIsNull_thenThrowsNullPointerException() {
        // Arrange: explicitly remove the layout.
        appender.setLayout(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> appender.append("anyEvent"), "Calling append when layout is null must throw NullPointerException.");
    }

    @Test
    void append_whenLayoutThrowsIllegalStateException_propagates() {
        // Arrange
        String event = "eventCausingError";
        when(layoutMock.doLayout(event)).thenThrow(new IllegalStateException("layout error"));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.append(event), "The IllegalStateException from the layout should propagate unchanged.");
        assertEquals("layout error", ex.getMessage(), "Exception message should be preserved.");
    }
}
