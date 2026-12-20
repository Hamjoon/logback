package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Transform_appendEscapingCDATA_3_STest {

    @Test
    public void testAppendEscapingCDATA() {
        // Simple string without CDATA terminator should be copied unchanged
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "simple text");
        assertThat(sb1.toString(), Matchers.equalTo("simple text"));

        // String containing one CDATA terminator should be escaped correctly
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "foo]]>bar");
        // Expected: the "]]>" is replaced with "]]>]]&gt;<![CDATA["
        assertThat(sb2.toString(), Matchers.equalTo("foo]]>]]&gt;<![CDATA[bar"));

        // String containing multiple CDATA terminators should have each escaped
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "start]]>middle]]>end");
        // Expected: each "]]>" becomes "]]>]]&gt;<![CDATA["
        assertThat(sb3.toString(),
                Matchers.equalTo("start]]>]]&gt;<![CDATA[middle]]>]]&gt;<![CDATA[end"));
    }
}
