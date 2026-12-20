package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link HTMLLayoutBase#setCssBuilder(CssBuilder)}.
 */
public class HTMLLayoutBase_setCssBuilder_4_STest {

    @Test
    public void testSetCssBuilder() throws Exception {
        // Use the concrete HTMLLayout (a non‑abstract subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Create a mock CssBuilder
        CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);

        // Invoke the method under test
        layout.setCssBuilder(mockBuilder);

        // Verify that the protected field 'cssBuilder' now holds the mock instance
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object fieldValue = cssBuilderField.get(layout);

        assertSame("The cssBuilder field should be set to the provided instance",
                mockBuilder, fieldValue);
    }
}
