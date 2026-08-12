import conexion.InicializadorBD;
import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                InicializadorBD.inicializar();
                configurarLookAndFeel();
                new VentanaPrincipal().setVisible(true);
            } catch (IllegalStateException exception) {
                JOptionPane.showMessageDialog(null,
                        exception.getMessage() + "\nRevise MySQL y las variables TIENDAS_DB_USUARIO/TIENDAS_DB_PASSWORD.",
                        "No se pudo iniciar Tiendas 4 Babys", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | javax.swing.UnsupportedLookAndFeelException ignored) {
            // Swing usara el estilo por defecto si el sistema no esta disponible.
        }
    }
}
