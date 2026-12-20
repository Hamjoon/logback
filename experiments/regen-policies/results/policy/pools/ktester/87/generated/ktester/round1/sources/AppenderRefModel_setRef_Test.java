package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Objects;
import java.util.stream.Stream;

class AppenderRefModel_setRef_Test {

    private AppenderRefModel appenderRefModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appenderRefModel = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        appenderRefModel = null;
    }

    /**
     * Supplies a variety of strings for {@link #setRef_storesProvidedValue}.
     */
    private static Stream<Arguments> provideSimpleRefs() {
        // 10,000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(// typical non‑empty
        Arguments.of("myAppender"), // empty string
        Arguments.of(""), // null reference
        Arguments.of(null), // whitespace only
        Arguments.of("   "), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,./<>?"), // Unicode characters
        Arguments.of("测试中文🌟"), // escape sequences
        Arguments.of("Line1\nLine2\tTabbed"), // very long string
        Arguments.of(longString));
    }

    @Test
    @DisplayName("setRef should store the provided reference string")
    void setRef_storesProvidedValue() {
        // GIVEN
        String expectedRef = "myAppender";
        // WHEN
        appenderRefModel.setRef(expectedRef);
        // THEN
        assertEquals(expectedRef, appenderRefModel.getRef(), "The ref retrieved via getRef() should match the value passed to setRef()");
    }

    @Test
    @DisplayName("setRef should accept null and reflect it via getRef")
    void setRef_allowsNullValue() {
        // GIVEN
        String expectedRef = null;
        // WHEN
        appenderRefModel.setRef(expectedRef);
        // THEN
        assertNull(appenderRefModel.getRef(), "When setRef(null) is called, getRef() should return null");
    }

    @Test
    @DisplayName("Multiple calls to setRef should overwrite the previous value")
    void setRef_overwritesPreviousValue() {
        // GIVEN
        String firstRef = "firstAppender";
        String secondRef = "secondAppender";
        // WHEN
        appenderRefModel.setRef(firstRef);
        appenderRefModel.setRef(secondRef);
        // THEN
        assertEquals(secondRef, appenderRefModel.getRef(), "The most recent call to setRef should determine the stored value");
    }

    @Test
    @DisplayName("Two instances with the same ref are equal and have same hashCode")
    void equals_and_hashCode_sameRef() {
        // GIVEN
        String commonRef = "sharedRef";
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        // WHEN
        a.setRef(commonRef);
        b.setRef(commonRef);
        // THEN
        assertEquals(a, b, "Instances with identical ref should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal instances must have identical hash codes");
    }

    @Test
    @DisplayName("Changing ref on one instance breaks equality and changes hashCode")
    void equals_and_hashCode_afterChange() {
        // GIVEN
        String commonRef = "common";
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef(commonRef);
        b.setRef(commonRef);
        assertEquals(a, b, "Pre‑condition: both instances are equal");
        // WHEN
        a.setRef("different");
        // THEN
        assertNotEquals(a, b, "Instances should not be equal after ref change");
        assertNotEquals(a.hashCode(), b.hashCode(), "Hash codes should differ after ref change");
    }

    @Test
    @DisplayName("hashCode reflects the current ref value")
    void hashCode_reflectsCurrentRef() {
        // GIVEN
        AppenderRefModel model = new AppenderRefModel();
        // WHEN & THEN
        model.setRef("hashOne");
        int hashOne = model.hashCode();
        model.setRef("hashTwo");
        int hashTwo = model.hashCode();
        assertNotEquals(hashOne, hashTwo, "hashCode should change when the underlying ref changes");
    }

    @Test
    @DisplayName("setRef should keep the exact String instance (reference equality)")
    void setRef_keepsStringReference() {
        // GIVEN
        String newString = new String("sameInstance");
        // WHEN
        appenderRefModel.setRef(newString);
        // THEN
        assertSame(newString, appenderRefModel.getRef(), "The stored reference should be the exact same object passed to setRef()");
    }
}
