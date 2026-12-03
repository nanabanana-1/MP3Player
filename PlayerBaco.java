import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PlayerBaco extends JFrame {
    
    private JLabel albumCapa;
    private JTextArea letraArea;
    private JButton playPauseButton;
    private JProgressBar progresso;
    private Timer timer;

    private Clip clipAudio;
    private boolean tocando = false;
    private int tempoDecorridoMs = 0; 

    private ArrayList<Integer> tempos = new ArrayList<>();
    private ArrayList<String> letras = new ArrayList<>();
    
    public PlayerBaco() {
        setTitle("Player - Mon Amour");
        setSize(500, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // Capa
        albumCapa = new JLabel("Carregando capa...", SwingConstants.CENTER);
        albumCapa.setPreferredSize(new Dimension(300, 300));
        albumCapa.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        carregarCapa("/home/vivika/PlayerBaco/Capa.jpeg"); 
        add(albumCapa, BorderLayout.NORTH);

        // Letra
        letraArea = new JTextArea();
        letraArea.setEditable(false);
        letraArea.setFont(new Font("SansSerif", Font.PLAIN, 16)); 
        letraArea.setLineWrap(true);
        letraArea.setWrapStyleWord(true);
        letraArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(letraArea);
        add(scrollPane, BorderLayout.CENTER);

        // Controles
        JPanel painelControles = new JPanel(new BorderLayout(5, 5));
        playPauseButton = new JButton("▶ Tocar");
        JButton playReplayButton = new JButton("↻ Repetir");
        playReplayButton.addActionListener(e -> reiniciarPlayer());
        playPauseButton.addActionListener(e -> alternarPlayPause());
        painelControles.add(playReplayButton, BorderLayout.CENTER);
        painelControles.add(playPauseButton, BorderLayout.NORTH);

        progresso = new JProgressBar(0, 269000); 
        progresso.setStringPainted(true);
        painelControles.add(progresso, BorderLayout.SOUTH);
        add(painelControles, BorderLayout.SOUTH);

        // Carrega a letra com o caminho absoluto
        carregarLetra("/home/vivika/PlayerBaco/Baco.txt"); 

        // Timer
        timer = new Timer(200, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tocando) {
                    tempoDecorridoMs += 200;
                    atualizarLetra(tempoDecorridoMs);
                    progresso.setValue(tempoDecorridoMs);
                }
            }
        }); 
    }

    private void carregarCapa(String caminho) {
        try {
            ImageIcon icon = new ImageIcon(caminho);
            Image img = icon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            albumCapa.setIcon(new ImageIcon(img));
            albumCapa.setText("");
        } catch (Exception e) {
            albumCapa.setText("Capa não encontrada");
        }
    }

    private void carregarLetra(String caminhoArquivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                
                String[] partes = linha.split("\\|", 2);
                if (partes.length == 2) {
                    int tempo = Integer.parseInt(partes[0].trim());
                    tempos.add(tempo);
                    // Substitui o texto "\n" pela quebra de linha real do Java
                    letras.add(partes[1].trim().replace("\\n", "\n"));
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao ler letra: " + e.getMessage());
        }
    }

    private void atualizarLetra(int tempoMs) {
        String letraAtual = "";
        for (int i = tempos.size() - 1; i >= 0; i--) {
            if (tempoMs >= tempos.get(i)) {
                letraAtual = letras.get(i); 
                break;
            }
        }
        letraArea.setText(letraAtual);
    }

    private void alternarPlayPause() {
        if (!tocando) {
            playPauseButton.setText("⏸ Pausar");
            tocando = true;
            timer.start();

            if (clipAudio == null) {
                iniciarPlayer();
            } else {
                clipAudio.start();
            }
        } else {
            playPauseButton.setText("▶ Tocar");
            tocando = false;
            timer.stop();
            
            if (clipAudio != null && clipAudio.isRunning()) {
                clipAudio.stop();
            }
        }
    }
    private void reiniciarPlayer() {
        if (clipAudio != null) {
            clipAudio.stop();
            clipAudio.setFramePosition(0);
        }
        tempoDecorridoMs = 0;
        progresso.setValue(0);
        letraArea.setText("");
    }

    private void iniciarPlayer() {
        try {
            File arquivoAudio = new File("/home/vivika/PlayerBaco/musica.wav");
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(arquivoAudio);
            
            clipAudio = AudioSystem.getClip();
            clipAudio.open(audioStream);
            
            clipAudio.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao tocar o áudio: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PlayerBaco().setVisible(true);
        });
    }
}