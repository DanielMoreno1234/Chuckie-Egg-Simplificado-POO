import javax.swing.*;

/**
 * Classe principal do jogo Chuckie Egg Simplificado.
 * Inicializa a interface gráfica do jogo usando o padrão MVC.
 * @author Grupo P4g1
 * @version 19-05-2025
 */
public class  Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TitleScreenFrame titleScreen = new TitleScreenFrame();
            titleScreen.setVisible(true);
        });
    }
}