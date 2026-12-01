import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class CalculadoraForcasTela extends JFrame {


    private static final Color COR_FUNDO = new Color(241, 245, 249);
    private static final Color COR_CARD = Color.WHITE;
    private static final Color COR_BORDA = new Color(226, 232, 240);
    private static final Color COR_PRIMARIA = new Color(79, 70, 229);
    private static final Color COR_PRIMARIA_HOVER = new Color(67, 56, 202);
    private static final Color COR_PERIGO = new Color(225, 29, 72);
    private static final Color COR_TEXTO_ESCURO = new Color(15, 23, 42);
    private static final Color COR_TEXTO_SUAVE = new Color(100, 116, 139);
    private static final Color COR_PAINEL_RES = new Color(30, 41, 59);
    private static final Color COR_VETOR_IND = new Color(59, 130, 246);
    private static final Color COR_VETOR_RES = new Color(244, 63, 94);


    private final CalculadoraForcasModel model = new CalculadoraForcasModel();

    private final DefaultTableModel tableModel;
    private final JTextField txtModulo;
    private final JTextField txtAngulo;
    private final JLabel lblFxTotal;
    private final JLabel lblFyTotal;
    private final JLabel lblResultante;
    private final JLabel lblAnguloRes;
    private final JLabel lblQuadrante;
    private final PlanoCartesianoPanel painelGrafico;

    public CalculadoraForcasTela() {
        setTitle("Simulador Vetorial — Sistema de Forças");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO);

        JPanel containerPrincipal = new JPanel(new BorderLayout(16, 16));
        containerPrincipal.setBackground(COR_FUNDO);
        containerPrincipal.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(containerPrincipal);

        // --- CABEÇALHO ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel tituloApp = new JLabel("Análise Vetorial de Forças Coplanares");
        tituloApp.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tituloApp.setForeground(COR_TEXTO_ESCURO);

        JLabel subtituloApp = new JLabel("Decomposição cartesiana, identificação de quadrantes e força resultante");
        subtituloApp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtituloApp.setForeground(COR_TEXTO_SUAVE);

        JLabel subtitulo1App = new JLabel(
                "<html><b>Disciplina:</b> Física II &nbsp;•&nbsp; <b>Alunos:</b> Mariely Dauane, Debora Moura e Almerindo Neto</html>"
        );
        subtitulo1App.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitulo1App.setForeground(COR_PRIMARIA);

        JPanel titulosBox = new JPanel(new GridLayout(3, 1, 0, 3));
        titulosBox.setOpaque(false);
        titulosBox.add(tituloApp);
        titulosBox.add(subtituloApp);
        titulosBox.add(subtitulo1App);

        header.add(titulosBox, BorderLayout.WEST);
        containerPrincipal.add(header, BorderLayout.NORTH);



        // --- COLUNA ESQUERDA ---
        JPanel painelEsquerdo = new JPanel(new BorderLayout(0, 14));
        painelEsquerdo.setOpaque(false);
        painelEsquerdo.setPreferredSize(new Dimension(450, 600));

        // 1. Card de Entrada
        CardPanel cardEntrada = new CardPanel(COR_CARD, 16);
        cardEntrada.setLayout(new GridBagLayout());
        cardEntrada.setBorder(new EmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblSecaoEntrada = new JLabel("NOVA FORÇA");
        lblSecaoEntrada.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSecaoEntrada.setForeground(COR_PRIMARIA);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        cardEntrada.add(lblSecaoEntrada, gbc);

        gbc.gridwidth = 1;
        JLabel lblMod = new JLabel("Módulo (N):");
        lblMod.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMod.setForeground(COR_TEXTO_ESCURO);

        JLabel lblAng = new JLabel("Ângulo (0° a 360°):");
        lblAng.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAng.setForeground(COR_TEXTO_ESCURO);

        txtModulo = criarCampoTexto();
        txtAngulo = criarCampoTexto();
        JButton btnAdicionar = criarBotao("+ Adicionar", COR_PRIMARIA, Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        cardEntrada.add(lblMod, gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        cardEntrada.add(txtModulo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        cardEntrada.add(lblAng, gbc);
        gbc.gridx = 1; gbc.weightx = 0.4;
        cardEntrada.add(txtAngulo, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridheight = 2; gbc.weightx = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        cardEntrada.add(btnAdicionar, gbc);

        // 2. Card da Tabela
        CardPanel cardTabela = new CardPanel(COR_CARD, 16);
        cardTabela.setLayout(new BorderLayout(0, 8));
        cardTabela.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topoTabela = new JPanel(new BorderLayout());
        topoTabela.setOpaque(false);
        JLabel lblSecaoTabela = new JLabel("VETORES ATIVOS");
        lblSecaoTabela.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSecaoTabela.setForeground(COR_TEXTO_SUAVE);

        JPanel acoesTabela = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acoesTabela.setOpaque(false);
        JButton btnRemover = criarBotaoPequeno("Remover", new Color(254, 226, 226), COR_PERIGO);
        JButton btnLimpar = criarBotaoPequeno("Limpar", new Color(241, 245, 249), COR_TEXTO_SUAVE);
        acoesTabela.add(btnRemover);
        acoesTabela.add(btnLimpar);

        topoTabela.add(lblSecaoTabela, BorderLayout.WEST);
        topoTabela.add(acoesTabela, BorderLayout.EAST);

        String[] colunas = {"#", "Força (N)", "Ângulo", "Fx (N)", "Fy (N)", "Quadrante"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = new JTable(tableModel);
        estilizarTabela(tabela);

        JScrollPane scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createLineBorder(COR_BORDA));
        scrollTabela.getViewport().setBackground(Color.WHITE);

        cardTabela.add(topoTabela, BorderLayout.NORTH);
        cardTabela.add(scrollTabela, BorderLayout.CENTER);


        CardPanel cardResultados = new CardPanel(COR_PAINEL_RES, 16);
        cardResultados.setLayout(new BorderLayout(0, 10));
        cardResultados.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblSecaoRes = new JLabel("RESULTADO DO SISTEMA");
        lblSecaoRes.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSecaoRes.setForeground(new Color(148, 163, 184));

        JPanel gridResultados = new JPanel(new GridLayout(3, 2, 12, 10));
        gridResultados.setOpaque(false);

        lblFxTotal = new JLabel("0.00 N");
        lblFyTotal = new JLabel("0.00 N");
        lblResultante = new JLabel("0.00 N");
        lblAnguloRes = new JLabel("0.00°");
        lblQuadrante = new JLabel("Origem (Nula)");

        gridResultados.add(criarBlocoMetrica("Somatório Fx (ΣFx)", lblFxTotal, Color.WHITE, 14));
        gridResultados.add(criarBlocoMetrica("Somatório Fy (ΣFy)", lblFyTotal, Color.WHITE, 14));
        gridResultados.add(criarBlocoMetrica("Força Resultante (Fr)", lblResultante, new Color(251, 113, 133), 18));
        gridResultados.add(criarBlocoMetrica("Direção (θr)", lblAnguloRes, new Color(129, 140, 248), 16));
        gridResultados.add(criarBlocoMetrica("Localização", lblQuadrante, new Color(226, 232, 240), 13));

        cardResultados.add(lblSecaoRes, BorderLayout.NORTH);
        cardResultados.add(gridResultados, BorderLayout.CENTER);

        painelEsquerdo.add(cardEntrada, BorderLayout.NORTH);
        painelEsquerdo.add(cardTabela, BorderLayout.CENTER);
        painelEsquerdo.add(cardResultados, BorderLayout.SOUTH);

        // --- COLUNA DIREITA: Plano Cartesiano ---
        CardPanel cardGrafico = new CardPanel(COR_CARD, 16);
        cardGrafico.setLayout(new BorderLayout(0, 8));
        cardGrafico.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topoGrafico = new JPanel(new BorderLayout());
        topoGrafico.setOpaque(false);
        JLabel lblTituloGrafico = new JLabel("PLANO CARTESIANO");
        lblTituloGrafico.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTituloGrafico.setForeground(COR_TEXTO_SUAVE);

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        legenda.setOpaque(false);
        legenda.add(criarItemLegenda("Forças Individuais", COR_VETOR_IND));
        legenda.add(criarItemLegenda("Força Resultante", COR_VETOR_RES));

        topoGrafico.add(lblTituloGrafico, BorderLayout.WEST);
        topoGrafico.add(legenda, BorderLayout.EAST);

        painelGrafico = new PlanoCartesianoPanel();

        cardGrafico.add(topoGrafico, BorderLayout.NORTH);
        cardGrafico.add(painelGrafico, BorderLayout.CENTER);

        containerPrincipal.add(painelEsquerdo, BorderLayout.WEST);
        containerPrincipal.add(cardGrafico, BorderLayout.CENTER);


        btnAdicionar.addActionListener(e -> adicionarForca());
        txtAngulo.addActionListener(e -> adicionarForca());
        txtModulo.addActionListener(e -> txtAngulo.requestFocus());

        btnRemover.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row >= 0) {
                model.removerForca(row);
                atualizarInterface();
            } else {
                JOptionPane.showMessageDialog(this, "Selecione uma linha na tabela para remover.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnLimpar.addActionListener(e -> {
            model.limpar();
            atualizarInterface();
        });
    }

    private void adicionarForca() {
        try {
            double modulo = Double.parseDouble(txtModulo.getText().trim().replace(",", "."));
            double angulo = Double.parseDouble(txtAngulo.getText().trim().replace(",", "."));

            model.adicionarForca(modulo, angulo);

            txtModulo.setText("");
            txtAngulo.setText("");
            txtModulo.requestFocus();
            atualizarInterface();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Insira números válidos para módulo e ângulo.", "Erro de entrada", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Valor inválido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarInterface() {
        tableModel.setRowCount(0);
        List<CalculadoraForcasModel.Forca> forcas = model.getForcas();

        for (int i = 0; i < forcas.size(); i++) {
            CalculadoraForcasModel.Forca f = forcas.get(i);
            tableModel.addRow(new Object[]{
                    "F" + (i + 1),
                    String.format("%.2f", f.getModulo()),
                    String.format("%.1f°", f.getAnguloGraus()),
                    String.format("%.2f", f.getFx()),
                    String.format("%.2f", f.getFy()),
                    f.getQuadranteOuEixo()
            });
        }

        CalculadoraForcasModel.ResultadoSistema res = model.calcularResultante();

        lblFxTotal.setText(String.format("%.2f N", res.getSomaFx()));
        lblFyTotal.setText(String.format("%.2f N", res.getSomaFy()));
        lblResultante.setText(String.format("%.2f N", res.getModuloResultante()));
        lblAnguloRes.setText(String.format("%.2f°", res.getAnguloResultante()));
        lblQuadrante.setText(res.getQuadranteOuEixo());

        painelGrafico.setDados(forcas, res);
    }


    private JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(COR_TEXTO_ESCURO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return campo;
    }

    private JButton criarBotao(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(COR_PRIMARIA_HOVER); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JButton criarBotaoPequeno(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(4, 10, 4, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel criarBlocoMetrica(String titulo, JLabel valorLabel, Color corValor, int tamanhoFonte) {
        JPanel bloco = new JPanel(new BorderLayout(0, 2));
        bloco.setOpaque(false);
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTit.setForeground(new Color(148, 163, 184));

        valorLabel.setFont(new Font("Segoe UI", Font.BOLD, tamanhoFonte));
        valorLabel.setForeground(corValor);

        bloco.add(lblTit, BorderLayout.NORTH);
        bloco.add(valorLabel, BorderLayout.CENTER);
        return bloco;
    }

    private JPanel criarItemLegenda(String texto, Color cor) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel bolinha = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);
                g2.fillOval(0, 2, 10, 10);
            }
        };
        bolinha.setPreferredSize(new Dimension(12, 14));
        bolinha.setOpaque(false);

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(COR_TEXTO_SUAVE);

        item.add(bolinha);
        item.add(lbl);
        return item;
    }

    private void estilizarTabela(JTable tabela) {
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabela.setRowHeight(28);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(COR_BORDA);
        tabela.setSelectionBackground(new Color(238, 242, 255));
        tabela.setSelectionForeground(COR_PRIMARIA);

        JTableHeader header = tabela.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(COR_TEXTO_SUAVE);
        header.setPreferredSize(new Dimension(0, 30));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tabela.getColumnCount() - 1; i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        tabela.getColumnModel().getColumn(0).setPreferredWidth(30);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(110);
    }

    static class CardPanel extends JPanel {
        private final Color backgroundColor;
        private final int radius;

        CardPanel(Color bg, int radius) {
            this.backgroundColor = bg;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(COR_BORDA);
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class PlanoCartesianoPanel extends JPanel {
        private List<CalculadoraForcasModel.Forca> listaForcas = new ArrayList<>();
        private CalculadoraForcasModel.ResultadoSistema resultado =
                new CalculadoraForcasModel.ResultadoSistema(0, 0, 0, 0, "Origem (Nula)");

        PlanoCartesianoPanel() {
            setOpaque(false);
        }

        public void setDados(List<CalculadoraForcasModel.Forca> forcas, CalculadoraForcasModel.ResultadoSistema resultado) {
            this.listaForcas = new ArrayList<>(forcas);
            this.resultado = resultado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2;

            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            int subStep = 15;
            g2.setColor(new Color(241, 245, 249));
            for (int x = cx % subStep; x < w; x += subStep) g2.drawLine(x, 0, x, h);
            for (int y = cy % subStep; y < h; y += subStep) g2.drawLine(0, y, w, y);

            int mainStep = 60;
            g2.setColor(new Color(226, 232, 240));
            for (int x = cx % mainStep; x < w; x += mainStep) g2.drawLine(x, 0, x, h);
            for (int y = cy % mainStep; y < h; y += mainStep) g2.drawLine(0, y, w, y);

            g2.setColor(new Color(226, 232, 240));
            for (int r = 60; r < Math.min(w, h) / 2; r += 60) {
                g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            }

            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(12, cy, w - 12, cy);
            g2.drawLine(cx, 12, cx, h - 12);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(COR_TEXTO_SUAVE);
            g2.drawString("+X (0°)", w - 52, cy - 8);
            g2.drawString("-X (180°)", 14, cy - 8);
            g2.drawString("+Y (90°)", cx + 10, 24);
            g2.drawString("-Y (270°)", cx + 10, h - 14);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(new Color(148, 163, 184));
            g2.drawString("1º Q (+,+)", cx + 45, cy - 45);
            g2.drawString("2º Q (-,+)", cx - 105, cy - 45);
            g2.drawString("3º Q (-,-)", cx - 105, cy + 55);
            g2.drawString("4º Q (+,-)", cx + 45, cy + 55);

            double resModulo = resultado.getModuloResultante();
            double maxValor = resModulo;
            for (CalculadoraForcasModel.Forca f : listaForcas) {
                if (f.getModulo() > maxValor) maxValor = f.getModulo();
            }
            if (maxValor == 0) {
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2.setColor(COR_TEXTO_SUAVE);
                g2.drawString("Adicione forças ao lado para visualizar os vetores", cx - 145, cy + 25);
                g2.dispose();
                return;
            }

            double raioMaxPixels = Math.min(w, h) * 0.37;
            double escala = raioMaxPixels / maxValor;

            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < listaForcas.size(); i++) {
                CalculadoraForcasModel.Forca f = listaForcas.get(i);
                int endX = cx + (int) Math.round(f.getFx() * escala);
                int endY = cy - (int) Math.round(f.getFy() * escala);

                g2.setColor(COR_VETOR_IND);
                desenharSetaSolida(g2, cx, cy, endX, endY, 10);
                desenharEtiqueta(g2, String.format("F%d (%.1fN)", i + 1, f.getModulo()), endX + 8, endY - 8, COR_VETOR_IND);
            }

            if (resModulo > 1e-9) {
                int resEndX = cx + (int) Math.round(resultado.getSomaFx() * escala);
                int resEndY = cy - (int) Math.round(resultado.getSomaFy() * escala);

                Stroke dashed = new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0);
                g2.setStroke(dashed);
                g2.setColor(new Color(244, 63, 94, 130));
                g2.drawLine(resEndX, resEndY, resEndX, cy);
                g2.drawLine(resEndX, resEndY, cx, resEndY);

                g2.setColor(COR_VETOR_RES);
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                desenharSetaSolida(g2, cx, cy, resEndX, resEndY, 13);
                desenharEtiqueta(g2, String.format("Fr (%.1fN)", resModulo), resEndX + 8, resEndY + 16, COR_VETOR_RES);
            }

            g2.setColor(COR_TEXTO_ESCURO);
            g2.fillOval(cx - 4, cy - 4, 8, 8);
            g2.dispose();
        }

        private void desenharSetaSolida(Graphics2D g2, int x1, int y1, int x2, int y2, int tamanhoPonta) {
            double angulo = Math.atan2(y2 - y1, x2 - x1);
            int recuoX = x2 - (int) (Math.cos(angulo) * (tamanhoPonta * 0.6));
            int recuoY = y2 - (int) (Math.sin(angulo) * (tamanhoPonta * 0.6));

            g2.drawLine(x1, y1, recuoX, recuoY);

            AffineTransform tx = g2.getTransform();
            g2.translate(x2, y2);
            g2.rotate(angulo);

            Path2D ponta = new Path2D.Double();
            ponta.moveTo(0, 0);
            ponta.lineTo(-tamanhoPonta, -tamanhoPonta * 0.45);
            ponta.lineTo(-tamanhoPonta * 0.8, 0);
            ponta.lineTo(-tamanhoPonta, tamanhoPonta * 0.45);
            ponta.closePath();

            g2.fill(ponta);
            g2.setTransform(tx);
        }

        private void desenharEtiqueta(Graphics2D g2, String texto, int x, int y, Color corTexto) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pad = 4;
            int largura = fm.stringWidth(texto) + pad * 2;
            int altura = fm.getHeight();

            g2.setColor(new Color(255, 255, 255, 220));
            g2.fillRoundRect(x - pad, y - fm.getAscent(), largura, altura, 6, 6);
            g2.setColor(corTexto);
            g2.drawString(texto, x, y);
        }
    }

}