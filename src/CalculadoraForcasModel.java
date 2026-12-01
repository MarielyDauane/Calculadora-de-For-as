import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CalculadoraForcasModel {

    // Representa um vetor de força individual
    public static class Forca {
        private final double modulo;
        private final double anguloGraus;

        public Forca(double modulo, double anguloGraus) {
            if (modulo <= 0) {
                throw new IllegalArgumentException("O módulo da força deve ser maior que zero.");
            }
            this.modulo = modulo;
            this.anguloGraus = ((anguloGraus % 360) + 360) % 360;
        }

        public double getModulo() {
            return modulo;
        }

        public double getAnguloGraus() {
            return anguloGraus;
        }

        public double getFx() {
            return modulo * Math.cos(Math.toRadians(anguloGraus));
        }

        public double getFy() {
            return modulo * Math.sin(Math.toRadians(anguloGraus));
        }

        public String getQuadranteOuEixo() {
            return determinarQuadrante(anguloGraus);
        }
    }

    // Representa o resultado consolidado do sistema
    public static class ResultadoSistema {
        private final double somaFx;
        private final double somaFy;
        private final double moduloResultante;
        private final double anguloResultante;
        private final String quadranteOuEixo;

        public ResultadoSistema(double somaFx, double somaFy, double moduloResultante, double anguloResultante, String quadranteOuEixo) {
            this.somaFx = somaFx;
            this.somaFy = somaFy;
            this.moduloResultante = moduloResultante;
            this.anguloResultante = anguloResultante;
            this.quadranteOuEixo = quadranteOuEixo;
        }

        public double getSomaFx() { return somaFx; }
        public double getSomaFy() { return somaFy; }
        public double getModuloResultante() { return moduloResultante; }
        public double getAnguloResultante() { return anguloResultante; }
        public String getQuadranteOuEixo() { return quadranteOuEixo; }
    }

    private final List<Forca> forcas = new ArrayList<>();

    public void adicionarForca(double modulo, double anguloGraus) {
        forcas.add(new Forca(modulo, anguloGraus));
    }

    public void removerForca(int indice) {
        if (indice >= 0 && indice < forcas.size()) {
            forcas.remove(indice);
        }
    }

    public void limpar() {
        forcas.clear();
    }

    public List<Forca> getForcas() {
        return Collections.unmodifiableList(forcas);
    }

    public ResultadoSistema calcularResultante() {
        double somaFx = 0;
        double somaFy = 0;

        for (Forca f : forcas) {
            somaFx += f.getFx();
            somaFy += f.getFy();
        }

        // Remove ruídos de ponto flutuante (ex: cos(90°) = 6.12e-17)
        if (Math.abs(somaFx) < 1e-9) somaFx = 0;
        if (Math.abs(somaFy) < 1e-9) somaFy = 0;

        double resultante = Math.hypot(somaFx, somaFy);
        double anguloRes = 0;
        String quadranteRes = "Origem (Nula)";

        if (resultante > 1e-9) {
            anguloRes = Math.toDegrees(Math.atan2(somaFy, somaFx));
            if (anguloRes < 0) {
                anguloRes += 360.0;
            }
            quadranteRes = determinarQuadrante(anguloRes);
        }

        return new ResultadoSistema(somaFx, somaFy, resultante, anguloRes, quadranteRes);
    }

    public static String determinarQuadrante(double angulo) {
        double eps = 1e-6;
        if (Math.abs(angulo) < eps || Math.abs(angulo - 360) < eps) return "Eixo +X";
        if (Math.abs(angulo - 90) < eps) return "Eixo +Y";
        if (Math.abs(angulo - 180) < eps) return "Eixo -X";
        if (Math.abs(angulo - 270) < eps) return "Eixo -Y";

        if (angulo > 0 && angulo < 90) return "1º Quadrante";
        if (angulo > 90 && angulo < 180) return "2º Quadrante";
        if (angulo > 180 && angulo < 270) return "3º Quadrante";
        return "4º Quadrante";
    }
}