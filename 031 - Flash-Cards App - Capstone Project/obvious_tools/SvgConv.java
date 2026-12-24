import com.android.ide.common.vectordrawable.Svg2Vector;
import java.io.FileOutputStream;
import java.nio.file.Path;

// Usage: java -cp ../special_tools/.age/classes.jar SvgConv.java <in.svg> <out.xml> ... (pairs)
public class SvgConv {
    public static void main(String[] a) throws Exception {
        for (int i = 0; i < a.length; i += 2) {
            try (FileOutputStream out = new FileOutputStream(a[i + 1])) {
                String err = Svg2Vector.parseSvgToXml(Path.of(a[i]), out);
                if (err != null && !err.isEmpty()) System.err.println(a[i] + ": " + err);
            }
        }
    }
}
