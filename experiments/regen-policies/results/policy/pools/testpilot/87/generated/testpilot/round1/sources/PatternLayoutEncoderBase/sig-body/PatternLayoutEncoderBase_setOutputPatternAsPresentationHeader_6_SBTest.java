package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should:
 * <ul>
 *   <li>set the {@code outputPatternAsHeader} flag</li>
 *   <li>emit a WARN status indicating the deprecation</li>
 * </ul>
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBTest {

    /**
     * Concrete subclass exposing the protected {@code outputPatternAsHeader} field.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        // expose the protected flag for assertions
        boolean isOutputPatternAsHeader() {
            return this.outputPatternAsHeader;
        }

        // Minimal required overrides – they are not used in this test
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Arrange: encoder with a mocked Context/StatusManager
        TestEncoder encoder = new TestEncoder();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        encoder.setContext(mockContext);

        // Act: invoke the deprecated setter
        encoder.setOutputPatternAsPresentationHeader(true);

        // Assert 1: the internal flag is updated
        assertTrue("outputPatternAsHeader should be true after setter call", encoder.isOutputPatternAsHeader());

        // Assert 2: a WARN status containing the deprecation message was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("The status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertThat("The warning message should mention the deprecated property",
                capturedStatus.getMessage(),
                containsString("[outputPatternAsPresentationHeader] property is deprecated"));
    }
}
