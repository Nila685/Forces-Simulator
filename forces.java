import javax.swing.*;
import java.awt.*;
import javax.swing.event.*;
import java.awt.event.*;

public class forces{
    JFrame theFrame = new JFrame();

    public void popUp(){
        JDialog theDialog = new JDialog(theFrame, "Simulation Parameters");
        theDialog.setSize(400, 450);
        theDialog.setLayout(null);

        JLabel massLabel = new JLabel("Mass (kg)");
    }


    public forces(){
            // theTimer.start();
            theAnimationPanel.setPreferredSize(new Dimension(1280, 720));
            theAnimationPanel.setLayout(null);
            
            massField.setSize(200, 50);
            massField.setLocation(0, 210);
            theAnimationPanel.add(massField);

            theFrame.setContentPane(theAnimationPanel);
            theFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            theFrame.pack();
            theFrame.setResizable(false);
            theFrame.setVisible(true);
    }

    public static void main(String[] args){
        new forces();
    }


}