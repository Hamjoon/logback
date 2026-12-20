package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_STest {

    /**
     * Verifies that {@link HTMLLayoutBase#start()} correctly initializes the internal
     * {@code Parser} when a valid pattern is supplied and marks the layout as started.
     */
    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract HTMLLayoutBase
        // --------------------------------------------------------------------
        class DummyHTMLLayout extends HTMLLayoutBase<Object> {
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
                return "";
            }

            // HTMLLayoutBase declares this method as abstract; a minimal implementation
            // returning an empty map is sufficient for the test.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return new HashMap<>();
            }
        }

        DummyHTMLLayout layout = new DummyHTMLLayout();

        // supply a minimal, valid pattern
        layout.setPattern("%msg");
        // use a mock Context – the layout only needs a non‑null reference
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        layout.start();

        // --------------------------------------------------------------------
        // Assert – the layout must be started and the internal parser must be set
        // --------------------------------------------------------------------
        assertTrue("Layout should be marked as started after a valid pattern", layout.isStarted());

        // The parser field is declared in HTMLLayoutBase as a protected member.
        // Access it via reflection to verify it has been created.
        Field parserField = HTMLLayoutBase.class.getDeclaredField("patternParser");
        parserField.setAccessible(true);
        Object parserObj = parserField.get(layout);
        assertNotNull("Internal pattern parser must be non‑null after start()", parserObj);
        assertTrue("Internal parser should be of type Parser", parserObj instanceof Parser);
    }
}
