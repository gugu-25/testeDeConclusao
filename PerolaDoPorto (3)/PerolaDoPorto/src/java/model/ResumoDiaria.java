package model;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ResumoDiaria {

    private ResumoDiaria() {
    }

    public static String descricao(ArrayList<DiariaQuarto> quartos) {
        if (quartos == null || quartos.isEmpty()) {
            return "Sem quartos vinculados";
        }

        Map<String, ArrayList<Integer>> quartosPorTipo = new LinkedHashMap<>();
        int quantidadeQuartos = 0;
        for (DiariaQuarto item : quartos) {
            if (item == null || item.getQuarto() == null) {
                continue;
            }
            String tipo = TarifaQuarto.nomePorTipo(item.getQuarto().getTipo());
            ArrayList<Integer> numeros = quartosPorTipo.get(tipo);
            if (numeros == null) {
                numeros = new ArrayList<>();
                quartosPorTipo.put(tipo, numeros);
            }
            numeros.add(item.getQuarto().getNumero());
            quantidadeQuartos++;
        }

        if (quantidadeQuartos == 0) {
            return "Sem quartos vinculados";
        }
        if (quantidadeQuartos == 1) {
            return "Quarto " + quartosPorTipo.keySet().iterator().next();
        }

        StringBuilder descricao = new StringBuilder("Quartos: ");
        for (Map.Entry<String, ArrayList<Integer>> grupo : quartosPorTipo.entrySet()) {
            if (descricao.length() > "Quartos: ".length()) {
                descricao.append("; ");
            }
            descricao.append(grupo.getKey()).append(" (");
            for (int i = 0; i < grupo.getValue().size(); i++) {
                if (i > 0) {
                    descricao.append(", ");
                }
                descricao.append(grupo.getValue().get(i));
            }
            descricao.append(")");
        }
        if (descricao.length() <= 100) {
            return descricao.toString();
        }

        StringBuilder descricaoCompacta = new StringBuilder("Quartos: ");
        for (Map.Entry<String, ArrayList<Integer>> grupo : quartosPorTipo.entrySet()) {
            if (descricaoCompacta.length() > "Quartos: ".length()) {
                descricaoCompacta.append("; ");
            }
            descricaoCompacta.append(grupo.getKey())
                    .append(" (")
                    .append(grupo.getValue().size())
                    .append(" quartos)");
        }
        return descricaoCompacta.toString();
    }

    public static double valorPorNoite(ArrayList<DiariaQuarto> quartos) {
        double valor = 0;
        if (quartos != null) {
            for (DiariaQuarto item : quartos) {
                if (item != null) {
                    valor += item.getValorAtual();
                }
            }
        }
        return arredondar(valor);
    }

    public static double valorTotal(ArrayList<DiariaQuarto> quartos) {
        double valor = 0;
        if (quartos != null) {
            for (DiariaQuarto item : quartos) {
                if (item != null) {
                    valor += item.getValorAtual() * calcularNoites(item.getCheckIn(), item.getCheckOut());
                }
            }
        }
        return arredondar(valor);
    }

    private static long calcularNoites(Date checkIn, Date checkOut) {
        if (checkIn == null || checkOut == null) {
            return 0;
        }
        long noites = ChronoUnit.DAYS.between(
                new java.sql.Date(checkIn.getTime()).toLocalDate(),
                new java.sql.Date(checkOut.getTime()).toLocalDate());
        return Math.max(0, noites);
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
