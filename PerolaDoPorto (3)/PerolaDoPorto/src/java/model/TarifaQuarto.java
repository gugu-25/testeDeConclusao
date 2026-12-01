package model;

public final class TarifaQuarto {

    private TarifaQuarto() {
    }

    public static double valorPorTipo(int tipo) {
        switch (tipo) {
            case 1:
                return 150.00;
            case 2:
                return 220.00;
            case 3:
                return 300.00;
            default:
                throw new IllegalArgumentException("Tipo de quarto inválido: " + tipo);
        }
    }

    public static String nomePorTipo(int tipo) {
        switch (tipo) {
            case 1:
                return "Standard";
            case 2:
                return "Luxo";
            case 3:
                return "Suíte";
            default:
                throw new IllegalArgumentException("Tipo de quarto inválido: " + tipo);
        }
    }
}
