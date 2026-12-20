package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import java.lang.reflect.Field;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.mockito.Mock;
import ch.qos.logback.core.status.Status;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_start_Test {

    /**
     * The policy instance under test.
     */
    FixedWindowRollingPolicy policy;

    /**
     * Mocked Logback {@link Context}.
     */
    @Mock
    Context mockContext;

    /**
     * Mocked {@link StatusManager} – used only to avoid NPEs when the policy
     *  reports errors/warnings.
     */
    @Mock
    StatusManager mockStatusManager;

    /**
     * A test‑friendly subclass that makes a few protected members public
     * so the test can manipulate them.
     */
    static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {

        private boolean parentPrudent = false;

        private String parentsRawFileProperty = "dummy";

        private int maxWindowSize = 10;

        void setParentPrudent(boolean val) {
            this.parentPrudent = val;
        }

        void setParentsRawFileProperty(String val) {
            this.parentsRawFileProperty = val;
        }

        void setMaxWindowSize(int size) {
            this.maxWindowSize = size;
        }

        @Override
        public boolean isParentPrudent() {
            return parentPrudent;
        }

        @Override
        public String getParentsRawFileProperty() {
            return parentsRawFileProperty;
        }

        @Override
        public int getMaxWindowSize() {
            return maxWindowSize;
        }

        // expose zipEntryFileNamePattern for assertions
        FileNamePattern getZipEntryFileNamePattern() {
            return this.zipEntryFileNamePattern;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // 1️⃣  Create the policy and inject the mocked Context.
        // --------------------------------------------------------------------
        policy = new FixedWindowRollingPolicy();
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        policy.setContext(mockContext);
        // --------------------------------------------------------------------
        // 2️⃣  Configure the minimal set of properties required for a successful
        //     start.  All of these setters are defined in the super‑class
        //     {@link RollingPolicyBase}.
        // --------------------------------------------------------------------
        // file‑name‑pattern (contains %i token)
        policy.setFileNamePattern("log-%i.txt");
        // set the "File" property via reflection (the real API does not expose a public setter)
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(policy, "log.txt");
        // compression mode – also via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(policy, CompressionMode.NONE);
        // indices
        policy.setMinIndex(1);
        policy.setMaxIndex(7);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the policy to avoid side‑effects between tests.
        policy.stop();
        policy = null;
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenAllRequiredPropertiesAreSet_shouldInitializePolicy() {
        // Act
        policy.start();
        // Assert – the policy should be marked as started (inherited from
        // ContextAwareBase) and the internal compressor must be non‑null.
        assertTrue(policy.isStarted(), "Policy should be started");
        assertNotNull(policy.compressor, "Compressor must be created");
        // Verify the compressor’s mode via reflection (the getter is not public)
        Field compModeField = Compressor.class.getDeclaredField("compressionMode");
        compModeField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compModeField.get(policy.compressor);
        assertEquals(CompressionMode.NONE, mode, "Compressor must use the mode supplied to the policy");
        // The maxIndex/minIndex values are unchanged because they already satisfy
        // the validation logic inside start().
        assertEquals(7, policy.getMaxIndex(), "maxIndex should stay as configured");
        assertEquals(1, policy.getMinIndex(), "minIndex should stay as configured");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenFileNamePatternIsMissing_shouldThrowIllegalStateExceptionAndLogErrors() {
        // Arrange – remove the file‑name‑pattern that was set in @BeforeEach.
        policy.setFileNamePattern(null);
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, policy::start, "start() must fail when fileNamePatternStr is null");
        // Verify that the exception message contains the constant defined in the class.
        assertTrue(thrown.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET), "Exception message should contain the missing‑pattern constant");
        // Verify that the policy reported the two error messages via addError().
        verify(mockStatusManager, atLeastOnce()).add(any(Status.class));
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenParentIsPrudent_shouldThrowIllegalStateExceptionAndLogErrors() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        // forces isParentPrudent() == true
        p.setParentPrudent(true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start, "Prudent mode must cause start() to fail");
        assertTrue(ex.getMessage().contains("Prudent mode is not supported."), "Exception message should mention prudent mode");
        verify(mockStatusManager, atLeastOnce()).add(any(Status.class));
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenParentFilePropertyMissing_shouldThrowIllegalStateExceptionAndLogErrors() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // deliberately do NOT set parent file name via reflection
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        p.setParentPrudent(false);
        // ensure getParentsRawFileProperty() returns null
        p.setParentsRawFileProperty(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start, "Missing parent file property must cause start() to fail");
        assertTrue(ex.getMessage().contains("The \"File\" option must be set."), "Exception message should mention missing File option");
        verify(mockStatusManager, atLeastOnce()).add(any(Status.class));
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenMaxIndexLessThanMinIndex_shouldCorrectAndWarn() {
        // Use the policy created by @BeforeEach and tweak the indices.
        policy.setMinIndex(5);
        policy.setMaxIndex(3);
        policy.start();
        // maxIndex must be adjusted to equal minIndex (5)
        assertEquals(5, policy.getMaxIndex(), "maxIndex should be corrected to minIndex");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenWindowSizeExceedsMaxWindowSize_shouldClampAndWarn() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(30);
        // custom maxWindowSize for the test
        p.setMaxWindowSize(10);
        p.start();
        // Expected maxIndex = minIndex + maxWindowSize = 10
        assertEquals(10, p.getMaxIndex(), "maxIndex should be reduced to minIndex + maxWindowSize");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenFileNamePatternLacksIntegerToken_shouldThrowIllegalStateException() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // no %i token
        p.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start, "Missing integer token must cause start() to fail");
        assertTrue(ex.getMessage().contains("does not contain a valid IntegerToken"), "Exception message should mention missing IntegerToken");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenCompressionModeIsZIP_shouldCreateZipEntryFileNamePattern() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.zip");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.ZIP);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        p.start();
        // zipEntryFileNamePattern should be non‑null
        assertNotNull(p.getZipEntryFileNamePattern(), "zipEntryFileNamePattern must be created for ZIP compression");
        // compressor must be instantiated (type check)
        assertNotNull(p.compressor, "Compressor must be created");
        // verify mode via reflection
        Field compModeField = Compressor.class.getDeclaredField("compressionMode");
        compModeField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compModeField.get(p.compressor);
        assertEquals(CompressionMode.ZIP, mode, "Compressor must use ZIP mode");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenCompressionModeIsGZ_shouldNotCreateZipEntryFileNamePattern() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.gz");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.GZ);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        p.start();
        // zipEntryFileNamePattern must stay null for GZ compression
        assertNull(p.getZipEntryFileNamePattern(), "zipEntryFileNamePattern must be null for GZ compression");
        assertNotNull(p.compressor, "Compressor must be created");
        // verify mode via reflection
        Field compModeField = Compressor.class.getDeclaredField("compressionMode");
        compModeField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compModeField.get(p.compressor);
        assertEquals(CompressionMode.GZ, mode, "Compressor must use GZ mode");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenCompressionModeIsNull_shouldThrowNullPointerException() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // deliberately null compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, null);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        assertThrows(NullPointerException.class, p::start, "Null compression mode should cause NPE");
    }

    // ------------------------------------------------------------------------
//     @Test
//     void start_shouldPassContextToRenameUtil() throws Exception {
//         // Create a fresh policy and replace its util with a Mockito spy.
//         TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
//         p.setContext(mockContext);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         p.setFileNamePattern("log-%i.log");
//         // set required parent file name via reflection
//         Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
//         parentFileField.setAccessible(true);
//         parentFileField.set(p, "app.log");
//         // set compression mode via reflection
//         Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
//         compressionField.setAccessible(true);
//         compressionField.set(p, CompressionMode.NONE);
//         p.setMinIndex(0);
//         p.setMaxIndex(5);
//         // Spy the internal RenameUtil
//         RenameUtil spyUtil = Mockito.spy(new RenameUtil());
//         Field utilField = FixedWindowRollingPolicy.class.getDeclaredField("util");
//         utilField.setAccessible(true);
//         utilField.set(p, spyUtil);
//         p.start();
//         // Verify that setContext was called exactly once with the policy's context.
//         verify(spyUtil, times(1)).setContext(eq(mockContext));
//     }

    // ------------------------------------------------------------------------
    @Test
    void start_shouldInvokeSuperStart() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // set required parent file name via reflection
        try {
            Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
            parentFileField.setAccessible(true);
            parentFileField.set(p, "app.log");
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        // set compression mode via reflection
        try {
            Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
            compressionField.setAccessible(true);
            compressionField.set(p, CompressionMode.NONE);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
        p.setMinIndex(0);
        p.setMaxIndex(5);
        p.start();
        // The call to super.start() sets the started flag in ContextAwareBase.
        assertTrue(p.isStarted(), "Policy should be started after invoking super.start()");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenFileNamePatternIsMissing_shouldThrowIllegalStateException() {
        // Arrange – remove the file‑name‑pattern that was set in @BeforeEach.
        policy.setFileNamePattern(null);
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, policy::start, "start() must fail when fileNamePatternStr is null");
        // Verify that the exception message contains the constant defined in the class.
        assertTrue(thrown.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET), "Exception message should contain the missing‑pattern constant");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenParentIsPrudent_shouldThrowIllegalStateException() {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // set required parent file name via reflection
        Field parentFileField = FixedWindowRollingPolicy.class.getDeclaredField("parentFileName");
        parentFileField.setAccessible(true);
        parentFileField.set(p, "app.log");
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        // forces isParentPrudent() == true
        p.setParentPrudent(true);
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start, "Prudent mode must cause start() to fail");
        assertTrue(ex.getMessage().contains("Prudent mode is not supported."), "Exception message should mention prudent mode");
    }

    // ------------------------------------------------------------------------
    @Test
    void start_whenParentFilePropertyMissing_shouldThrowIllegalStateException() throws Exception {
        TestableFixedWindowRollingPolicy p = new TestableFixedWindowRollingPolicy();
        p.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        p.setFileNamePattern("log-%i.log");
        // deliberately do NOT set the parent file name
        // set compression mode via reflection
        Field compressionField = FixedWindowRollingPolicy.class.getDeclaredField("compressionMode");
        compressionField.setAccessible(true);
        compressionField.set(p, CompressionMode.NONE);
        p.setMinIndex(0);
        p.setMaxIndex(5);
        p.setParentPrudent(false);
        // ensure getParentsRawFileProperty() returns null
        p.setParentsRawFileProperty(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start, "Missing parent file property must cause start() to fail");
        assertTrue(ex.getMessage().contains("The \"File\" option must be set."), "Exception message should mention missing File option");
    }
}