package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.FileSize;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_toString_Test {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    private static final String PREFIX = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        policy = new SizeAndTimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        policy = null;
    }

    /**
     * Helper that validates the exact format of the toString result.
     */
    private void assertValidFormat(String actual, SizeAndTimeBasedRollingPolicy<?> instance) {
        assertNotNull(actual, "toString() must never return null");
        assertTrue(actual.startsWith(PREFIX), "Result should start with the expected prefix");
        String hashPart = actual.substring(PREFIX.length());
        // The part after '@' must be parsable as an int and equal to hashCode().
        int parsedHash;
        try {
            parsedHash = Integer.parseInt(hashPart);
        } catch (NumberFormatException e) {
            fail("Hash code part is not a valid integer: " + hashPart);
            // unreachable, but keeps compiler happy
            return;
        }
        assertEquals(instance.hashCode(), parsedHash, "Parsed hash code must equal the instance's hashCode()");
        // Full equality check (prefix + hashCode)
        assertEquals(PREFIX + instance.hashCode(), actual, "Full toString() format must match exactly");
        // Length check
        int expectedLength = PREFIX.length() + Integer.toString(instance.hashCode()).length();
        assertEquals(expectedLength, actual.length(), "String length should equal prefix length plus hashCode characters");
    }

    @Test
    void toString_returnsExpectedPattern() {
        // When
        String result = policy.toString();
        // Then
        String expectedPrefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        assertTrue(result.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        // The suffix should be the object's hash code.
        String expectedSuffix = Integer.toString(policy.hashCode());
        assertTrue(result.endsWith(expectedSuffix), "toString() should end with the object's hashCode");
        // Full equality check (optional, but ensures exact format).
        assertEquals(expectedPrefix + expectedSuffix, result, "toString() should match the exact expected format");
    }

    @Test
    @DisplayName("Basic format on a newly created instance")
    void toString_basicFormat() {
        String result = policy.toString();
        assertValidFormat(result, policy);
    }

    @Test
    @DisplayName("toString() format remains unchanged after setMaxFileSize")
    void toString_afterSetMaxFileSize() {
        // Mock a FileSize (the actual value is irrelevant for toString)
        FileSize mockSize = mock(FileSize.class);
        policy.setMaxFileSize(mockSize);
        String result = policy.toString();
        assertValidFormat(result, policy);
        // ensure we didn't accidentally use it
        verifyNoInteractions(mockSize);
    }

    @Test
    @DisplayName("toString() format remains unchanged after setMaxFileSize(null)")
    void toString_afterSetMaxFileSize_null() {
        policy.setMaxFileSize(null);
        String result = policy.toString();
        assertValidFormat(result, policy);
    }

    @Test
    @DisplayName("toString() format remains unchanged after start()")
    void toString_afterStart() {
        // start() may have side‑effects; we just ensure it doesn't affect toString()
        policy.start();
        String result = policy.toString();
        assertValidFormat(result, policy);
    }

    @Test
    @DisplayName("Two distinct instances produce different hashCode portions")
    void toString_twoInstancesDifferentHash() {
        SizeAndTimeBasedRollingPolicy<Object> other = new SizeAndTimeBasedRollingPolicy<>();
        String s1 = policy.toString();
        String s2 = other.toString();
        assertNotEquals(s1, s2, "Different instances should yield different strings");
        // Ensure the hash codes differ (highly likely, but guard against accidental collision)
        assertNotEquals(policy.hashCode(), other.hashCode(), "Hash codes of distinct instances should differ");
    }

    @Test
    @DisplayName("Repeated calls on the same instance return identical content but different objects")
    void toString_multipleCallsDeterministic() {
        String first = policy.toString();
        String second = policy.toString();
        // Content equality
        assertEquals(first, second, "Repeated calls must return equal strings");
        // Different String objects (concatenation creates a new instance each call)
        assertNotSame(first, second, "Each call should produce a new String instance");
    }

    @Test
    @DisplayName("Anonymous subclass preserves the hard‑coded prefix")
    void toString_anonymousSubclassPrefix() {
        SizeAndTimeBasedRollingPolicy<Object> subclassInstance = new SizeAndTimeBasedRollingPolicy<>() {
        };
        String result = subclassInstance.toString();
        assertValidFormat(result, subclassInstance);
        assertTrue(result.startsWith(PREFIX), "Even for a subclass the prefix must remain the hard‑coded value");
    }

    @Test
    @DisplayName("toString() never returns null")
    void toString_neverNull() {
        assertNotNull(policy.toString(), "toString() must never return null");
    }

    @Test
    @DisplayName("Parsing the hash part yields the same int as hashCode()")
    void toString_hashParsing() {
        String result = policy.toString();
        String hashPart = result.substring(PREFIX.length());
        int parsed = Integer.parseInt(hashPart);
        assertEquals(policy.hashCode(), parsed, "Parsed hash part must equal the object's hashCode()");
    }

    @Test
    @DisplayName("String length equals prefix length plus hashCode string length")
    void toString_lengthCheck() {
        String result = policy.toString();
        int expectedLength = PREFIX.length() + Integer.toString(policy.hashCode()).length();
        assertEquals(expectedLength, result.length(), "Length should be prefix length plus hashCode characters");
    }
}
