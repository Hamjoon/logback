package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 tests for {@link RollingPolicyBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge cases for {@code setFileNamePattern} and the protected
 *       {@code determineCompressionMode} logic</li>
 *   <li>Exception scenarios (e.g. NPE when parent is not set)</li>
 * </ul>
 *
 * A tiny concrete subclass {@code TestRollingPolicy} is defined inside the test
 * file because {@code RollingPolicyBase} is abstract.  The subclass only
 * implements the two abstract methods required by {@link RollingPolicy} so that
 * the base‑class functionality can be exercised.
 */
public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase}.  It simply
     * returns fixed values for the abstract methods; the implementation is
     * irrelevant for the tests that target the base class.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return "active.log";
        }

        /** expose the protected {@code determineCompressionMode} for testing */
        public void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    private TestRollingPolicy policy;

    @Before
    public void setUp() {
        policy = new TestRollingPolicy();
    }

    /* ------------------------------------------------------------
     *  1.  Basic public‑method tests
     * ------------------------------------------------------------ */

    @Test
    public void testSetAndGetFileNamePattern() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);
        assertEquals(pattern, policy.getFileNamePattern());
    }

    @Test
    public void testGetCompressionMode_DefaultIsNone() {
        // default value set in field declaration
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testStartAndIsStarted() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testSetParent_AndIsParentPrudent() {
        // use a Mockito mock – FileAppender is a concrete class, so mocking is allowed
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.isPrudent()).thenReturn(true);
        Mockito.when(mockAppender.rawFileProperty()).thenReturn("someRawFile");

        policy.setParent(mockAppender);

        assertTrue(policy.isParentPrudent());
        assertEquals("someRawFile", policy.getParentsRawFileProperty());

        // change the mock behaviour and verify the policy reflects it
        Mockito.when(mockAppender.isPrudent()).thenReturn(false);
        assertFalse(policy.isParentPrudent());
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudent_WithoutParent_ShouldThrowNPE() {
        // parent not set – the implementation directly dereferences the field
        policy.isParentPrudent();
    }

    @Test(expected = NullPointerException.class)
    public void testGetParentsRawFileProperty_WithoutParent_ShouldThrowNPE() {
        policy.getParentsRawFileProperty();
    }

    /* ------------------------------------------------------------
     *  2.  Edge‑case tests for compression mode detection
     * ------------------------------------------------------------ */

    @Test
    public void testDetermineCompressionMode_GzExtension() {
        policy.setFileNamePattern("logs/app.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_ZipExtension() {
        policy.setFileNamePattern("logs/app.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_NoCompressionExtension() {
        policy.setFileNamePattern("logs/app.log");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_UpperCaseExtension() {
        // The implementation uses String#endsWith which is case‑sensitive
        policy.setFileNamePattern("logs/app.log.GZ");
        policy.invokeDetermineCompressionMode();
        // Expected: falls back to NONE because ".GZ" does not match ".gz"
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_EmptyPattern() {
        policy.setFileNamePattern("");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineCompressionMode_NullPattern_ShouldThrowNPE() {
        // Directly set the internal field to null to simulate a null pattern
        // (the public setter does not allow null checking)
        policy.fileNamePatternStr = null;
        policy.invokeDetermineCompressionMode();
    }

    /* ------------------------------------------------------------
     *  3.  Additional sanity checks
     * ------------------------------------------------------------ */

    @Test
    public void testMultipleStartStopCallsAreIdempotent() {
        policy.start();
        assertTrue(policy.isStarted());

        // calling start again must keep the state true
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        // calling stop again must keep the state false
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testSetFileNamePattern_OverwritePreviousValue() {
        policy.setFileNamePattern("first-pattern.log");
        assertThat(policy.getFileNamePattern(), is("first-pattern.log"));

        policy.setFileNamePattern("second-pattern.log.gz");
        assertThat(policy.getFileNamePattern(), is("second-pattern.log.gz"));
        // after overwriting, compression mode must still be NONE until
        // determineCompressionMode() is invoked
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }
}
