import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemsReportGeneratorTest {
    @TempDir
    Path tempDirectory;

    @Test
    void escapesHtmlValuesAndSupportsEmptyText() throws Exception {
        StoredDeclarationItem item = new StoredDeclarationItem(
                "MD-<&>", 1, "<script>& \"тест\"", "8471", 12.0, 2.5, "");
        Path report = tempDirectory.resolve("report.html");

        new ItemsReportGenerator().generate(List.of(item), report);
        String html = Files.readString(report);

        assertTrue(html.contains("MD-&lt;&amp;&gt;"));
        assertTrue(html.contains("&lt;script&gt;&amp; &quot;тест&quot;"));
        assertTrue(html.contains("<td></td>"));
    }

    @Test
    void rendersEmptyItemsMessage() throws Exception {
        Path report = tempDirectory.resolve("empty.html");

        new ItemsReportGenerator().generate(List.of(), report);
        String html = Files.readString(report);

        assertTrue(html.contains("Позицій не знайдено."));
        assertFalse(html.contains("<tbody"));
    }
}
