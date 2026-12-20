package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_append_3_STest {

    /**
     * Verifies that the protected {@code append(E)} method formats the supplied event
     * using the configured {@link Layout} and stores the resulting string in the
     * internal list.
     */
    @Test
    public void testAppend() {
        // --- arrange ---------------------------------------------------------
        // a mock layout that simply prefixes the event with "formatted:"
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString()))
               .thenAnswer(invocation -> "formatted:" + invocation.getArgument(0));

        // a concrete subclass that exposes the protected append method
        class TestableStringListAppender extends StringListAppender<String> {
            void publicAppend(String e) {
                super.append(e);
            }

            List<String> getCaptured() {
                return super.getStringList();
            }
        }

        TestableStringListAppender appender = new TestableStringListAppender();
        appender.setLayout(mockLayout);
        appender.start(); // required by AppenderBase

        // --- act -------------------------------------------------------------
        appender.publicAppend("hello-world");

        // --- assert ----------------------------------------------------------
        List<String> captured = appender.getCaptured();
        assertEquals("Exactly one entry should have been captured", 1, captured.size());
        assertEquals("The entry must be the layout's output", "formatted:hello-world", captured.get(0));
    }
}
