package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class LayoutBase_getFileHeader_Test {

    private TestLayout layout;

    /**
     * Simple concrete implementation of the abstract {@link LayoutBase}.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No real formatting needed for these tests.
            return "";
        }

        @Override
        public String getContentType() {
            // Arbitrary but valid content type.
            return "text/plain";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state affects other tests.
        layout = null;
    }

    /**
     * Provides simple, empty and whitespace header strings.
     */
    private static Stream<Arguments> simpleHeaderProvider() {
        return Stream.of(Arguments.of("Simple Header", "Simple Header", "After calling setFileHeader with a non‑null simple string, getFileHeader should return the same string."), Arguments.of("", "", "Setting the file header to an empty string should be stored and returned as an empty string, not null."), Arguments.of("   ", "   ", "A header consisting only of whitespace characters is a valid value and should be returned unchanged."));
    }

    @Test
    @DisplayName("getFileHeader() returns null when no header has been set")
    void returnsNullWhenHeaderNotSet() {
        // Given – layout is freshly instantiated (setupBeforeEach)
        // When
        String result = layout.getFileHeader();
        // Then
        assertNull(result, "Expected fileHeader to be null when not set");
    }

    @Test
    @DisplayName("getFileHeader() returns the value previously set via setFileHeader")
    void returnsHeaderAfterItIsSet() {
        // Given
        String expectedHeader = "MyFileHeader";
        layout.setFileHeader(expectedHeader);
        // When
        String actualHeader = layout.getFileHeader();
        // Then
        assertEquals(expectedHeader, actualHeader, "getFileHeader() should return the header that was set");
    }

    @Test
    @DisplayName("setFileHeader overwrites a previously set value")
    void overwriteHeaderReturnsLatestValue() {
        // Given – set a first header
        String firstHeader = "First Header";
        layout.setFileHeader(firstHeader);
        // When – set a second header
        String secondHeader = "Second Header";
        layout.setFileHeader(secondHeader);
        // Then – the latest value should be returned
        assertEquals(secondHeader, layout.getFileHeader(), "When setFileHeader is called twice, the second value should overwrite the first");
    }

    @Test
    @DisplayName("getFileHeader() correctly stores and returns a very large header")
    void largeHeaderIsStoredAndReturned() {
        // Given – build a large string (e.g., 10,000 characters)
        int length = 10_000;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('A');
        }
        String largeHeader = sb.toString();
        // When
        layout.setFileHeader(largeHeader);
        String retrieved = layout.getFileHeader();
        // Then
        assertNotNull(retrieved, "Large header should not be null");
        assertEquals(length, retrieved.length(), "Retrieved header should have the same length as the one set");
        assertEquals(largeHeader, retrieved, "Retrieved header should be exactly the same as the one set");
    }
}
