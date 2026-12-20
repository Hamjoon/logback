package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not actually needed but kept per template
@ExtendWith(MockitoExtension.class)
class FormatInfo_setLeftTruncate_Test {

    // Instance under test
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor so we start with the default state
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        formatInfo = null;
    }

    @Test
    @DisplayName("Default leftTruncate value should be true")
    void defaultLeftTruncateIsTrue() {
        // given – formatInfo is created in @BeforeEach
        // when – we query the current state
        boolean leftTruncate = formatInfo.isLeftTruncate();
        // then – it should be true as per class definition
        assertTrue(leftTruncate, "leftTruncate should be true by default");
    }

    @Test
    @DisplayName("setLeftTruncate(false) should change leftTruncate to false")
    void setLeftTruncateToFalse() {
        // given
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default is true");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should be false after calling setLeftTruncate(false)");
    }

    @Test
    @DisplayName("setLeftTruncate(true) should keep leftTruncate true")
    void setLeftTruncateToTrue() {
        // given
        // change state first
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "pre‑condition: leftTruncate is false");
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true after calling setLeftTruncate(true)");
    }

    @Test
    @DisplayName("Constructor with explicit leftTruncate value should be respected")
    void constructorWithLeftTruncateFlag() {
        // given
        FormatInfo customInfo = new FormatInfo(1, 2, false, false);
        // when
        boolean leftTruncate = customInfo.isLeftTruncate();
        // then
        assertFalse(leftTruncate, "leftTruncate should reflect the value passed to the constructor");
    }

    @ParameterizedTest(name = "setLeftTruncate({0}) → isLeftTruncate() returns {0}")
    @CsvSource({ "true", "false" })
    @DisplayName("setLeftTruncate should reflect the supplied boolean")
    void setLeftTruncateReflectsInput(boolean value) {
        // given – default is true, but we do not rely on that
        // when
        formatInfo.setLeftTruncate(value);
        // then
        assertEquals(value, formatInfo.isLeftTruncate(), "isLeftTruncate() must return the value set via setLeftTruncate()");
    }

    @Test
    @DisplayName("Repeated calls to setLeftTruncate toggle and remain stable")
    void repeatedCallsToggleAndIdempotent() {
        // 1️⃣ start from default true → set false
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "After first call should be false");
        // 2️⃣ set true again
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "After second call should be true");
        // 3️⃣ redundant true call – state must stay true
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "Redundant true call must keep true");
        // 4️⃣ redundant false call – first flip to false
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "After flipping to false again");
        // 5️⃣ redundant false call – state must stay false
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "Redundant false call must keep false");
    }

    @Test
    @DisplayName("Changing leftTruncate does not affect leftPad")
    void leftTruncateDoesNotAffectLeftPad() {
        // leftPad defaults to false
        assertFalse(formatInfo.isLeftPad(), "Pre‑condition: leftPad is false");
        // change leftTruncate
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should now be false");
        assertFalse(formatInfo.isLeftPad(), "leftPad must remain false after leftTruncate change");
    }

    @Test
    @DisplayName("leftPad remains true after setting leftTruncate")
    void leftPadStaysTrueWhenLeftTruncateChanges() {
        // set leftPad to true first
        formatInfo.setLeftPad(true);
        assertTrue(formatInfo.isLeftPad(), "Pre‑condition: leftPad is true");
        // now change leftTruncate
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true");
        assertTrue(formatInfo.isLeftPad(), "leftPad must stay true after leftTruncate change");
    }

    @Test
    @DisplayName("setLeftTruncate does not modify min/max values")
    void leftTruncateLeavesMinMaxUnchanged() {
        // configure min and max
        formatInfo.setMin(5);
        formatInfo.setMax(10);
        assertEquals(5, formatInfo.getMin(), "Pre‑condition: min = 5");
        assertEquals(10, formatInfo.getMax(), "Pre‑condition: max = 10");
        // toggle leftTruncate
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should be false");
        // verify min/max are still the same
        assertEquals(5, formatInfo.getMin(), "min must remain unchanged after leftTruncate change");
        assertEquals(10, formatInfo.getMax(), "max must remain unchanged after leftTruncate change");
    }

    @Test
    @DisplayName("valueOf creates a non‑default FormatInfo; setLeftTruncate works")
    void valueOfParsingAndSetLeftTruncate() {
        // valueOf("10") creates a FormatInfo with min=10, max=0 (implementation dependent)
        FormatInfo parsed = FormatInfo.valueOf("10");
        assertNotNull(parsed, "valueOf should return a non‑null instance");
        // The default leftTruncate after parsing is true (as per class default)
        assertTrue(parsed.isLeftTruncate(), "Parsed instance should start with leftTruncate = true");
        // Toggle to false
        parsed.setLeftTruncate(false);
        assertFalse(parsed.isLeftTruncate(), "After setLeftTruncate(false) the flag must be false");
        // Toggle back to true
        parsed.setLeftTruncate(true);
        assertTrue(parsed.isLeftTruncate(), "After setLeftTruncate(true) the flag must be true again");
    }

    @Test
    @DisplayName("Changing leftTruncate influences equals/hashCode as expected")
    void equalsAndHashCodeReflectLeftTruncateChange() {
        FormatInfo a = new FormatInfo(1, 2, false, true);
        FormatInfo b = new FormatInfo(1, 2, false, true);
        assertEquals(a, b, "Two identical instances should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Hash codes must match for equal objects");
        // Change leftTruncate on one instance
        a.setLeftTruncate(false);
        assertNotEquals(a, b, "Instances should differ after leftTruncate change");
        // hashCode may differ – we only assert that they are not guaranteed to be equal
        // (the contract allows different hashCodes for non‑equal objects)
    }
}