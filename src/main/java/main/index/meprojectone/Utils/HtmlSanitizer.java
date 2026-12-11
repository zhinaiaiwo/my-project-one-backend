package main.index.meprojectone.Utils;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * HTML 清洗工具：健康建议、AI 总结报告都会以 HTML 形式存储并由前端 v-html 渲染，
 * 入库前统一做白名单过滤，防止 XSS。
 */
public final class HtmlSanitizer {

    private static final Safelist RICH_TEXT = Safelist.relaxed()
            .addTags("h1", "h2", "h3", "h4", "h5", "h6", "hr", "div", "s", "del", "ins",
                    "table", "thead", "tbody", "tfoot", "tr", "th", "td", "colgroup", "col")
            .addAttributes(":all", "class")
            .addAttributes("a", "target", "rel")
            .addAttributes("th", "colspan", "rowspan")
            .addAttributes("td", "colspan", "rowspan")
            .addAttributes("col", "span")
            .addProtocols("a", "href", "http", "https", "mailto")
            .addProtocols("img", "src", "http", "https");

    private HtmlSanitizer() {
    }

    /** 清洗健康建议等富文本。 */
    public static String cleanRichText(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        return Jsoup.clean(html, "", RICH_TEXT, outputSettings());
    }

    /** 清洗 AI / 模板生成的报告 HTML。 */
    public static String cleanReport(String html) {
        return cleanRichText(html);
    }

    /** 纯文本字段（标题、备注等）转义。 */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return Jsoup.parse(text).text();
    }

    private static org.jsoup.nodes.Document.OutputSettings outputSettings() {
        return new org.jsoup.nodes.Document.OutputSettings().prettyPrint(false);
    }
}
