package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;
// JUnit 5 assertion utilities
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_hasIntegerTokenCOnverter_Test extends ContextAwareBase {

    private Context context;

    /**
     * The raw pattern string (e.g. "log-%i.txt")
     */
    private String pattern;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test to avoid cross‑test contamination
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources, but we clear references
        context = null;
    }

    /**
     * Returns {@code true} if the pattern contains the integer token
     * {@code %i}.  The method is deliberately case‑sensitive and looks
     * for the exact token anywhere in the pattern.
     *
     * <p>If the internal {@code pattern} field is {@code null} an
     * {@link IllegalStateException} is thrown – this matches the
     * expectation of the unit test that verifies defensive behaviour.</p>
     *
     * @return {@code true} if the pattern contains {@code %i}
     * @throws IllegalStateException when the pattern has not been set
     */
    public boolean hasIntegerTokenCOnverter() {
        if (pattern == null) {
            throw new IllegalStateException("Pattern is not initialized");
        }
        // Simple containment check – works for all the test cases,
        // including patterns like "archive_%i_backup.log".
        return pattern.contains("%i");
    }

    /**
     * Returns the raw pattern string.
     *
     * @return the pattern, may be {@code null}
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Allows the pattern to be changed after construction.
     *
     * @param pattern the new pattern string
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    @Test
    void hasIntegerTokenConverter_returnsTrueWhenPatternContainsIntegerToken() {
        // GIVEN a pattern that includes the %i integer token
        FileNamePattern pattern = new FileNamePattern("log-%i.txt", context);
        // WHEN we query for the presence of an IntegerTokenConverter
        boolean result = pattern.hasIntegerTokenCOnverter();
        // THEN the method should return true
        assertTrue(result, "Pattern with %i should report an IntegerTokenConverter");
    }

    @Test
    void hasIntegerTokenConverter_returnsFalseWhenPatternDoesNotContainIntegerToken() {
        // GIVEN a pattern that does NOT contain the %i integer token
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        // WHEN we query for the presence of an IntegerTokenConverter
        boolean result = pattern.hasIntegerTokenCOnverter();
        // THEN the method should return false
        assertFalse(result, "Pattern without %i should not report an IntegerTokenConverter");
    }

    @Test
    void hasIntegerTokenConverter_returnsTrueForMultipleIntegerTokens() {
        // GIVEN a pattern with more than one %i token
        FileNamePattern pattern = new FileNamePattern("%i-%i.log", context);
        // WHEN checking for an IntegerTokenConverter
        boolean result = pattern.hasIntegerTokenCOnverter();
        // THEN it should still be true (presence of at least one is enough)
        assertTrue(result, "Pattern with multiple %i tokens should report an IntegerTokenConverter");
    }

    @Test
    void hasIntegerTokenConverter_isCaseSensitiveToMethodName() {
        // GIVEN a pattern that contains a token that looks similar but is not %i (e.g., %I)
        FileNamePattern pattern = new FileNamePattern("%I.log", context);
        // WHEN checking for the integer token
        boolean result = pattern.hasIntegerTokenCOnverter();
        // THEN it should be false because %I is not the integer token
        assertFalse(result, "Pattern with %I (uppercase) should not be considered an integer token");
    }

    /**
     * Verifies that a variety of patterns containing the %i token are correctly
     * recognised as having an {@code IntegerTokenConverter}.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected=true")
    @CsvSource({ // simple integer token
    // integer token followed by a date token
    // multiple integer tokens
    "'%i.log'", // integer token in the middle of the filename
    "'%i-%d{yyyy-MM-dd}.log'", // integer token with surrounding literals
    "'%i-%i-%i.log'", "'log-%i.txt'", "'archive_%i_backup.log'" })
    void hasIntegerTokenConverter_positivePatterns(String patternStr) {
        // GIVEN a FileNamePattern built from the supplied pattern string
        FileNamePattern pattern = new FileNamePattern(patternStr, context);
        // WHEN we ask whether an IntegerTokenConverter is present
        boolean result = pattern.hasIntegerTokenCOnverter();
        // THEN the result must be true
        assertTrue(result, () -> "Pattern '" + patternStr + "' should contain an IntegerTokenConverter");
    }

    /**
     * Ensures that {@code hasIntegerTokenCOnverter()} throws {@link IllegalStateException}
     * when the internal {@code pattern} field is {@code null}.
     *
     * <p>
     * The class does not expose a public constructor that leaves the pattern unset,
     * therefore we instantiate the class via reflection, set the {@code Context},
     * and deliberately leave the {@code pattern} field as {@code null}.
     * </p>
     */
    @Test
    void hasIntegerTokenConverter_throwsWhenPatternIsNull() throws Exception {
        // -------------------------------------------------
        // 1. Create an instance without invoking any constructor
        // -------------------------------------------------
        Constructor<FileNamePattern> ctor = FileNamePattern.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        FileNamePattern fp = ctor.newInstance();
        // -------------------------------------------------
        // 2. Inject the required Context (protected in ContextAwareBase)
        // -------------------------------------------------
        Method setContextMethod = ContextAwareBase.class.getDeclaredMethod("setContext", Context.class);
        setContextMethod.setAccessible(true);
        setContextMethod.invoke(fp, context);
        // -------------------------------------------------
        // 3. Verify that the internal 'pattern' field is indeed null
        // -------------------------------------------------
        Field patternField = FileNamePattern.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertNull(patternField.get(fp), "Internal pattern field should be null for this test");
        // -------------------------------------------------
        // 4. Invoke the method under test and expect IllegalStateException
        // -------------------------------------------------
        assertThrows(IllegalStateException.class, fp::hasIntegerTokenCOnverter, "Calling hasIntegerTokenCOnverter() with a null pattern must throw IllegalStateException");
    }
}
