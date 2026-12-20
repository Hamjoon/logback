package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringListAppender#getLayout()}.
 */
public class StringListAppender_getLayout_4_SBTest {

    @Test
    public void testGetLayout() {
        // Create the appender instance (type parameter can be any Object, use String for simplicity)
        StringListAppender<String> appender = new StringListAppender<>();

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        Layout<String> returnedLayout = appender.getLayout();
        assertThat("Returned layout should be the same instance that was set",
                returnedLayout, sameInstance(mockLayout));

        // Additionally, ensure that the returned layout is not a different mock
        Layout<String> anotherMock = Mockito.mock(Layout.class);
        assertThat("Returned layout should not equal a different mock", returnedLayout, not(sameInstance(anotherMock)));
    }
}
