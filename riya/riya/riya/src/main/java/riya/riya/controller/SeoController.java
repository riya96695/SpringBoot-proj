package riya.riya.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Generates dynamic XML sitemap and robots.txt for search engine indexing.
 */
@RestController
public class SeoController {

    private static final List<SitemapEntry> PUBLIC_ROUTES = List.of(
            new SitemapEntry("/", "weekly", "1.0"),
            new SitemapEntry("/estimator", "weekly", "0.9"),
            new SitemapEntry("/enquiry", "weekly", "0.9"),
            new SitemapEntry("/track", "weekly", "0.8"),
            new SitemapEntry("/projects", "weekly", "0.8"),
            new SitemapEntry("/about", "monthly", "0.7"),
            new SitemapEntry("/faq", "monthly", "0.7")
    );

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap(HttpServletRequest request) {
        String baseUrl = resolveBaseUrl(request);
        String today = LocalDate.now().toString();

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (SitemapEntry entry : PUBLIC_ROUTES) {
            xml.append("  <url>\n");
            xml.append("    <loc>").append(escapeXml(baseUrl + entry.path())).append("</loc>\n");
            xml.append("    <lastmod>").append(today).append("</lastmod>\n");
            xml.append("    <changefreq>").append(entry.changeFreq()).append("</changefreq>\n");
            xml.append("    <priority>").append(entry.priority()).append("</priority>\n");
            xml.append("  </url>\n");
        }
        xml.append("</urlset>\n");
        return xml.toString();
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots(HttpServletRequest request) {
        String baseUrl = resolveBaseUrl(request);
        return """
                User-agent: *
                Allow: /
                Disallow: /admin/
                Disallow: /api/admin/
                Disallow: /h2-console/
                Sitemap: %s/sitemap.xml
                """.formatted(baseUrl);
    }

    private static String resolveBaseUrl(HttpServletRequest request) {
        return ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(request.getContextPath())
                .replaceQuery(null)
                .build()
                .toUriString();
    }

    private static String escapeXml(String input) {
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private record SitemapEntry(String path, String changeFreq, String priority) {
    }
}
