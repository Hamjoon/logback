package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_setFileHeader_Test {

    /**
     * Instance of the class under test.
     */
    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder before each test to avoid state leakage.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC and makes the intent clear.
        encoder = null;
    }

    @Test
    @DisplayName("setFileHeader should store the provided header and be retrievable via getFileHeader")
    void testSetFileHeaderStoresHeader() {
        // given
        String expectedHeader = "MyCustomHeader" + System.lineSeparator();
        // when
        encoder.setFileHeader(expectedHeader);
        // then
        assertEquals(expectedHeader, encoder.getFileHeader(), "The file header returned by getFileHeader() should match the value set via setFileHeader()");
    }

    @Test
    @DisplayName("setFileHeader should accept null values without throwing")
    void testSetFileHeaderAcceptsNull() {
        // given
        String expectedHeader = null;
        // when
        encoder.setFileHeader(expectedHeader);
        // then
        assertNull(encoder.getFileHeader(), "When null is passed to setFileHeader, getFileHeader should return null");
    }

    @ParameterizedTest(name = "[{index}] setFileHeader(''{0}'') → getFileHeader() returns same value")
    @ValueSource(strings = { "SimpleHeader", "HeaderWithLineSep\n", "HeaderWithCarriageReturn\r\n", "   LeadingAndTrailingSpaces   ", "Unicode-✓-✗-漢字" })
    @DisplayName("setFileHeader should correctly store various non‑null strings")
    void testSetFileHeaderWithVariousStrings(String inputHeader) {
        // when
        encoder.setFileHeader(inputHeader);
        // then
        assertEquals(inputHeader, encoder.getFileHeader(), "The getter should return exactly the string that was set");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("setFileHeader should correctly handle null and empty strings")
    void testSetFileHeaderWithNullOrEmpty(String inputHeader) {
        // when
        encoder.setFileHeader(inputHeader);
        // then
        assertEquals(inputHeader, encoder.getFileHeader(), "Getter must return the same value (null or empty) that was supplied");
    }

    @Test
    @DisplayName("Multiple calls to setFileHeader should overwrite the previous value")
    void testSetFileHeaderMultipleCalls() {
        // first value
        String firstHeader = "FirstHeader";
        encoder.setFileHeader(firstHeader);
        assertEquals(firstHeader, encoder.getFileHeader(), "First call should store its value");
        // second value
        String secondHeader = "SecondHeader" + System.lineSeparator();
        encoder.setFileHeader(secondHeader);
        assertEquals(secondHeader, encoder.getFileHeader(), "Second call should overwrite the previous header");
    }
}