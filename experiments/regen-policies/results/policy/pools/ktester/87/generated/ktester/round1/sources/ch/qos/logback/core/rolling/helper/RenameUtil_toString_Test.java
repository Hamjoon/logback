package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RenameUtil_toString_Test {

    @Test
    void toStringShouldReturnExpectedConstant() {
        // given
        RenameUtil renameUtil = new RenameUtil();
        // when
        String actual = renameUtil.toString();
        // then
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", actual, "RenameUtil.toString() must return the fully‑qualified class identifier");
    }

    /**
     * Call {@code toString()} twice on the same instance and verify both calls return the
     * identical constant string.
     */
    @Test
    @DisplayName("RenameUtil.toString() called twice should return the same constant")
    void toStringCalledTwiceReturnsSameConstant() {
        // given
        RenameUtil renameUtil = new RenameUtil();
        // when
        String first = renameUtil.toString();
        String second = renameUtil.toString();
        // then
        assertEquals(first, second, "Subsequent calls to toString() must return the same value");
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", first, "The constant identifier must match the expected string");
    }

    /**
     * Invoke {@code rename()} with a non‑existent source file to trigger a failure,
     * then verify that {@code toString()} still returns the constant identifier.
     *
     * <p>The actual {@code rename()} implementation may or may not throw a {@link
     * ch.qos.logback.core.rolling.RolloverFailure}.  The test tolerates any exception – the
     * important part is that {@code toString()} remains unaffected.</p>
     */
    @Test
    @DisplayName("RenameUtil.toString() remains constant after a rename failure")
    void toStringAfterRenameFailure() {
        // given
        RenameUtil renameUtil = new RenameUtil();
        String nonExistentSource = "nonexistent_source_file_12345.tmp";
        String target = "target_file.tmp";
        // when: attempt a rename that is expected to fail
        try {
            renameUtil.rename(nonExistentSource, target);
        } catch (Exception ignored) {
            // The exception is expected; we only care that toString() still works.
        }
        // then: toString() must still return the constant identifier
        String actual = renameUtil.toString();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", actual, "toString() must remain unchanged even after a rename failure");
    }

    /**
     * Create an anonymous subclass of {@link RenameUtil} (without overriding {@code toString})
     * and verify that the inherited implementation returns the same constant string.
     */
    @Test
    @DisplayName("Anonymous subclass of RenameUtil inherits the same toString() implementation")
    void toStringOnAnonymousSubclass() {
        // given: anonymous subclass with no override
        RenameUtil subclassInstance = new RenameUtil() {
        };
        // when
        String actual = subclassInstance.toString();
        // then
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", actual, "Anonymous subclass should inherit the same toString() constant");
    }
}
