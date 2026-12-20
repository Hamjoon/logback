package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for {@link HTMLLayoutBase#start()}.
 */
public class HTMLLayoutBase_start_5_SDTest {

    /**
     * Concrete subclass that exposes the protected {@code head} field,
     * provides a dummy {@code doLayout} implementation and supplies a
     * minimal {@code getDefaultConverterMap} implementation required by
     * {@link HTMLLayoutBase}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        /**
         * Expose the protected {@code head} field for assertions.
         */
        Converter<Object> getHead() {
            return this.head;
        }

        /**
         * Provide a minimal default converter map so the abstract method is
         * satisfied. An empty map is sufficient for the purposes of this test.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testStart() {
        // Arrange: create layout, mock a Context and set a simple pattern
        TestHTMLLayout layout = new TestHTMLLayout();
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.setPattern("%msg");               // a valid pattern that will be parsed

        // Act: start the layout
        layout.start();

        // Assert: layout must be marked as started
        assertTrue("Layout should be started after start()", layout.isStarted());

        // The converter chain (head) must have been created
        assertNotNull("Converter chain (head) must not be null after start()", layout.getHead());

        // The first converter should be a MessageConverter (or a subclass thereof)
        // We check the simple class name contains "Message" to avoid a hard dependency on the exact class.
        String headClassName = layout.getHead().getClass().getSimpleName();
        assertThat("First converter should be a message converter", headClassName,
                Matchers.containsString("Message"));
    }
}
