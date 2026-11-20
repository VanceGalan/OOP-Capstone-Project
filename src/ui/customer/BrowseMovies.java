package ui.customer;

import javax.swing.*;
import java.awt.*;

public class BrowseMovies {
    private JButton allMoviesButton;
    private JButton actionButton;
    private JButton comedyButton;
    private JButton romanceButton;
    private JTextField textField1;
    private JPanel mainPanel;
    private JPanel moviePanel;
    private JPanel title_genrePanel;
    private JButton viewShowButton;

    public JPanel getMainPanel() {
        return mainPanel;
    }
    public BrowseMovies() {
        Color white = new Color(255, 255, 255);
        Color blue = new Color(137,207,240);





    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Browse Movies");
        frame.setContentPane(new BrowseMovies().mainPanel);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setVisible(true);
        frame.setSize(820,560);
        frame.setLocationRelativeTo(null);
    }
}
