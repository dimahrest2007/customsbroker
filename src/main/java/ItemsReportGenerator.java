import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ItemsReportGenerator {
    public void generate(List<StoredDeclarationItem> items, Path outputPath) {
        if (items == null) {
            throw new IllegalArgumentException("Набір товарних позицій не може бути порожнім посиланням.");
        }
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html>\n<html lang=\"uk\">\n<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<title>Звіт про товарні позиції</title>\n");
        html.append("<style>table{border-collapse:collapse}th,td{border:1px solid #777;padding:6px}</style>\n");
        html.append("</head>\n<body>\n");
        html.append("<h1>Звіт про товарні позиції</h1>\n");
        if (items.isEmpty()) {
            html.append("<p>Позицій не знайдено.</p>\n");
        } else {
            html.append("<table>\n<thead><tr>")
                    .append("<th>Номер декларації</th>")
                    .append("<th>Номер позиції</th>")
                    .append("<th>Опис</th>")
                    .append("<th>Код товару</th>")
                    .append("<th>Вартість</th>")
                    .append("<th>Вага, кг</th>")
                    .append("<th>Країна походження</th>")
                    .append("</tr></thead>\n<tbody>\n");
            for (StoredDeclarationItem item : items) {
                html.append("<tr>")
                        .append("<td>").append(escape(item.getDeclarationNumber())).append("</td>")
                        .append("<td>").append(item.getItemNumber()).append("</td>")
                        .append("<td>").append(escape(item.getDescription())).append("</td>")
                        .append("<td>").append(escape(item.getCommodityCode())).append("</td>")
                        .append("<td>").append(item.getInvoiceValue()).append("</td>")
                        .append("<td>").append(item.getNetWeightKg()).append("</td>")
                        .append("<td>").append(escape(item.getOriginCountry())).append("</td>")
                        .append("</tr>\n");
            }
            html.append("</tbody>\n</table>\n");
        }
        html.append("</body>\n</html>\n");
        try {
            Files.createDirectories(outputPath.toAbsolutePath().getParent());
            Files.writeString(outputPath, html.toString(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("Не вдалося створити HTML-звіт: " + ex.getMessage(), ex);
        }
    }

    public String escapeHtml(String value) {
        return escape(value);
    }

    private String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
