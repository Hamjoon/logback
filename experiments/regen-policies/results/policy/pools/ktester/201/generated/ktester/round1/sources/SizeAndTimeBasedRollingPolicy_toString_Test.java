package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedRollingPolicy_toString_Test {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method
        policy = new SizeAndTimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly necessary)
        policy = null;
    }

    @Test
    void toString_ShouldReturnClassNameAndHashCode() {
        // given – the policy instance is already created in @BeforeEach
        // when
        String actual = policy.toString();
        // then
        String expectedPrefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        String hashPart = actual.substring(expectedPrefix.length());
        assertEquals(Integer.toString(policy.hashCode()), hashPart, "The hash code part of toString() should match the object's hashCode()");
    }

    /**
     * Call toString() twice on the same instance and assert that both results are exactly equal.
     */
    @Test
    void toString_TwiceSameInstance_ShouldBeEqual() {
        String first = policy.toString();
        String second = policy.toString();
        assertEquals(first, second, "Two consecutive toString() calls must return identical strings");
    }

    /**
     * Two distinct instances must produce different toString() results (different hash codes).
     */
    @Test
    void toString_TwoDifferentInstances_ShouldNotBeEqual() {
        SizeAndTimeBasedRollingPolicy<Object> other = new SizeAndTimeBasedRollingPolicy<>();
        String first = policy.toString();
        String second = other.toString();
        assertNotEquals(first, second, "Different instances should have different toString() values (different hash codes)");
    }

    /**
     * Mutating maxFileSize must not affect the hash part of the toString() result.
     */
    @Test
    void toString_AfterSetMaxFileSize_ShouldKeepSameHash() {
        String before = policy.toString();
        // Mutate state
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        String after = policy.toString();
        assertEquals(before, after, "Changing maxFileSize must not change the toString() output");
    }

    /**
     * Starting the policy must not change the hash part of the toString() result.
     */
    @Test
    void toString_AfterStart_ShouldKeepSameHash() {
        String before = policy.toString();
        // Lifecycle change
        policy.start();
        String after = policy.toString();
        assertEquals(before, after, "Calling start() must not change the toString() output");
    }

    /**
     * Each call to toString() should return a new String instance (different reference) even though
     * the content is equal.
     */
    @Test
    void toString_TwoCalls_ShouldReturnDifferentStringReferences() {
        String first = policy.toString();
        String second = policy.toString();
        assertNotSame(first, second, "Each toString() call should produce a distinct String object");
        assertEquals(first, second, "Even though references differ, the content must be equal");
    }

    /**
     * Verify that the format exactly matches the expected regular expression.
     */
    @Test
    void toString_ShouldMatchExactRegex() {
        String result = policy.toString();
        String regex = "^c\\.q\\.l\\.core\\.rolling\\.SizeAndTimeBasedRollingPolicy@\\d+$";
        assertTrue(result.matches(regex), "toString() must match the exact pattern: " + regex);
    }

    /**
     * Ensure that toString() never returns null.
     */
    @Test
    void toString_ShouldNeverReturnNull() {
        String result = policy.toString();
        assertNotNull(result, "toString() must never return null");
    }

    /**
     * Compare the numeric part of toString() with System.identityHashCode(policy).
     */
    @Test
    void toString_HashCodeIdentity_ShouldMatchSystemIdentityHashCode() {
        String result = policy.toString();
        String prefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        String hashPart = result.substring(prefix.length());
        int hashFromString = Integer.parseInt(hashPart);
        int identityHash = System.identityHashCode(policy);
        assertEquals(identityHash, hashFromString, "The hash part of toString() must equal System.identityHashCode(policy)");
    }
}