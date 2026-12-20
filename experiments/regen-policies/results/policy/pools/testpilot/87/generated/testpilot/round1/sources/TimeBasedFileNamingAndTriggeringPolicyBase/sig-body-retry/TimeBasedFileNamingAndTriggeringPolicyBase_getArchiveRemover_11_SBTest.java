package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

/**
 * Tests the {@link TimeBasedFileNamingAndTriggeringPolicyBase#getArchiveRemover()} method.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getArchiveRemover_11_SBTest {

    @Test
    public void testGetArchiveRemover() {
        // Arrange: create a mock ArchiveRemover
        ArchiveRemover mockRemover = Mockito.mock(ArchiveRemover.class);

        // Create a minimal concrete subclass of the abstract base class.
        // Only the abstract methods need to be implemented.
        TimeBasedFileNamingAndTriggeringPolicyBase<Object> policy =
                new TimeBasedFileNamingAndTriggeringPolicyBase<Object>() {
                    @Override
                    public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
                        return "dummy";
                    }

                    @Override
                    public String getCurrentPeriodsFileName() {
                        return "dummy";
                    }

                    @Override
                    public boolean isTriggeringEvent(File file, Object event) {
                        // For the purpose of this test the triggering logic is irrelevant.
                        return false;
                    }
                };

        // Act: inject the mock ArchiveRemover into the policy instance.
        // Prefer the public setter if it exists; otherwise fall back to reflection on the field.
        try {
            // Try to use a public (or protected) setter if Logback provides one.
            java.lang.reflect.Method setter = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredMethod("setArchiveRemover", ArchiveRemover.class);
            setter.setAccessible(true);
            setter.invoke(policy, mockRemover);
        } catch (NoSuchMethodException e) {
            // No setter – set the private field directly.
            try {
                java.lang.reflect.Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                        .getDeclaredField("archiveRemover");
                field.setAccessible(true);
                field.set(policy, mockRemover);
            } catch (Exception ex) {
                fail("Unable to inject ArchiveRemover via reflection: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while injecting ArchiveRemover: " + e);
        }

        // Assert: the getter should return the same instance that was injected.
        ArchiveRemover retrieved = policy.getArchiveRemover();
        assertSame("The retrieved ArchiveRemover should be the same instance that was set",
                mockRemover, retrieved);
    }
}
