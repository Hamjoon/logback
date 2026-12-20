package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContentTypeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContentTypeUtil_getSubType_2_STest {

    @Test
    public void testGetSubType() {
        // simple mime type
        assertEquals("html", ContentTypeUtil.getSubType("text/html"));

        // mime type with parameters – the current implementation returns the parameters as‑is
        assertEquals("json; charset=UTF-8", ContentTypeUtil.getSubType("application/json; charset=UTF-8"));

        // upper‑case type and spaces before parameters – parameters are retained
        assertEquals("xml ; version=1.0", ContentTypeUtil.getSubType("APPLICATION/XML ; version=1.0"));

        // null input should yield null
        assertNull(ContentTypeUtil.getSubType(null));

        // missing '/' character – cannot determine subtype
        assertNull(ContentTypeUtil.getSubType("invalidtype"));

        // slash at the end – empty subtype
        assertEquals("", ContentTypeUtil.getSubType("type/"));

        // multiple parameters – all parameters are kept after the subtype
        assertEquals("plain; charset=us-ascii; format=flowed",
                ContentTypeUtil.getSubType("text/plain; charset=us-ascii; format=flowed"));

        // using Hamcrest matcher for readability
        assertThat(ContentTypeUtil.getSubType("image/jpeg"), Matchers.is("jpeg"));
    }
}
