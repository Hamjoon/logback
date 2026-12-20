package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_addTo_Test {

    /**
     * Mocked Logback context that will be injected into the appender.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete test implementation of the abstract appender.
     */
    private TestSMTPAppender appender;

    /**
     * Simple concrete subclass used only for testing {@code addTo}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Captures the pattern string received by {@code makeNewToPatternLayout}.
         */
        String capturedPattern;

        /**
         * The mock layout that will be returned from {@code makeNewToPatternLayout}.
         */
        PatternLayoutBase<Object> mockLayout;

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Record the (already trimmed) pattern for assertions.
            capturedPattern = toPattern;
            // Return a Mockito mock so we can verify interactions.
            mockLayout = mock(PatternLayoutBase.class);
            return mockLayout;
        }

        // The remaining abstract methods are not relevant for the current tests.
        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
        }
    }

    /**
     * Subclass that returns {@code null} from {@code makeNewToPatternLayout}.
     */
    private static class NullLayoutAppender extends TestSMTPAppender {

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // deliberately break the contract
            return null;
        }
    }

    /**
     * Subclass whose layout's {@code start()} throws an {@link IllegalStateException}.
     */
    private static class ThrowingStartAppender extends TestSMTPAppender {

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            PatternLayoutBase<Object> badLayout = mock(PatternLayoutBase.class);
            // Simulate a failure during start()
            doThrow(new IllegalStateException("start failed")).when(badLayout).start();
            return badLayout;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test and inject the mocked context.
        appender = new TestSMTPAppender();
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    @Test
    void addTo_nullArgument_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.addTo(null));
        assertEquals("Null or empty <to> property", ex.getMessage());
    }

    @Test
    void addTo_emptyArgument_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.addTo(""));
        assertEquals("Null or empty <to> property", ex.getMessage());
    }

    @Test
    void addTo_validArgument_addsTrimmedPatternLayout() {
        // GIVEN
        String rawTo = "   alice@example.com   ";
        String expectedTrimmed = "alice@example.com";
        // WHEN
        appender.addTo(rawTo);
        // THEN
        // 1. The pattern passed to makeNewToPatternLayout must be trimmed.
        assertEquals(expectedTrimmed, appender.capturedPattern, "The 'to' pattern should be trimmed before creating the layout");
        // 2. The returned layout must have received the appender's context.
        verify(appender.mockLayout).setContext(mockContext);
        // 3. The layout must have been started.
        verify(appender.mockLayout).start();
        // 4. The layout must be stored in the internal list accessible via getToList().
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull(toList, "getToList() should never return null");
        assertEquals(1, toList.size(), "Exactly one layout should have been added");
        assertSame(appender.mockLayout, toList.get(0), "The stored layout should be the same instance returned by makeNewToPatternLayout");
    }

    @Test
    void addTo_whitespaceOnlyString_addsEmptyPatternLayout() {
        // GIVEN
        String spaces = "   ";
        // WHEN
        appender.addTo(spaces);
        // THEN
        // The trimmed pattern should be an empty string.
        assertEquals("", appender.capturedPattern, "Whitespace‑only input must be trimmed to an empty pattern");
        // Verify interactions with the mock layout.
        verify(appender.mockLayout).setContext(mockContext);
        verify(appender.mockLayout).start();
        // Ensure the layout is stored.
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull(toList, "getToList() must never return null");
        assertEquals(1, toList.size(), "Exactly one layout should have been added");
        assertSame(appender.mockLayout, toList.get(0), "Stored layout must be the same instance returned by makeNewToPatternLayout");
    }

    @Test
    void addTo_validArgument_noSurroundingSpaces() {
        // GIVEN
        String to = "user@example.com";
        // WHEN
        appender.addTo(to);
        // THEN
        assertEquals(to, appender.capturedPattern);
        verify(appender.mockLayout).setContext(mockContext);
        verify(appender.mockLayout).start();
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(1, toList.size());
        assertSame(appender.mockLayout, toList.get(0));
    }

    @Test
    void addTo_multipleSequentialCalls_preservesInsertionOrder() {
        // First call
        appender.addTo("first@example.com");
        PatternLayoutBase<Object> firstLayout = appender.mockLayout;
        String firstPattern = appender.capturedPattern;
        // Reset captured fields for the second call
        appender.capturedPattern = null;
        appender.mockLayout = null;
        // Second call
        appender.addTo("second@example.com");
        PatternLayoutBase<Object> secondLayout = appender.mockLayout;
        String secondPattern = appender.capturedPattern;
        // Verify captured patterns
        assertEquals("first@example.com", firstPattern);
        assertEquals("second@example.com", secondPattern);
        // Verify both layouts are stored in the correct order
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(2, toList.size(), "Two layouts should be present after two addTo calls");
        assertSame(firstLayout, toList.get(0), "First layout should be at index 0");
        assertSame(secondLayout, toList.get(1), "Second layout should be at index 1");
    }

    @Test
    void addTo_veryLongPattern_isHandledGracefully() {
        // Build a very long string (several kilobytes)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longPattern = sb.toString();
        // WHEN – should not throw any exception
        assertDoesNotThrow(() -> appender.addTo(longPattern));
        // THEN – pattern should be stored trimmed (no leading/trailing spaces)
        assertEquals(longPattern, appender.capturedPattern);
        verify(appender.mockLayout).setContext(mockContext);
        verify(appender.mockLayout).start();
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(1, toList.size());
        assertSame(appender.mockLayout, toList.get(0));
    }

    @Test
    void addTo_makeNewToPatternLayoutReturnsNull_throwsNullPointerException() {
        // Use the subclass that returns null.
        NullLayoutAppender nullAppender = new NullLayoutAppender();
        nullAppender.setContext(mockContext);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> nullAppender.addTo("user@example.com"));
        // The exact message is not defined by the implementation; we only assert the type.
        assertNotNull(ex.getMessage());
    }

    @Test
    void addTo_toPatternLayoutListIsNull_throwsNullPointerException() throws Exception {
        // Force the protected field to be null via reflection.
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        listField.set(appender, null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.addTo("user@example.com"));
        assertNotNull(ex.getMessage());
    }

    @Test
    void addTo_layoutStartThrowsException_propagatesIllegalStateException() {
        ThrowingStartAppender badAppender = new ThrowingStartAppender();
        badAppender.setContext(mockContext);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> badAppender.addTo("user@example.com"));
        assertEquals("start failed", ex.getMessage());
    }
}