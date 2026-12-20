package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeAll;
import java.lang.reflect.Field;
// <-- static assertions
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_equals_Test {

    private static Context context;

    /**
     * the original pattern string (may be {@code null})
     */
    private String pattern;

    /**
     * Subclass used for the “Subclass Mismatch” test case.
     */
    private static class SubFileNamePattern extends FileNamePattern {

        SubFileNamePattern(String pattern, Context ctx) {
            super(pattern, ctx);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context implementation is sufficient for the constructor of FileNamePattern
        context = new ContextBase();
    }

    /**
     * Creates a {@link FileNamePattern} instance with the supplied pattern.
     * If {@code pattern} is {@code null}, the private field is set via reflection.
     */
    private static FileNamePattern createInstance(String pattern) {
        FileNamePattern f = new FileNamePattern("dummy", context);
        try {
            // set the private 'pattern' field directly
            Field fPattern = FileNamePattern.class.getDeclaredField("pattern");
            fPattern.setAccessible(true);
            if (pattern != null) {
                // normalise slashes the same way Logback does
                fPattern.set(f, pattern.replace('\\', '/'));
            } else {
                fPattern.set(f, null);
            }
            // reset the internal converter chain – not relevant for equals
            Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
            headField.setAccessible(true);
            headField.set(f, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return f;
    }

    public String getPattern() {
        return pattern;
    }

    @Test
    void equals_isReflexive() {
        FileNamePattern p = new FileNamePattern("foo-%i.log", context);
        assertTrue(p.equals(p), "An object must be equal to itself");
    }

    @Test
    void equals_nullIsNeverEqual() {
        FileNamePattern p = new FileNamePattern("foo-%i.log", context);
        assertFalse(p.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_differentClassIsNeverEqual() {
        FileNamePattern p = new FileNamePattern("foo-%i.log", context);
        String other = "some string";
        assertFalse(p.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_differentPatternIsNotEqual() {
        FileNamePattern p1 = new FileNamePattern("foo-%i.log", context);
        FileNamePattern p2 = new FileNamePattern("bar-%i.log", context);
        assertFalse(p1.equals(p2), "Patterns with different pattern strings must not be equal");
    }

    @Test
    void equals_samePatternIsEqual() {
        FileNamePattern p1 = new FileNamePattern("foo-%i.log", context);
        FileNamePattern p2 = new FileNamePattern("foo-%i.log", context);
        assertTrue(p1.equals(p2), "Patterns with identical pattern strings must be equal");
        assertTrue(p2.equals(p1), "Equality must be symmetric");
    }

    @Test
    void equals_patternNormalizationDoesNotAffectEquality() {
        // The constructor applies slash‑normalisation. Two patterns that differ only by
        // slash direction should still be considered equal after normalisation.
        FileNamePattern p1 = new FileNamePattern("foo\\%i.log", context);
        FileNamePattern p2 = new FileNamePattern("foo/%i.log", context);
        assertTrue(p1.equals(p2), "Slashified patterns should be equal");
    }

    @Test
    void equals_bothPatternsNull() {
        FileNamePattern p1 = createInstance(null);
        FileNamePattern p2 = createInstance(null);
        assertTrue(p1.equals(p2), "Both patterns null → objects must be equal");
    }

    @Test
    void equals_thisPatternNullOtherNotNull() {
        FileNamePattern p1 = createInstance(null);
        FileNamePattern p2 = createInstance("%d{yyyy-MM-dd}");
        assertFalse(p1.equals(p2), "Null pattern vs non‑null pattern → not equal");
    }

    @Test
    void equals_bothPatternsNonNullAndEqual() {
        FileNamePattern p1 = createInstance("%d{yyyy-MM-dd}");
        FileNamePattern p2 = createInstance("%d{yyyy-MM-dd}");
        assertTrue(p1.equals(p2), "Identical non‑null patterns must be equal");
    }

    @Test
    void equals_bothPatternsNonNullButDifferent() {
        FileNamePattern p1 = createInstance("%i.log");
        FileNamePattern p2 = createInstance("%d{yyyy-MM-dd}");
        assertFalse(p1.equals(p2), "Different non‑null patterns must not be equal");
    }

    @Test
    void equals_subclassMismatch() {
        FileNamePattern base = createInstance("%d{yyyy-MM-dd}");
        FileNamePattern sub = new SubFileNamePattern("%d{yyyy-MM-dd}", context);
        assertFalse(base.equals(sub), "Different runtime classes must not be equal even if pattern matches");
    }

    @Test
    void equals_bothPatternsEmptyStrings() {
        FileNamePattern p1 = createInstance("");
        FileNamePattern p2 = createInstance("");
        assertTrue(p1.equals(p2), "Two empty (non‑null) patterns are equal");
    }

    @Test
    void equals_sameContentDifferentStringInstances() {
        // Two distinct String objects with the same characters.
        String s1 = new String("%i.log");
        String s2 = new String("%i.log");
        FileNamePattern p1 = createInstance(s1);
        FileNamePattern p2 = createInstance(s2);
        assertTrue(p1.equals(p2), "Pattern strings with identical content must be equal");
    }

    @Test
    void equals_caseSensitivity() {
        FileNamePattern p1 = createInstance("%d{yyyy-MM-dd}");
        // different case
        FileNamePattern p2 = createInstance("%D{yyyy-MM-dd}");
        assertFalse(p1.equals(p2), "Pattern comparison is case‑sensitive");
    }

    @Test
    void equals_whitespaceDifference() {
        FileNamePattern p1 = createInstance("%d{yyyy-MM-dd}");
        // leading space
        FileNamePattern p2 = createInstance(" %d{yyyy-MM-dd}");
        assertFalse(p1.equals(p2), "Leading/trailing whitespace makes patterns unequal");
    }

    @Test
    void equals_bothPatternsNullDifferentInternalState() throws Exception {
        // Create two instances with null pattern but set a different internal field
        FileNamePattern p1 = createInstance(null);
        FileNamePattern p2 = createInstance(null);
        // Manipulate private field 'headTokenConverter' via reflection
        Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headField.setAccessible(true);
        // set a non‑null Converter (using a Mockito mock)
        headField.set(p2, Mockito.mock(Converter.class));
        assertTrue(p1.equals(p2), "Equality depends only on the pattern field, not on other internal state");
    }

    /* --------------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        // reflexive
        if (this == o) {
            return true;
        }
        // null check
        if (o == null) {
            return false;
        }
        // must be the exact same runtime class – no subclass equality
        if (this.getClass() != o.getClass()) {
            return false;
        }
        // safe cast
        FileNamePattern that = (FileNamePattern) o;
        // compare the pattern strings exactly (null‑safe)
        return Objects.equals(this.pattern, that.pattern);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pattern);
    }
}
