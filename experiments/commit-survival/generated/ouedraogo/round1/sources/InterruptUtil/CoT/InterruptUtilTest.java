package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Ensure the current thread is not interrupted before each test
        Thread.interrupted();

        // Create mocks for Context and its StatusManager (required by ContextAwareBase)
        mockStatusManager = Mockito.mock(StatusManager.class);
        mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @After
    public void tearDown() {
        // Clear any interrupt flag that a test may have left set
        Thread.interrupted();
    }

    /**
     * Verify that the constructor captures the interrupt flag state correctly
     * when the thread is already interrupted.
     */
    @Test
    public void testConstructorCapturesPreviouslyInterruptedTrue() {
        // Arrange: set interrupt flag before construction
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Act
        InterruptUtil iu = new InterruptUtil(mockContext);

        // Assert: the internal flag must be true (indirectly verified by behaviour)
        // maskInterruptFlag should clear the flag because it thinks it was previously interrupted
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that the constructor captures the interrupt flag state correctly
     * when the thread is NOT interrupted.
     */
    @Test
    public void testConstructorCapturesPreviouslyInterruptedFalse() {
        // Pre‑condition: thread must NOT be interrupted
        assertFalse(Thread.currentThread().isInterrupted());

        // Act
        InterruptUtil iu = new InterruptUtil(mockContext);

        // Assert: maskInterruptFlag must NOT clear the flag (it is already clear)
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread was previously interrupted, maskInterruptFlag must clear it.
     */
    @Test
    public void testMaskInterruptFlagClearsWhenPreviouslyInterrupted() {
        // Arrange
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());
        InterruptUtil iu = new InterruptUtil(mockContext);

        // Act
        iu.maskInterruptFlag();

        // Assert
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread was NOT previously interrupted, maskInterruptFlag must leave the flag untouched.
     */
    @Test
    public void testMaskInterruptFlagDoesNotClearWhenNotPreviouslyInterrupted() {
        // Arrange
        assertFalse(Thread.currentThread().isInterrupted());
        InterruptUtil iu = new InterruptUtil(mockContext);

        // Act
        iu.maskInterruptFlag();

        // Assert
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread was previously interrupted, unmaskInterruptFlag must restore the interrupt flag.
     */
    @Test
    public void testUnmaskInterruptFlagRestoresInterruptWhenPreviouslyInterrupted() {
        // Arrange
        Thread.currentThread().interrupt(); // set before construction
        InterruptUtil iu = new InterruptUtil(mockContext);
        // mask clears it
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Act
        iu.unmaskInterruptFlag();

        // Assert
        assertTrue(Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread was NOT previously interrupted, unmaskInterruptFlag must NOT set the flag.
     */
    @Test
    public void testUnmaskInterruptFlagDoesNotSetWhenNotPreviouslyInterrupted() {
        // Arrange
        assertFalse(Thread.currentThread().isInterrupted());
        InterruptUtil iu = new InterruptUtil(mockContext);

        // Act
        iu.unmaskInterruptFlag();

        // Assert
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that a SecurityException thrown by Thread.interrupt() is caught
     * and does not propagate.
     */
    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() {
        // Install a SecurityManager that forbids interrupt()
        SecurityManager originalSecurityManager = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }

            @Override
            public void checkAccess(Thread t) {
                // Throw SecurityException for any attempt to interrupt the current thread
                if (t == Thread.currentThread()) {
                    throw new SecurityException("Interrupt not allowed by test security manager");
                }
            }
        });

        try {
            // Arrange: thread is interrupted before construction so the util thinks it was previously interrupted
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted());

            InterruptUtil iu = new InterruptUtil(mockContext);
            // mask will clear the flag
            iu.maskInterruptFlag();
            assertFalse(Thread.currentThread().isInterrupted());

            // Act: unmask should attempt to set the flag, hit SecurityException, and swallow it
            iu.unmaskInterruptFlag();

            // Assert: after the call the interrupt flag must still be false (exception prevented setting)
            assertFalse(Thread.currentThread().isInterrupted());
        } finally {
            // Restore original security manager and clear any possible interrupt flag
            System.setSecurityManager(originalSecurityManager);
            Thread.interrupted();
        }
    }

    /**
     * Public API summary (generated for reference):
     *
     * - InterruptUtil(Context context)
     * - void maskInterruptFlag()
     * - void unmaskInterruptFlag()
     */
}
