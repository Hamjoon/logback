package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import org.mockito.Mockito;

class PatternLayoutEncoderBase_getPattern_Test {

    /**
     * Instance under test.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test.
        encoder = new PatternLayoutEncoderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (not strictly necessary but keeps the pattern consistent).
        encoder = null;
    }

    @Test
    @DisplayName("getPattern() returns null when pattern has not been set")
    void getPatternReturnsNullWhenNotSet() {
        // given – encoder is freshly created (setupBeforeEach)
        // when
        String result = encoder.getPattern();
        // then
        assertNull(result, "Pattern should be null before any value is set");
    }

    @Test
    @DisplayName("getPattern() returns the value previously set via setPattern()")
    void getPatternReturnsValueAfterSet() {
        // given
        String expectedPattern = "%msg%n";
        // when
        encoder.setPattern(expectedPattern);
        String actualPattern = encoder.getPattern();
        // then
        assertEquals(expectedPattern, actualPattern, "Pattern returned by getPattern() should match the value set via setPattern()");
    }

    @Test
    @DisplayName("getPattern() returns null after explicitly setting pattern to null")
    void getPatternReturnsNullAfterSettingNull() {
        // given
        encoder.setPattern("somePattern");
        // when
        encoder.setPattern(null);
        String result = encoder.getPattern();
        // then
        assertNull(result, "Pattern should be null after being set to null");
    }

    @Test
    @DisplayName("GetPattern_Default – pattern is null on a fresh instance")
    void GetPattern_Default() {
        // No pattern set; expect null.
        assertNull(encoder.getPattern(), "When a new PatternLayoutEncoderBase instance is created and no pattern has been set, getPattern() should return null.");
    }

    @Test
    @DisplayName("GetPattern_AfterSet – returns the exact string that was set")
    void GetPattern_AfterSet() {
        String expected = "abc123";
        encoder.setPattern(expected);
        assertEquals(expected, encoder.getPattern(), "After invoking setPattern(\"abc123\") on the encoder, getPattern() must return the exact string that was set.");
    }

    @Test
    @DisplayName("GetPattern_EmptyString – returns empty string when set to \"\"")
    void GetPattern_EmptyString() {
        encoder.setPattern("");
        assertEquals("", encoder.getPattern(), "If setPattern(\"\") is called, getPattern() should return an empty string (not null).");
    }

    @Test
    @DisplayName("GetPattern_NullAfterNonNull – returns null after resetting to null")
    void GetPattern_NullAfterNonNull() {
        encoder.setPattern("temp");
        encoder.setPattern(null);
        assertNull(encoder.getPattern(), "When a non‑null pattern is set first (e.g., setPattern(\"temp\")) and later setPattern(null) is called, getPattern() must return null.");
    }

    @Test
    @DisplayName("GetPattern_Whitespace – returns the exact whitespace string")
    void GetPattern_Whitespace() {
        String spaces = "   ";
        encoder.setPattern(spaces);
        assertEquals(spaces, encoder.getPattern(), "When setPattern(\"   \") is called with a string consisting solely of spaces, getPattern() must return the identical whitespace string.");
    }

    @Test
    @DisplayName("GetPattern_SpecialCharacters – returns the exact special‑character sequence")
    void GetPattern_SpecialCharacters() {
        String special = "@#$%^&*()_+";
        encoder.setPattern(special);
        assertEquals(special, encoder.getPattern(), "After invoking setPattern(\"@#$%^&*()_+\") with various punctuation symbols, getPattern() should return the exact same sequence.");
    }

    @Test
    @DisplayName("GetPattern_UnicodeAndEmoji – preserves Unicode and emoji characters")
    void GetPattern_UnicodeAndEmoji() {
        String unicode = "テスト🚀";
        encoder.setPattern(unicode);
        assertEquals(unicode, encoder.getPattern(), "When setPattern(\"テスト🚀\") containing Unicode characters and an emoji is used, getPattern() must preserve and return those characters unchanged.");
    }

    @Test
    @DisplayName("GetPattern_LargeString – returns the full long pattern without truncation")
    void GetPattern_LargeString() {
        // Build a string > 200 characters (A....Z)
        StringBuilder sb = new StringBuilder();
        sb.append('A');
        for (int i = 0; i < 250; i++) {
            sb.append('.');
        }
        sb.append('Z');
        String longPattern = sb.toString();
        encoder.setPattern(longPattern);
        assertEquals(longPattern, encoder.getPattern(), "A long pattern (over 200 characters) is set via setPattern(...). getPattern() should return the full string without truncation.");
    }

    @Test
    @DisplayName("GetPattern_MultipleSequentialSets – reflects the most recent value")
    void GetPattern_MultipleSequentialSets() {
        encoder.setPattern("first");
        encoder.setPattern("second");
        assertEquals("second", encoder.getPattern(), "setPattern(\"first\") is called, then setPattern(\"second\"). The final call to getPattern() must reflect the most recent value (\"second\").");
    }

    @Test
    @DisplayName("GetPattern_SetSameValueTwice – repeated set with same value leaves state unchanged")
    void GetPattern_SetSameValueTwice() {
        encoder.setPattern("repeat");
        encoder.setPattern("repeat");
        assertEquals("repeat", encoder.getPattern(), "Calling setPattern(\"repeat\") twice in a row should leave the internal state unchanged; getPattern() must still return \"repeat\".");
    }

    @Test
    @DisplayName("GetPattern_NullThenNonNull – pattern can be re‑established after being cleared")
    void GetPattern_NullThenNonNull() {
        // clear first
        encoder.setPattern(null);
        encoder.setPattern("newPattern");
        assertEquals("newPattern", encoder.getPattern(), "After setPattern(null) clears the pattern, a subsequent setPattern(\"newPattern\") should make getPattern() return the newly assigned non‑null string.");
    }

    @Test
    @DisplayName("GetPattern_AfterLayoutChange – pattern remains unchanged after setLayout")
    void GetPattern_AfterLayoutChange() {
        // Create a dummy Layout using Mockito (no behavior needed for this test)
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);
        // invoke the method under test
        encoder.setLayout(dummyLayout);
        // Now set a pattern and verify it is stored correctly
        String expected = "layoutTest";
        encoder.setPattern(expected);
        assertEquals(expected, encoder.getPattern(), "Even after setLayout(...) is invoked with a dummy Layout implementation, the pattern stored by setPattern(\"layoutTest\") must remain unchanged; getPattern() should still return \"layoutTest\".");
    }
}
