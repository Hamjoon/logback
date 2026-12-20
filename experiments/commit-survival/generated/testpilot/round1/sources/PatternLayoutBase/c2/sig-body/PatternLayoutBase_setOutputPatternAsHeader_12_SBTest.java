package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // simple pass‑through layout – not relevant for this test
                return event;
            }
        };
        // supply a minimal context required for start()
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setPattern("%msg");
        layout.setOutputPatternAsHeader(true);
        layout.start();

        // when the flag is true the header should be the pattern string
        assertEquals("%msg", layout.getHeader());

        layout.stop();

        // repeat with the flag set to false – header must be null
        PatternLayoutBase<String> layout2 = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }
        };
        layout2.setContext(new ContextBase());
        layout2.setPattern("%msg");
        layout2.setOutputPatternAsHeader(false);
        layout2.start();

        assertNull(layout2.getHeader());

        layout2.stop();
    }
}
