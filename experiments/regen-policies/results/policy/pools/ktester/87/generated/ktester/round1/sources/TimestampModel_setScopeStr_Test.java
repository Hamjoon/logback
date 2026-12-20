package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setScopeStr_Test {

    private TimestampModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the test intent explicit.
        model = null;
    }

    @Test
    @DisplayName("setScopeStr should store the provided non‑null string")
    void setScopeStr_storesProvidedString() {
        // given
        String expectedScope = "myScope";
        // when
        model.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, model.getScopeStr(), "The scope string returned by getScopeStr() should match the value set via setScopeStr()");
    }

    @Test
    @DisplayName("setScopeStr should accept null and reflect it in getScopeStr")
    void setScopeStr_allowsNull() {
        // given
        String expectedScope = null;
        // when
        model.setScopeStr(expectedScope);
        // then
        assertNull(model.getScopeStr(), "When null is passed to setScopeStr(), getScopeStr() should return null");
    }

    @ParameterizedTest(name = "[{index}] setScopeStr(''{0}'') → getScopeStr() = ''{0}''")
    @CsvSource({ "global", // empty string
    "''", // special‑character string
    "user-123!@#" })
    @DisplayName("setScopeStr should correctly store various valid strings")
    void setScopeStr_variousInputs(String input) {
        // when
        model.setScopeStr(input);
        // then
        assertEquals(input, model.getScopeStr(), "The stored scope string should be exactly the value that was set");
    }

    @Test
    @DisplayName("Overwrite case: second call wins")
    void setScopeStr_overwrite() {
        // first call
        model.setScopeStr("first");
        // second call with a different value
        model.setScopeStr("second");
        assertEquals("second", model.getScopeStr(), "After calling setScopeStr twice, the last value should be retained");
    }

    @Test
    @DisplayName("Isolation case: setting scopeStr does not affect other fields")
    void setScopeStr_isolation() {
        // when
        model.setScopeStr("isolated");
        // then – other fields should stay at their default (null) values
        assertNull(model.getDatePattern(), "datePattern should remain null after setting scopeStr");
        assertNull(model.getTimeReference(), "timeReference should remain null after setting scopeStr");
        assertNull(model.getKey(), "key should remain null after setting scopeStr");
    }

    @Test
    @DisplayName("Equality impact: identical objects become equal after setting same scopeStr")
    void setScopeStr_equalityPositive() {
        // given two fresh instances
        TimestampModel m1 = new TimestampModel();
        TimestampModel m2 = new TimestampModel();
        // make other relevant fields identical
        String commonKey = "commonKey";
        String commonDatePattern = "yyyy-MM-dd";
        String commonTimeReference = "now";
        m1.setKey(commonKey);
        m2.setKey(commonKey);
        m1.setDatePattern(commonDatePattern);
        m2.setDatePattern(commonDatePattern);
        m1.setTimeReference(commonTimeReference);
        m2.setTimeReference(commonTimeReference);
        // set identical scopeStr
        String sharedScope = "shared";
        m1.setScopeStr(sharedScope);
        m2.setScopeStr(sharedScope);
        // then
        assertEquals(m1, m2, "Two TimestampModel instances with identical key, datePattern, timeReference and scopeStr should be equal");
        assertEquals(m1.hashCode(), m2.hashCode(), "Equal objects must have the same hashCode");
    }

    @Test
    @DisplayName("Inequality impact: differing scopeStr values break equality")
    void setScopeStr_equalityNegative() {
        // given two fresh instances with identical other fields
        TimestampModel m1 = new TimestampModel();
        TimestampModel m2 = new TimestampModel();
        String commonKey = "commonKey";
        String commonDatePattern = "yyyy-MM-dd";
        String commonTimeReference = "now";
        m1.setKey(commonKey);
        m2.setKey(commonKey);
        m1.setDatePattern(commonDatePattern);
        m2.setDatePattern(commonDatePattern);
        m1.setTimeReference(commonTimeReference);
        m2.setTimeReference(commonTimeReference);
        // set different scopeStr values
        m1.setScopeStr("different");
        m2.setScopeStr("other");
        // then
        assertNotEquals(m1, m2, "Objects that differ only by scopeStr should not be equal");
    }
}