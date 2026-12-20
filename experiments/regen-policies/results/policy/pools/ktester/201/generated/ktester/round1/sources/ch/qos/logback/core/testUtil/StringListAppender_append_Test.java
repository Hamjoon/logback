package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_append_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> layoutMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and inject the mocked layout
        appender = new StringListAppender<>();
        appender.setLayout(layoutMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal list to avoid cross‑test contamination
        if (appender.strList != null) {
            appender.strList.clear();
        }
    }

    @Test
    void append_ShouldAddFormattedStringToList() {
        // given
        String event = "sample-event";
        String formatted = "formatted-event";
        when(layoutMock.doLayout(event)).thenReturn(formatted);
        // precondition check
        assertTrue(appender.strList.isEmpty(), "List should be empty before append");
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size(), "List should contain exactly one element after append");
        assertEquals(formatted, appender.strList.get(0), "The stored string should be the result of layout.doLayout");
        verify(layoutMock, times(1)).doLayout(event);
    }

    @Test
    void append_MultipleCalls_ShouldAccumulateResultsInOrder() {
        // given
        String event1 = "event1";
        String event2 = "event2";
        when(layoutMock.doLayout(event1)).thenReturn("out1");
        when(layoutMock.doLayout(event2)).thenReturn("out2");
        // when
        appender.append(event1);
        appender.append(event2);
        // then
        assertEquals(2, appender.strList.size(), "List should contain two elements after two appends");
        assertEquals("out1", appender.strList.get(0), "First element should correspond to first event");
        assertEquals("out2", appender.strList.get(1), "Second element should correspond to second event");
        verify(layoutMock, times(1)).doLayout(event1);
        verify(layoutMock, times(1)).doLayout(event2);
    }

    @Test
    @DisplayName("Normal operation – layout returns a non‑empty string")
    void append_LayoutReturnsNonEmptyString() {
        // given
        String event = "TestEvent";
        when(layoutMock.doLayout(event)).thenReturn("formatted:" + event);
        // when
        appender.append(event);
        // then
        assertEquals(List.of("formatted:TestEvent"), appender.strList, "strList should contain the formatted string");
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Normal operation – layout returns an empty string")
    void append_LayoutReturnsEmptyString() {
        // given
        String event = "AnyEvent";
        when(layoutMock.doLayout(event)).thenReturn("");
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size());
        assertEquals("", appender.strList.get(0), "Empty string must be stored");
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Layout returns null")
    void append_LayoutReturnsNull() {
        // given
        String event = "NullResultEvent";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size());
        assertNull(appender.strList.get(0), "The list should contain a null element");
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Null layout – NPE is thrown")
    void append_NullLayoutThrowsNPE() {
        // given
        appender.setLayout(null);
        String event = "AnyEvent";
        // when / then
        assertThrows(NullPointerException.class, () -> appender.append(event), "Calling append with a null layout must throw NPE");
    }

    @Test
    @DisplayName("Multiple consecutive appends with formatted strings")
    void append_MultipleConsecutiveAppends() {
        // given
        when(layoutMock.doLayout("First")).thenReturn("formatted:First");
        when(layoutMock.doLayout("Second")).thenReturn("formatted:Second");
        // when
        appender.append("First");
        appender.append("Second");
        // then
        assertEquals(List.of("formatted:First", "formatted:Second"), appender.strList);
        verify(layoutMock).doLayout("First");
        verify(layoutMock).doLayout("Second");
    }

    @Test
    @DisplayName("Appending a null event object")
    void append_NullEventObject() {
        // given
        when(layoutMock.doLayout(isNull())).thenReturn("formatted:null");
        // when
        appender.append(null);
        // then
        assertEquals(1, appender.strList.size());
        assertEquals("formatted:null", appender.strList.get(0));
        verify(layoutMock).doLayout(isNull());
    }

    @Test
    @DisplayName("Layout throws RuntimeException")
    void append_LayoutThrowsRuntimeException() {
        // given
        String event = "AnyEvent";
        when(layoutMock.doLayout(event)).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event));
        assertEquals("boom", ex.getMessage());
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Layout returns whitespace string")
    void append_LayoutReturnsWhitespace() {
        // given
        String event = "EventWithSpaces";
        when(layoutMock.doLayout(event)).thenReturn("   ");
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size());
        assertEquals("   ", appender.strList.get(0));
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Appending when strList already contains elements")
    void append_WithPrepopulatedStrList() {
        // given
        appender.strList.add("old1");
        appender.strList.add("old2");
        when(layoutMock.doLayout("NewEvent")).thenReturn("formatted:NewEvent");
        // when
        appender.append("NewEvent");
        // then
        assertEquals(List.of("old1", "old2", "formatted:NewEvent"), appender.strList);
        verify(layoutMock).doLayout("NewEvent");
    }

    @Test
    @DisplayName("Appending event of a different generic type (Integer)")
    void append_IntegerGenericType() {
        // Arrange a separate appender for Integer events
        Layout<Integer> intLayoutMock = mock(Layout.class);
        StringListAppender<Integer> intAppender = new StringListAppender<>();
        intAppender.setLayout(intLayoutMock);
        when(intLayoutMock.doLayout(123)).thenReturn("int:123");
        // Act
        intAppender.append(123);
        // Assert
        assertEquals(1, intAppender.strList.size());
        assertEquals("int:123", intAppender.strList.get(0));
        verify(intLayoutMock).doLayout(123);
    }

    @Test
    @DisplayName("Appending a very large string result")
    void append_VeryLargeString() {
        // given
        String event = "LargeEvent";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('L');
        }
        String largeString = sb.toString();
        when(layoutMock.doLayout(event)).thenReturn(largeString);
        // when
        appender.append(event);
        // then
        assertEquals(1, appender.strList.size());
        assertEquals(10_000, appender.strList.get(0).length());
        assertEquals(largeString, appender.strList.get(0));
        verify(layoutMock).doLayout(event);
    }

    @Test
    @DisplayName("Append after start() and stop() lifecycle calls")
    void append_AfterStartAndStop() {
        // given
        // lifecycle start (no effect on append)
        appender.start();
        // lifecycle stop (no effect on append)
        appender.stop();
        when(layoutMock.doLayout("LifecycleEvent")).thenReturn("formatted:LifecycleEvent");
        // when
        appender.append("LifecycleEvent");
        // then
        assertEquals(1, appender.strList.size());
        assertEquals("formatted:LifecycleEvent", appender.strList.get(0));
        verify(layoutMock).doLayout("LifecycleEvent");
    }

    @Test
    @DisplayName("Null strList – NPE is thrown")
    void append_NullStrListThrowsNPE() {
        // given
        appender.strList = null;
        when(layoutMock.doLayout("AnyEvent")).thenReturn("ignored");
        // when / then
        assertThrows(NullPointerException.class, () -> appender.append("AnyEvent"), "Appending when strList is null must throw NPE");
    }

    @Test
    @DisplayName("Unmodifiable strList – UnsupportedOperationException is thrown")
    void append_UnmodifiableStrListThrowsUOE() {
        // given
        appender.strList = Collections.unmodifiableList(new ArrayList<>());
        when(layoutMock.doLayout("AnyEvent")).thenReturn("ignored");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> appender.append("AnyEvent"), "Appending to an unmodifiable list must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Layout throws NullPointerException on null event")
    void append_LayoutThrowsNPEOnNullEvent() {
        // given
        when(layoutMock.doLayout(isNull())).thenThrow(new NullPointerException("layout NPE"));
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.append(null));
        assertEquals("layout NPE", ex.getMessage());
        verify(layoutMock).doLayout(isNull());
    }
}
