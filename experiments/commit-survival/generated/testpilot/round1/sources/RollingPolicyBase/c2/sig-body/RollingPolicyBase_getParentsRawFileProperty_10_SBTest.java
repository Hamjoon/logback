package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_SBTest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Arrange: create a mock FileAppender that returns a known raw file property
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        String expectedRawFile = "logs/app.log";
        Mockito.when(mockAppender.rawFileProperty()).thenReturn(expectedRawFile);

        // Create a concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase<Object> rollingPolicy = new RollingPolicyBase<Object>() {
            // No additional behavior needed for this test
        };
        // Inject the mock parent
        rollingPolicy.setParent(mockAppender);

        // Act: invoke the method under test
        String actualRawFile = rollingPolicy.getParentsRawFileProperty();

        // Assert: the returned value should match the mock's rawFileProperty()
        assertEquals("The raw file property returned by the parent should be propagated.", expectedRawFile, actualRawFile);
        // Verify that the mock's method was indeed called
        Mockito.verify(mockAppender, Mockito.times(1)).rawFileProperty();
    }
}
