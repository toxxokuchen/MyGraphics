//import java.awt.swing.*;
import javax.swing.JFrame;
import java.awt.*;

public class Main extends JFrame{

    public Main() {
        add(new MyClass());
        pack();
        setTitle("CGBoard");
        //setLayout(new FlowLayout());    //배치관리자 설정
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        Main cgMain = new Main();
    }
}