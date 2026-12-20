package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBTest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} that
     * simply returns the stored pattern when {@code doLayout} is called.
     * This allows us to test the {@code setPattern}/{@code getPattern}
     * behaviour without depending on the full Logback classic module.
     */
    private static class DummyHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String doLayout(Object event) {
            // For the purpose of this test we just return the pattern.
            // In a real layout this would format the event according to the pattern.
            return getPattern();
        }
    }

    @Test
    public void testSetPattern() {
        // Arrange – create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        DummyHTMLLayout layout = new DummyHTMLLayout();

        // a mock Context is sufficient – HTMLLayoutBase only stores it
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Act – set a simple pattern and start the layout
        String pattern = "%msg";
        layout.setPattern(pattern);
        layout.start();

        // Assert – the pattern is stored correctly
        assertEquals("Pattern should be stored unchanged", pattern, layout.getPattern());

        // Act – format a dummy event using the layout
        Object dummyEvent = new Object(); // no real data needed for this dummy layout
        String result = layout.doLayout(dummyEvent);

        // Assert – the resulting string contains the pattern (which is what our dummy layout returns)
        assertNotNull("Resulting layout string must not be null", result);
        assertEquals("Result should be exactly the stored pattern", pattern, result);
    }
}
