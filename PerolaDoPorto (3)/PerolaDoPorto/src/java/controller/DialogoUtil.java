package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import javax.servlet.http.HttpServletResponse;

public final class DialogoUtil {

    private DialogoUtil() {
    }

    public static void exibir(HttpServletResponse response, String mensagem,
            boolean sucesso, String destino, boolean voltar) throws IOException {
        response.resetBuffer();
        response.setContentType("text/html;charset=UTF-8");

        String tipo = sucesso ? "success" : destino != null ? "info" : "error";
        String titulo = sucesso ? "Tudo certo!"
                : destino != null ? "Aviso" : "Não foi possível concluir";

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"pt-BR\"><head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<link rel=\"stylesheet\" href=\"css/estilo.css\">");
        out.println("<script src=\"js/app-dialog.js\"></script>");
        out.println("</head><body>");
        out.println("<script>");
        out.println("appMessage(" + javascriptString(mensagem) + ", {");
        out.println("title: " + javascriptString(titulo) + ",");
        out.println("type: " + javascriptString(tipo) + ",");
        if (destino != null && !destino.trim().isEmpty()) {
            out.println("redirect: " + javascriptString(destino));
        } else if (voltar) {
            out.println("back: true");
        }
        out.println("});");
        out.println("</script></body></html>");
        out.flush();
    }

    private static String javascriptString(String value) {
        StringBuilder escaped = new StringBuilder("\"");
        if (value != null) {
            for (int i = 0; i < value.length(); i++) {
                char character = value.charAt(i);
                switch (character) {
                    case '\\':
                        escaped.append("\\\\");
                        break;
                    case '"':
                        escaped.append("\\\"");
                        break;
                    case '\n':
                        escaped.append("\\n");
                        break;
                    case '\r':
                        escaped.append("\\r");
                        break;
                    case '\t':
                        escaped.append("\\t");
                        break;
                    case '<':
                        escaped.append("\\u003c");
                        break;
                    case '\u2028':
                        escaped.append("\\u2028");
                        break;
                    case '\u2029':
                        escaped.append("\\u2029");
                        break;
                    default:
                        if (character < 0x20) {
                            escaped.append(String.format(Locale.ROOT, "\\u%04x", (int) character));
                        } else {
                            escaped.append(character);
                        }
                }
            }
        }
        return escaped.append('"').toString();
    }
}
