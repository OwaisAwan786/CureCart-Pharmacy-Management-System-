 package curecart;

import javax.swing.JFrame;

import javax.swing.SwingUtilities;


public class Main extends JFrame {
	public Main() {
	}

	public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }

}