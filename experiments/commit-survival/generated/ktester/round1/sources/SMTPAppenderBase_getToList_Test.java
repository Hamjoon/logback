package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getToList_Test {

    /**
     * Concrete test implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for the purpose of these tests
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a mock that records the pattern it was created with.
            @SuppressWarnings("unchecked")
            PatternLayoutBase<String> mockLayout = mock(PatternLayoutBase.class);
            when(mockLayout.getPattern()).thenReturn(toPattern);
            return mockLayout;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Subject layout is irrelevant for the current tests.
            @SuppressWarnings("unchecked")
            Layout<String> mockLayout = mock(Layout.class);
            return mockLayout;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for the purpose of these tests
        }
    }

    @Test
    void getToList_ShouldReturnEmptyList_WhenNoToAddressesAdded() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        // Act
        List<PatternLayoutBase<String>> toList = appender.getToList();
        // Assert
        assertNotNull(toList, "The returned list must not be null");
        assertTrue(toList.isEmpty(), "The list should be empty when no 'to' addresses have been added");
    }

    @Test
    void getToList_ShouldContainPatternLayoutCreatedByAddTo() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        String address = "user@example.com";
        // Act
        appender.addTo(address);
        List<PatternLayoutBase<String>> toList = appender.getToList();
        // Assert
        assertEquals(1, toList.size(), "The list should contain exactly one element after a single addTo call");
        PatternLayoutBase<String> layout = toList.get(0);
        assertNotNull(layout, "The stored PatternLayoutBase must not be null");
        // Verify that the mock was created with the expected pattern.
        assertEquals(address, layout.getPattern(), "The PatternLayoutBase should have been created with the address supplied to addTo");
    }

    @Test
    void getToList_ShouldReturnSameReference_OnConsecutiveCalls() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        // Act
        List<PatternLayoutBase<String>> firstCall = appender.getToList();
        List<PatternLayoutBase<String>> secondCall = appender.getToList();
        // Assert
        assertSame(firstCall, secondCall, "Two consecutive calls to getToList() must return the same List instance (reference equality)");
    }

    @Test
    void getToList_ShouldPreserveInsertionOrder_ForMultipleAddToCalls() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        String[] addresses = { "a@example.com", "b@example.com", "c@example.com" };
        // Act
        for (String addr : addresses) {
            appender.addTo(addr);
        }
        List<PatternLayoutBase<String>> toList = appender.getToList();
        // Assert
        assertEquals(addresses.length, toList.size(), "List size must match the number of addTo invocations");
        for (int i = 0; i < addresses.length; i++) {
            assertEquals(addresses[i], toList.get(i).getPattern(), "Pattern at index " + i + " must equal the address added at that position");
        }
    }

    @Test
    void getToList_ShouldExposeLiveInternalCollection() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        // Obtain the internal list reference.
        List<PatternLayoutBase<String>> externalReference = appender.getToList();
        // Create a mock PatternLayoutBase that would not normally be added via addTo().
        @SuppressWarnings("unchecked")
        PatternLayoutBase<String> extraLayout = mock(PatternLayoutBase.class);
        // Act: modify the list directly.
        externalReference.add(extraLayout);
        // Assert: the appender's internal state reflects the change.
        List<PatternLayoutBase<String>> internalList = appender.getToList();
        assertEquals(1, internalList.size(), "After external addition, internal list size should reflect the change");
        assertSame(extraLayout, internalList.get(0), "The element added via the external reference must be the same instance stored internally");
    }

    @Test
    void addTo_ShouldThrowIllegalArgumentException_WhenPatternIsNull() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> appender.addTo(null), "Calling addTo(null) must throw IllegalArgumentException");
    }

    @Test
    void getToList_ShouldNeverReturnNull_EvenAfterRepeatedCalls() {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        // Act & Assert
        for (int i = 0; i < 20; i++) {
            List<PatternLayoutBase<String>> list = appender.getToList();
            assertNotNull(list, "getToList() must never return null (iteration " + i + ")");
        }
    }
}
