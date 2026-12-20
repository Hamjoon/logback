package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converter_getNext_Test {

    /**
     * Instance under test – a fresh DummyConverter for each test method.
     */
    private DummyConverter converterUnderTest;

    /**
     * A mock that will be used as the “next” element in the linked‑list chain.
     */
    @Mock
    private Converter<String> mockNext;

    /**
     * A minimal concrete implementation of the abstract {@link Converter} used only for testing.
     */
    private static class DummyConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            // Simple deterministic behaviour – not relevant for getNext() tests.
            return "converted:" + event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh converter before each test.
        converterUnderTest = new DummyConverter();
        // Mockito will initialise @Mock fields automatically because of @ExtendWith(MockitoExtension.class)
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required but keeps the pattern consistent.
        converterUnderTest = null;
        mockNext = null;
    }

    @Test
    @DisplayName("getNext() returns null when no next converter has been set")
    void getNextReturnsNullWhenUnset() {
        // Given: a fresh converter with no next set (setup in @BeforeEach)
        // When
        Converter<String> result = converterUnderTest.getNext();
        // Then
        assertNull(result, "Expected getNext() to return null when no next converter is set");
    }

    @Test
    @DisplayName("getNext() returns the converter that was set via setNext()")
    void getNextReturnsSetConverter() {
        // Given: a mock next converter and the subject under test
        converterUnderTest.setNext(mockNext);
        // When
        Converter<String> result = converterUnderTest.getNext();
        // Then
        assertSame(mockNext, result, "getNext() should return the exact instance passed to setNext()");
    }

    @Test
    @DisplayName("Chaining multiple converters preserves the order via successive getNext() calls")
    void chainingMultipleConvertersPreservesOrder() {
        // Given: three converters forming a chain A -> B -> C
        // A
        DummyConverter first = new DummyConverter();
        // B
        Converter<String> second = mock(Converter.class);
        // C
        Converter<String> third = mock(Converter.class);
        // Set A -> B
        first.setNext(second);
        // Because setNext() is final we cannot call it on the mock directly.
        // Instead we stub the behaviour of getNext() for B and C.
        when(second.getNext()).thenReturn(third);
        when(third.getNext()).thenReturn(null);
        // When
        // should be B
        Converter<String> retrievedSecond = first.getNext();
        // should be C
        Converter<String> retrievedThird = retrievedSecond.getNext();
        // Then
        assertSame(second, retrievedSecond, "First.getNext() should return the second converter (B)");
        assertSame(third, retrievedThird, "Second.getNext() should return the third converter (C)");
        assertNull(retrievedThird.getNext(), "Third.getNext() should be null, marking the tail of the chain");
    }
}