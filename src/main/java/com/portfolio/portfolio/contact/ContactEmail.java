package com.portfolio.portfolio.contact;

import com.portfolio.portfolio.entity.ContactMessage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.springframework.web.util.HtmlUtils;

/**
 * Version HTML de l'email de contact : tableaux et styles en ligne, seuls fiables dans les messageries.
 * Tout ce que saisit le visiteur est échappé.
 */
final class ContactEmail {

    /** Couleur affichée tant que le motif n'est pas chargé. */
    private static final String BACKGROUND = "#f8fafc";

    private ContactEmail() {
    }

    static String html(ContactMessage message, String siteUrl) {
        String name = message.getFullName();
        String firstName = name.split("\\s+")[0];
        String reply = "mailto:" + encode(message.getEmail()).replace("%40", "@")
                + "?subject=" + encode("Re: " + message.getSubject());
        return """
                <!DOCTYPE html>
                <html lang="fr">
                <head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
                <body style="margin:0;padding:0;background-color:%1$s">
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" bgcolor="%1$s" %2$s>
                <tr><td align="center" style="padding:48px 14px;font-family:Arial,Helvetica,sans-serif">
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="max-width:460px;background-color:#ffffff;border:1px solid #e2e8f0;border-radius:14px;overflow:hidden;text-align:left;color:#0f172a">
                <tr><td style="background-color:#155dfc;color:#ffffff;padding:22px 28px">
                <div style="font-size:12px;letter-spacing:1px;opacity:.85">PORTFOLIO</div>
                <div style="font-size:21px;font-weight:bold;margin-top:6px">Nouveau message</div>
                </td></tr>
                <tr><td style="padding:24px 28px">
                <table role="presentation" cellpadding="0" cellspacing="0"><tr>
                <td width="44" height="44" align="center" style="background-color:#dbeafe;color:#155dfc;border-radius:22px;font-weight:bold">%3$s</td>
                <td style="padding-left:12px"><strong>%4$s</strong><br><span style="color:#64748b;font-size:13px">%5$s</span></td>
                </tr></table>
                <div style="margin:22px 0 8px;font-size:17px;font-weight:bold">%6$s</div>
                <div style="background-color:#f8fafc;border-radius:10px;padding:16px;line-height:1.6;font-size:14px;word-break:break-word">%7$s</div>
                <div style="margin-top:22px"><a href="%8$s" style="display:inline-block;background-color:#155dfc;color:#ffffff;text-decoration:none;padding:12px 22px;border-radius:8px;font-size:14px;font-weight:bold">Répondre à %9$s</a></div>
                </td></tr>
                <tr><td style="border-top:1px solid #e2e8f0;padding:14px 28px;font-size:12px;color:#94a3b8">Envoyé depuis le formulaire de contact</td></tr>
                </table>
                </td></tr>
                </table>
                </body>
                </html>
                """.formatted(
                BACKGROUND,
                pattern(siteUrl),
                escape(initials(name)),
                escape(name),
                escape(message.getEmail()),
                escape(message.getSubject()),
                escape(message.getMessage()).replaceAll("\\R", "<br>"),
                escape(reply),
                escape(firstName));
    }

    /** Les messageries ne chargent une image que depuis une adresse publique en HTTPS. */
    private static String pattern(String siteUrl) {
        if (siteUrl == null || !siteUrl.startsWith("https://")) {
            return "";
        }
        String url = escape(siteUrl.replaceAll("/+$", "") + "/email/motif.png");
        return "background=\"" + url + "\" style=\"background-image:url('" + url + "');background-size:360px 360px\"";
    }

    private static String initials(String name) {
        return Arrays.stream(name.split("\\s+"))
                .limit(2)
                .map(word -> new String(Character.toChars(word.codePointAt(0))))
                .collect(Collectors.joining())
                .toUpperCase();
    }

    private static String escape(String value) {
        return HtmlUtils.htmlEscape(value, "UTF-8");
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
