package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class YellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Access the protected method via reflection
        Method method = YellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());

        // The method returns only the numeric ANSI code for yellow foreground ("33")
        assertThat(result, Matchers.equalTo("33"));
    }
}
